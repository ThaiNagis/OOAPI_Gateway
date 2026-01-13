package vn.edu.ctu.unified_ooapi_gateway.service.academic_sessions;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import vn.edu.ctu.unified_ooapi_gateway.dto.academic_sessions.liferay.*;
import vn.edu.ctu.unified_ooapi_gateway.dto.academic_sessions.ooapi.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@Service("academicSessionsOfferingTransformService")
@RequiredArgsConstructor
public class OfferingTransformService {
    private final LiferayService liferayService;
    
    private static final DateTimeFormatter OOAPI_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            .withZone(ZoneId.systemDefault());

    /**
     * Transform offerings từ Liferay sang OOAPI với nested data và query parameters.
     */
    public Mono<OOAPIOfferingResponse> transformOfferings(
            String academicSessionId, 
            String relationshipKey,
            Integer pageSize,
            Integer pageNumber,
            String consumer,
            String q,
            String teachingLanguage,
            String offeringType,
            Boolean resultExpected,
            String since,
            String until,
            String sort) {
        
        log.info("🚀 Transforming offerings for academic session: {} with filters", academicSessionId);
        
        // Nếu academicSessionId là ERC (UUID), phải convert sang ID số trước
        Mono<String> sessionIdMono;
        if (academicSessionId.matches("\\d+")) {
            // Đã là ID số
            sessionIdMono = Mono.just(academicSessionId);
        } else {
            // Là ERC, cần lấy academic session để lấy ID
            sessionIdMono = liferayService.getAccademicSessionById(academicSessionId)
                    .map(session -> String.valueOf(session.getId()));
        }
        
        // Truyền pageSize, pageNumber, sort xuống Liferay (server-side filtering)
        // Các parameters khác (teachingLanguage, offeringType, etc.) sẽ filter client-side
        return sessionIdMono.flatMap(sessionId -> 
            liferayService.getOfferingsByAcademicSession(
                    sessionId, relationshipKey, pageSize, pageNumber, sort)
                    .flatMap(liferayResp -> {
                        if (liferayResp == null || liferayResp.getItems() == null || liferayResp.getItems().isEmpty()) {
                            log.warn("⚠️ No offerings found");
                            return Mono.just(buildEmptyResponse());
                        }

                        log.info("📦 Received {} offering(s)", liferayResp.getItems().size());

                        // Filter offerings based on query parameters (client-side)
                        List<LiferayOffering> filteredOfferings = filterOfferings(
                                liferayResp.getItems(), 
                                teachingLanguage, 
                                offeringType, 
                                resultExpected, 
                                since, 
                                until, 
                                q);

                        if (filteredOfferings.isEmpty()) {
                            log.info("⚠️ No offerings match the filter criteria");
                            return Mono.just(buildEmptyResponse());
                        }

                        // Transform từng offering với nested data
                        return Flux.fromIterable(filteredOfferings)
                                .flatMap(this::transformSingleOffering)
                                .collectList()
                                .map(items -> buildResponse(liferayResp, items));
                    })
        );
    }

    /**
     * Filter offerings dựa trên query parameters.
     */
    private List<LiferayOffering> filterOfferings(
            List<LiferayOffering> offerings,
            String teachingLanguage,
            String offeringType,
            Boolean resultExpected,
            String since,
            String until,
            String q) {
        
        return offerings.stream()
                .filter(offering -> {
                    // Filter by teaching language
                    if (teachingLanguage != null && !teachingLanguage.isEmpty()) {
                        if (offering.getTeachingLanguage() == null || 
                            !offering.getTeachingLanguage().equalsIgnoreCase(teachingLanguage)) {
                            return false;
                        }
                    }
                    
                    // Filter by offering type
                    if (offeringType != null && !offeringType.isEmpty()) {
                        if (offering.getOfferingType() == null || 
                            !offering.getOfferingType().getKey().equalsIgnoreCase(offeringType)) {
                            return false;
                        }
                    }
                    
                    // Filter by resultExpected
                    if (resultExpected != null) {
                        if (offering.getResultExpected() == null || 
                            !offering.getResultExpected().equals(resultExpected)) {
                            return false;
                        }
                    }
                    
                    // Filter by search query q (name, abbreviation, description)
                    if (q != null && !q.isEmpty()) {
                        String query = q.toLowerCase();
                        boolean matches = (offering.getName() != null && offering.getName().toLowerCase().contains(query)) ||
                                        (offering.getAbbreviation() != null && offering.getAbbreviation().toLowerCase().contains(query)) ||
                                        (offering.getDescription() != null && offering.getDescription().toLowerCase().contains(query));
                        if (!matches) {
                            return false;
                        }
                    }
                    
                    // Filter by date range (since/until)
                    if (since != null && !since.isEmpty()) {
                        if (offering.getStartDate() == null || offering.getStartDate().compareTo(since) < 0) {
                            return false;
                        }
                    }
                    if (until != null && !until.isEmpty()) {
                        if (offering.getEndDate() == null || offering.getEndDate().compareTo(until) > 0) {
                            return false;
                        }
                    }
                    
                    return true;
                })
                .collect(Collectors.toList());
    }

    /**
     * Transform 1 offering với addresses, geolocations, price information, rooms.
     * Logic phân biệt theo offering type: program/course/component.
     */
    private Mono<OOAPIOffering> transformSingleOffering(LiferayOffering lfOffering) {
        log.debug("Transforming offering: {} (type: {})", 
                  lfOffering.getOfferingID(), 
                  lfOffering.getOfferingType() != null ? lfOffering.getOfferingType().getKey() : "unknown");

        // Lấy offering type
        String offeringType = lfOffering.getOfferingType() != null ? 
                              lfOffering.getOfferingType().getKey().toLowerCase() : "component";

        // Load nested data parallel (common cho tất cả types)
        Mono<List<OOAPIAddress>> addressesMono = loadAddresses(lfOffering.getROfferingsCOrganizationId());
        Mono<List<OOAPIPriceInformation>> pricesMono = loadPriceInformation(lfOffering.getId());

        // Load course offering info nếu là course type
        Mono<LiferayCourseOffering> courseOfferingMono = Mono.empty();
        if ("course".equalsIgnoreCase(offeringType) && 
            lfOffering.getROfferingCCourseOfferingId() != null &&
            lfOffering.getROfferingCCourseOfferingId() > 0) {
            
            courseOfferingMono = liferayService.getCourseOfferingById(
                    lfOffering.getROfferingCCourseOfferingId());
        }

        // Load rooms và component offering info nếu là component type
        Mono<List<OOAPIRoom>> roomsMono = Mono.just(Collections.emptyList());
        Mono<LiferayComponentOffering> componentOfferingMono = Mono.empty();
        
        if ("component".equalsIgnoreCase(offeringType) && 
            lfOffering.getRComponentOfferingCComponentOfferingId() != null &&
            lfOffering.getRComponentOfferingCComponentOfferingId() > 0) {
            
            componentOfferingMono = liferayService.getComponentOfferingById(
                    lfOffering.getRComponentOfferingCComponentOfferingId());
            
            roomsMono = componentOfferingMono
                    .flatMap(compOff -> liferayService.getRoomsByComponentOffering(compOff.getId())
                            .flatMapMany(resp -> Flux.fromIterable(
                                    resp.getItems() != null ? resp.getItems() : Collections.emptyList()))
                            .flatMap(this::transformRoom)
                            .collectList())
                    .defaultIfEmpty(Collections.emptyList());
        }

        return Mono.zip(addressesMono, pricesMono, roomsMono, 
                        componentOfferingMono.defaultIfEmpty(new LiferayComponentOffering()),
                        courseOfferingMono.defaultIfEmpty(new LiferayCourseOffering()))
                .map(tuple -> {
                    List<OOAPIAddress> addresses = tuple.getT1();
                    List<OOAPIPriceInformation> prices = tuple.getT2();
                    List<OOAPIRoom> rooms = tuple.getT3();
                    LiferayComponentOffering componentOffering = tuple.getT4();
                    LiferayCourseOffering courseOffering = tuple.getT5();
                    
                    return buildOOAPIOffering(lfOffering, addresses, prices, rooms, componentOffering, courseOffering, offeringType);
                });
    }

    /**
     * Transform room từ Liferay sang OOAPI.
     */
    private Mono<OOAPIRoom> transformRoom(LiferayRoom lfRoom) {
        log.debug("Transforming room: {}", lfRoom.getRoomID());
        
        // Load geolocation nếu có
        Mono<LiferayGeoLocation> geoMono = (lfRoom.getGeoLocationId() != null && lfRoom.getGeoLocationId() > 0)
                ? liferayService.getGeoLocationById(lfRoom.getGeoLocationId())
                : Mono.empty();
        
        return geoMono.defaultIfEmpty(new LiferayGeoLocation())
                .map(geo -> buildOOAPIRoom(lfRoom, geo));
    }

    /**
     * Build OOAPI Room.
     */
    private OOAPIRoom buildOOAPIRoom(LiferayRoom lfRoom, LiferayGeoLocation geo) {
        OOAPICode primaryCode = (lfRoom.getPrimaryCode() != null && !lfRoom.getPrimaryCode().isEmpty())
                ? OOAPICode.builder().codeType("roomCode").code(lfRoom.getPrimaryCode()).build()
                : null;

        List<LocalizedString> names = (lfRoom.getName() != null && !lfRoom.getName().isEmpty())
                ? List.of(LocalizedString.builder().language("vi-VN").value(lfRoom.getName()).build())
                : Collections.emptyList();

        List<LocalizedString> descriptions = (lfRoom.getDescription() != null && !lfRoom.getDescription().isEmpty())
                ? List.of(LocalizedString.builder().language("vi-VN").value(lfRoom.getDescription()).build())
                : null;

        OOAPIGeoLocation geoLocation = null;
        if (geo != null && geo.getLatitude() != null && geo.getLongtituede() != null) {
            geoLocation = OOAPIGeoLocation.builder()
                    .latitude(geo.getLatitude())
                    .longitude(geo.getLongtituede())
                    .build();
        }

        List<OOAPICode> otherCodes = new ArrayList<>();
        if (lfRoom.getOtherCodes() != null && !lfRoom.getOtherCodes().isEmpty()) {
            otherCodes.add(OOAPICode.builder().codeType("roomCode").code(lfRoom.getOtherCodes()).build());
        }

        return OOAPIRoom.builder()
                .roomId(lfRoom.getExternalReferenceCode())
                .primaryCode(primaryCode)
                .abbreviation(lfRoom.getAbbreviation())
                .name(names)
                .description(descriptions)
                .roomType(lfRoom.getRoomType() != null ? lfRoom.getRoomType().get("key") : null)
                .totalSeats(lfRoom.getTotalSeats())
                .availableSeats(lfRoom.getAvailableSeats())
                .floor(lfRoom.getFloor())
                .wing(lfRoom.getWing())
                .geolocation(geoLocation)
                .otherCodes(otherCodes)
                .building(lfRoom.getBuildingERC())
                .ext(new HashMap<>())
                .build();
    }

    /**
     * Load addresses với geolocation cho organization.
     */
    private Mono<List<OOAPIAddress>> loadAddresses(Long organizationId) {
        if (organizationId == null) {
            return Mono.just(Collections.emptyList());
        }

        return liferayService.getAddressesByOrganization(organizationId)
                .flatMapMany(resp -> Flux.fromIterable(resp.getItems() != null ? resp.getItems() : Collections.emptyList()))
                .flatMap(this::transformAddress)
                .collectList();
    }

    /**
     * Transform address với geolocation.
     */
    private Mono<OOAPIAddress> transformAddress(LiferayAddress lfAddr) {
        if (lfAddr.getId() == null) {
            return Mono.just(buildOOAPIAddress(lfAddr, null));
        }

        return liferayService.getGeoLocationsByAddress(lfAddr.getId())
                .map(geoResp -> {
                    LiferayGeoLocation geo = (geoResp.getItems() != null && !geoResp.getItems().isEmpty())
                            ? geoResp.getItems().get(0)
                            : null;
                    return buildOOAPIAddress(lfAddr, geo);
                });
    }

    /**
     * Load price information cho offering.
     */
    private Mono<List<OOAPIPriceInformation>> loadPriceInformation(Long offeringId) {
        if (offeringId == null) {
            return Mono.just(Collections.emptyList());
        }

        return liferayService.getPriceInformationByOffering(offeringId)
                .map(resp -> {
                    if (resp.getItems() == null || resp.getItems().isEmpty()) {
                        return Collections.<OOAPIPriceInformation>emptyList();
                    }
                    return resp.getItems().stream()
                            .map(this::transformPriceInformation)
                            .collect(Collectors.toList());
                });
    }

    /**
     * Build OOAPI Offering từ Liferay data với logic phân biệt offering type.
     */
    private OOAPIOffering buildOOAPIOffering(
            LiferayOffering lf, 
            List<OOAPIAddress> addresses, 
            List<OOAPIPriceInformation> prices,
            List<OOAPIRoom> rooms,
            LiferayComponentOffering componentOffering,
            LiferayCourseOffering courseOffering,
            String offeringType) {
        
        // Primary Code
        OOAPICode primaryCode = (lf.getPrimaryCode() != null && !lf.getPrimaryCode().isEmpty())
                ? OOAPICode.builder().codeType("identifier").code(lf.getPrimaryCode()).build()
                : null;

        // Other Codes
        List<OOAPICode> otherCodes = new ArrayList<>();
        if (lf.getPrimaryCode() != null && !lf.getPrimaryCode().isEmpty()) {
            otherCodes.add(OOAPICode.builder().codeType("identifier").code(lf.getPrimaryCode()).build());
        }
        if (lf.getOtherCodes() != null && !lf.getOtherCodes().isEmpty()) {
            otherCodes.add(OOAPICode.builder().codeType("otherCode").code(lf.getOtherCodes()).build());
        }

        // Name & Description
        List<LocalizedString> names = List.of(
                LocalizedString.builder().language("vi-VN").value(lf.getName() != null ? lf.getName() : "").build()
        );
        
        List<LocalizedString> descriptions = (lf.getDescription() != null && !lf.getDescription().isEmpty())
                ? List.of(LocalizedString.builder().language("vi-VN").value(lf.getDescription()).build())
                : null;

        // Mode of Delivery
        List<String> modeOfDelivery = (lf.getModeOfDelivery() != null)
                ? List.of(lf.getModeOfDelivery().getKey())
                : null;

        // Result Value Types
        String resultValueType = null;
        if (lf.getResultValueType() != null && lf.getResultValueType().length > 0) {
            resultValueType = lf.getResultValueType()[0].getKey();
        }

        // Build offering với các trường common
        OOAPIOffering.OOAPIOfferingBuilder builder = OOAPIOffering.builder()
                .offeringId(lf.getExternalReferenceCode())
                .primaryCode(primaryCode)
                .offeringType(offeringType)
                .academicSession(lf.getRAcademicSessionOfferingCAcademicSessionERC())
                .name(names)
                .abbreviation(lf.getAbbreviation())
                .description(descriptions)
                .teachingLanguage(lf.getTeachingLanguage())
                .modeOfDelivery(modeOfDelivery)
                .maxNumberStudents(lf.getMaxNumberStudents())
                .enrolledNumberStudents(lf.getEnrolledNumberStudents())
                .pendingNumberStudents(lf.getPendingNumberStudents())
                .minNumberStudents(lf.getMinNumberStudents())
                .resultExpected(lf.getResultExpected())
                .resultValueType(resultValueType)
                .link(lf.getLink())
                .otherCodes(otherCodes)
                .consumers(new ArrayList<>())
                .ext(new HashMap<>())
                .startDate(formatDateToOOAPI(lf.getStartDate()))
                .endDate(formatDateToOOAPI(lf.getEndDate()))
                .enrollStartDate(formatDateToOOAPI(lf.getEnrollStartDate()))
                .enrollEndDate(formatDateToOOAPI(lf.getEnrollEndDate()))
                .flexibleEntryPeriodStart(formatDateToOOAPI(lf.getFlexibleEntryPeriodStart()))
                .flexibleEntryPeriodEnd(formatDateToOOAPI(lf.getFlexibleEntryPeriodEnd()))
                .addresses(addresses)
                .priceInformation(prices)
                .organization(lf.getROfferingsCOrganizationERC());

        // Logic phân biệt theo offering type
        if ("program".equalsIgnoreCase(offeringType)) {
            // Program offering: chỉ có program
            builder.program(lf.getRProgramOffCProgramOfferingERC());
            log.debug("  → Program offering with program: {}", lf.getRProgramOffCProgramOfferingERC());
            
        } else if ("course".equalsIgnoreCase(offeringType)) {
            // Course offering: có course (từ CourseOffering API) và programOffering
            String courseERC = (courseOffering != null && courseOffering.getCourseERC() != null)
                    ? courseOffering.getCourseERC()
                    : lf.getROfferingCCourseOfferingERC();
            
            String programOfferingERC = (courseOffering != null && courseOffering.getProgramOfferingERC() != null)
                    ? courseOffering.getProgramOfferingERC()
                    : lf.getRProgramOffCProgramOfferingERC();
            
            builder.course(courseERC)
                   .programOffering(programOfferingERC);
            log.debug("  → Course offering with course: {}, programOffering: {}", 
                      courseERC, programOfferingERC);
            
        } else if ("component".equalsIgnoreCase(offeringType)) {
            // Component offering: có component, courseOffering (từ ComponentOffering API), và room
            String componentERC = (componentOffering != null && componentOffering.getComponentERC() != null)
                    ? componentOffering.getComponentERC()
                    : lf.getRComponentOfferingCComponentOfferingERC();
            
            String courseOfferingERC = (componentOffering != null && componentOffering.getCourseOfferingERC() != null)
                    ? componentOffering.getCourseOfferingERC()
                    : null;
            
            builder.component(componentERC)
                   .courseOffering(courseOfferingERC)
                   .room(rooms);
            log.debug("  → Component offering with component: {}, courseOffering: {}, rooms: {}", 
                      componentERC, courseOfferingERC, rooms.size());
        }

        return builder.build();
    }

    /**
     * Build OOAPI Address.
     */
    private OOAPIAddress buildOOAPIAddress(LiferayAddress lfAddr, LiferayGeoLocation geo) {
        List<LocalizedString> additional = (lfAddr.getAdditional() != null && !lfAddr.getAdditional().isEmpty())
                ? List.of(LocalizedString.builder().language("vi-VN").value(lfAddr.getAdditional()).build())
                : null;

        OOAPIGeoLocation geoLocation = null;
        if (geo != null) {
            geoLocation = OOAPIGeoLocation.builder()
                    .latitude(geo.getLatitude())
                    .longitude(geo.getLongtituede()) // Typo in Liferay API
                    .build();
        }

        return OOAPIAddress.builder()
                .addressType(lfAddr.getType() != null ? lfAddr.getType().getKey() : null)
                .street(lfAddr.getStreet())
                .streetNumber(lfAddr.getStreetNumber() != null ? lfAddr.getStreetNumber().toString() : null)
                .additional(additional)
                .postalCode(lfAddr.getPostalCode())
                .city(lfAddr.getCity())
                .countryCode(lfAddr.getCountryCode())
                .geolocation(geoLocation)
                .ext(new HashMap<>())
                .build();
    }

    /**
     * Transform price information.
     */
    private OOAPIPriceInformation transformPriceInformation(LiferayPriceInformation lfPrice) {
        List<LocalizedString> displayAmount = (lfPrice.getDisplayAmount() != null && !lfPrice.getDisplayAmount().isEmpty())
                ? List.of(LocalizedString.builder().language("vi-VN").value(lfPrice.getDisplayAmount()).build())
                : null;

        return OOAPIPriceInformation.builder()
                .costType(lfPrice.getCostType() != null ? lfPrice.getCostType().getKey() : null)
                .amount(lfPrice.getAmounts())
                .vatAmount(lfPrice.getVatAmount())
                .amountWithoutVat(lfPrice.getAmountWithoutVat())
                .currency(lfPrice.getCurrency())
                .displayAmount(displayAmount)
                .ext(new HashMap<>())
                .build();
    }

    /**
     * Format date từ ISO 8601 sang yyyy-MM-dd.
     */
    private String formatDateToOOAPI(String isoDate) {
        if (isoDate == null || isoDate.isEmpty()) {
            return null;
        }
        try {
            Instant instant = Instant.parse(isoDate);
            return OOAPI_DATE_FORMATTER.format(instant);
        } catch (Exception e) {
            log.warn("⚠️ Failed to parse date: {}", isoDate);
            return isoDate.substring(0, Math.min(10, isoDate.length()));
        }
    }

    /**
     * Build response.
     */
    private OOAPIOfferingResponse buildResponse(LiferayOfferingResponse lf, List<OOAPIOffering> items) {
        int currentPage = (lf.getPage() != null) ? lf.getPage() : 1;
        int lastPage = (lf.getLastPage() != null) ? lf.getLastPage() : 1;

        return OOAPIOfferingResponse.builder()
                .pageSize(lf.getPageSize())
                .pageNumber(currentPage)
                .totalPages(lastPage)
                .hasNextPage(currentPage < lastPage)
                .hasPreviousPage(currentPage > 1)
                .items(items)
                .ext(new HashMap<>())
                .build();
    }

    /**
     * Build empty response.
     */
    private OOAPIOfferingResponse buildEmptyResponse() {
        return OOAPIOfferingResponse.builder()
                .pageSize(0)
                .pageNumber(1)
                .totalPages(1)
                .hasNextPage(false)
                .hasPreviousPage(false)
                .items(Collections.emptyList())
                .ext(new HashMap<>())
                .build();
    }
}
