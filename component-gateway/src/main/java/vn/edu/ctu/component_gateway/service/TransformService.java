package vn.edu.ctu.component_gateway.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.edu.ctu.component_gateway.dto.liferay.*;
import vn.edu.ctu.component_gateway.dto.ooapi.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransformService {

    private final LiferayService liferayService;

    /**
     * Chuyển đổi một Component (theo ERC) sang chuẩn OOAPI
     */
    public Mono<OOAPIComponent> transformComponentByErc(String erc) {
        log.info("🚀 Starting Component transformation to OOAPI for ERC: {}", erc);

        // Bước 1: Lấy component gốc
        Mono<LiferayComponent> componentMono = liferayService.getComponentByErc(erc);

        return transformComponent(componentMono);
    }

    /**
     * Chuyển đổi một Component (theo ID) sang chuẩn OOAPI
     */
    public Mono<OOAPIComponent> transformComponentById(String componentId) {
        log.info("🚀 Starting Component transformation to OOAPI for ID: {}", componentId);

        // Bước 1: Lấy component gốc
        Mono<LiferayComponent> componentMono = liferayService.getComponentById(componentId);

        return transformComponent(componentMono);
    }

    /**
     * Hàm chung để chuyển đổi Component sang OOAPI
     */
    private Mono<OOAPIComponent> transformComponent(Mono<LiferayComponent> componentMono) {
        // Bước 2: Dựa vào component, lấy danh sách address (đã gộp geolocation)
        Mono<List<OOAPIAddress>> ooapiAddressesMono = componentMono.flatMap(lfComp -> {
            log.debug("Component has Organization ID: {}", lfComp.getOrganizationId());
            // Lấy danh sách Address cho Organization
            return liferayService.getAddressesForOrganization(lfComp.getOrganizationId())
                    .flatMap(addressResponse -> {
                        if (addressResponse.getItems() == null || addressResponse.getItems().isEmpty()) {
                            log.warn("⚠️ No addresses found for org ID {}", lfComp.getOrganizationId());
                            return Mono.just(Collections.<OOAPIAddress>emptyList());
                        }
                        // Với mỗi address, gọi thêm geolocation
                        return Flux.fromIterable(addressResponse.getItems())
                                .flatMap(this::transformSingleAddress) // Hàm này gọi geolocation bên trong
                                .collectList();
                    });
        });

        // Bước 3: Kết hợp cả Component và danh sách Address đã xử lý
        return Mono.zip(componentMono, ooapiAddressesMono)
                .map(tuple -> {
                    LiferayComponent lfComp = tuple.getT1();
                    List<OOAPIAddress> ooapiAddresses = tuple.getT2();

                    log.info("✅ Combining Component '{}' with {} addresses", lfComp.getName(), ooapiAddresses.size());

                    // --- Bắt đầu quá trình ánh xạ ---

                    PrimaryCode primaryCode = PrimaryCode.builder()
                            .codeType("componentCode")
                            .code(lfComp.getPrimaryCode() != null ? lfComp.getPrimaryCode() : lfComp.getComponentID())
                            .build();

                    List<LocalizedString> names = wrapInLocalizedString(lfComp.getName());
                    List<LocalizedString> descriptions = wrapInLocalizedString(lfComp.getDescription());
                    
                    // Xử lý mảng picklist
                    List<String> modeOfDelivery = (lfComp.getModesOfDelivery() != null) ?
                            lfComp.getModesOfDelivery().stream()
                                .map(item -> getPickListValue(item, "key", null))
                                .collect(Collectors.toList()) : Collections.emptyList();

                    // Xử lý các trường string -> List<LocalizedString>
                    List<LocalizedString> enrollment = wrapInLocalizedString(lfComp.getEnrollment());
                    List<LocalizedString> assessment = wrapInLocalizedString(lfComp.getAssessment());

                    // Xử lý Liferay string -> OOAPI List<String>
                    List<String> resources = (lfComp.getResources() != null && !lfComp.getResources().isEmpty()) ?
                            Collections.singletonList(lfComp.getResources()) : Collections.emptyList();

                    // Xử lý learningOutcomes (String -> List<List<LocalizedString>>)
                    List<List<LocalizedString>> learningOutcomes = (lfComp.getLearningOutcomes() != null && !lfComp.getLearningOutcomes().isEmpty()) ?
                            Collections.singletonList(wrapInLocalizedString(lfComp.getLearningOutcomes())) : Collections.emptyList();

                    // Xử lý OtherCodes
                    List<Code> otherCodes = new java.util.ArrayList<>();
                    if (lfComp.getOtherCodes() != null && !lfComp.getOtherCodes().isEmpty()) {
                        otherCodes.add(Code.builder().codeType("componentCode").code(lfComp.getOtherCodes()).build());
                    }
                    otherCodes.add(Code.builder().codeType("liferayId").code(String.valueOf(lfComp.getId())).build());


                    return OOAPIComponent.builder()
                            .componentId(lfComp.getExternalReferenceCode())
                            .primaryCode(primaryCode)
                            .componentType(getPickListValue(lfComp.getComponentType(), "key", "test"))
                            .name(names)
                            .abbreviation(lfComp.getAbbreviation())
                            .modeOfDelivery(modeOfDelivery)
                            .duration(lfComp.getDuration())
                            .description(descriptions)
                            .teachingLanguage(lfComp.getTeachingLanguage())
                            .learningOutcomes(learningOutcomes)
                            .enrollment(enrollment)
                            .resources(resources)
                            .assessment(assessment)
                            .addresses(ooapiAddresses) // Gắn danh sách address đã xử lý
                            .otherCodes(otherCodes)
                            .course(lfComp.getCourseERC()) // ERC của Course
                            .organization(lfComp.getOrganizationERC()) // ERC của Organization
                            .consumers(Collections.emptyList())
                            .ext(new HashMap<>())
                            .build();
                });
    }

    /**
     * Chuyển đổi một LiferayAddress thành OOAPIAddress
     * Hàm này gọi API Geolocation
     */
    private Mono<OOAPIAddress> transformSingleAddress(LiferayAddress lfAddr) {
        log.debug("Transforming address for ID: {}", lfAddr.getId());

        // Bước 1: Gọi API lấy Geolocation (giả sử chỉ lấy 1)
        Mono<LiferayGeolocation> geolocationMono = liferayService.getGeolocationsForAddress(lfAddr.getId())
                .map(geoResponse -> {
                    if (geoResponse.getItems() != null && !geoResponse.getItems().isEmpty()) {
                        return geoResponse.getItems().get(0); // Lấy cái đầu tiên
                    }
                    return null; // Không tìm thấy
                });

        // Bước 2: Chờ lấy Geolocation xong, sau đó build OOAPIAddress
        return geolocationMono.map(lfGeo -> {
            
            GeoLocation ooapiGeo = null;
            if (lfGeo != null && lfGeo.getLatitude() != null && lfGeo.getLongtituede() != null) {
                ooapiGeo = GeoLocation.builder()
                        .latitude(lfGeo.getLatitude())
                        .longitude(lfGeo.getLongtituede()) // Chú ý lỗi chính tả từ Liferay
                        .build();
            }

            // Lấy addressType từ picklist key
            String addrType = getPickListValue(lfAddr.getType(), "key", "postal");
            
            // Xử lý 'additional' và 'hamletArea'
            List<LocalizedString> additionalStrings = new java.util.ArrayList<>();
            if(lfAddr.getAdditional() != null && !lfAddr.getAdditional().isEmpty()) {
                additionalStrings.add(LocalizedString.builder().language("vi-VN").value(lfAddr.getAdditional()).build());
            }
            if(lfAddr.getHamletArea() != null && !lfAddr.getHamletArea().isEmpty()) {
                 additionalStrings.add(LocalizedString.builder().language("vi-VN-hamlet").value(lfAddr.getHamletArea()).build());
            }

            return OOAPIAddress.builder()
                    .addressType(addrType)
                    .street(lfAddr.getStreet())
                    .streetNumber(lfAddr.getStreetNumber() != null ? lfAddr.getStreetNumber().toString() : null)
                    .additional(additionalStrings)
                    .postalCode(lfAddr.getPostalCode())
                    .city(lfAddr.getCity())
                    .countryCode(lfAddr.getCountryCode())
                    .geolocation(ooapiGeo) // Gắn geolocation đã xử lý
                    .ext(new HashMap<>())
                    .build();
        });
    }

    /**
     * Lấy giá trị từ Picklist (Map)
     */
    private String getPickListValue(Map<String, String> picklist, String preferredKey, String defaultValue) {
        if (picklist == null) return defaultValue;
        String value = picklist.get(preferredKey);
        return (value != null && !value.isEmpty()) ? value : defaultValue;
    }

    /**
     * Gói một String đơn giản thành List<LocalizedString>
     */
    private List<LocalizedString> wrapInLocalizedString(String value) {
        if (value == null || value.isEmpty()) {
            return Collections.emptyList();
        }
        return Collections.singletonList(
                LocalizedString.builder().language("vi-VN").value(value).build()
        );
    }

    /**
     * Chuyển đổi danh sách offerings của một component sang OOAPI
     */
    public Mono<OOAPIOfferingResponse> transformComponentOfferings(
            String componentId, 
            Integer pageSize, 
            Integer pageNumber, 
            String consumer, 
            String q, 
            String teachingLanguage, 
            Boolean resultExpected, 
            String since, 
            String until, 
            String sort) {
        log.info("🚀 Starting Component Offerings transformation to OOAPI for component ID: {} with filters", componentId);

        // Bước 0: Xác định xem componentId là số (ID) hay UUID (ERC)
        // Nếu là ERC, cần lấy component trước để có ID số
        Mono<LiferayComponent> componentMono;
        if (componentId.matches("\\d+")) {
            // Là ID số, lấy component theo ID
            componentMono = liferayService.getComponentById(componentId);
        } else {
            // Là ERC, lấy component theo ERC
            componentMono = liferayService.getComponentByErc(componentId);
        }

        // Bước 1: Lấy component để có ID số, sau đó lấy danh sách ComponentOfferings
        return componentMono.flatMap(component -> {
            log.debug("Found component with ID: {} for componentId: {}", component.getId(), componentId);
            // Gọi API offerings với ID số và query parameters
            return liferayService.getComponentOfferings(
                    String.valueOf(component.getId()), 
                    pageSize, 
                    pageNumber, 
                    consumer, 
                    q, 
                    teachingLanguage, 
                    resultExpected, 
                    since, 
                    until, 
                    sort)
                .flatMap(componentOfferingResponse -> {
                    if (componentOfferingResponse.getItems() == null || componentOfferingResponse.getItems().isEmpty()) {
                        log.warn("⚠️ No component offerings found for component ID {}", componentId);
                        return Mono.just(OOAPIOfferingResponse.builder()
                                .pageSize(0)
                                .pageNumber(1)
                                .hasPreviousPage(false)
                                .hasNextPage(false)
                                .totalPages(0)
                                .items(Collections.emptyList())
                                .ext(new HashMap<>())
                                .build());
                    }

                    // Bước 2: Với mỗi ComponentOffering, lấy thông tin Offering, PriceInfo, Room và transform
                    Flux<OOAPIOffering> offeringsFlux = Flux.fromIterable(componentOfferingResponse.getItems())
                            .flatMap(componentOffering -> transformSingleComponentOffering(componentOffering));

                    // Bước 3: Tạo response với pagination
                    return offeringsFlux.collectList()
                            .map(offerings -> {
                                Integer responsePage = componentOfferingResponse.getPage() != null ? componentOfferingResponse.getPage() : 1;
                                Integer responsePageSize = componentOfferingResponse.getPageSize() != null ? componentOfferingResponse.getPageSize() : 20;
                                Integer responseLastPage = componentOfferingResponse.getLastPage() != null ? componentOfferingResponse.getLastPage() : 1;

                                return OOAPIOfferingResponse.builder()
                                        .pageSize(responsePageSize)
                                        .pageNumber(responsePage)
                                        .hasPreviousPage(responsePage > 1)
                                        .hasNextPage(responsePage < responseLastPage)
                                        .totalPages(responseLastPage)
                                        .items(offerings)
                                        .ext(new HashMap<>())
                                        .build();
                            });
                });
        });
    }

    /**
     * Transform một ComponentOffering đơn lẻ sang OOAPI Offering
     */
    private Mono<OOAPIOffering> transformSingleComponentOffering(vn.edu.ctu.component_gateway.dto.liferay.LiferayComponentOffering componentOffering) {
        log.debug("Transforming component offering ID: {}", componentOffering.getId());

        // Lấy thông tin Offering detail
        Mono<vn.edu.ctu.component_gateway.dto.liferay.LiferayOfferingResponse> offeringResponseMono =
                liferayService.getOfferingsForComponentOffering(componentOffering.getId());

        // Lấy thông tin Price
        Mono<List<OOAPIPriceInformation>> priceMono = offeringResponseMono
                .flatMap(offeringResp -> {
                    if (offeringResp.getItems() != null && !offeringResp.getItems().isEmpty()) {
                        vn.edu.ctu.component_gateway.dto.liferay.LiferayOffering offering = offeringResp.getItems().get(0);
                        return liferayService.getPriceInformationForOffering(offering.getId())
                                .map(costResp -> {
                                    if (costResp.getItems() == null || costResp.getItems().isEmpty()) {
                                        return Collections.<OOAPIPriceInformation>emptyList();
                                    }
                                    return costResp.getItems().stream()
                                            .map(this::transformPriceInformation)
                                            .collect(Collectors.toList());
                                });
                    }
                    return Mono.just(Collections.<OOAPIPriceInformation>emptyList());
                });

        // Lấy thông tin Room
        Mono<OOAPIRoom> roomMono = liferayService.getRoomsForComponentOffering(componentOffering.getId())
                .flatMap(roomResp -> {
                    if (roomResp.getItems() != null && !roomResp.getItems().isEmpty()) {
                        return transformRoom(roomResp.getItems().get(0));
                    }
                    return Mono.empty();
                });

        // Lấy addresses từ organization
        Mono<List<OOAPIAddress>> addressesMono = offeringResponseMono
                .flatMap(offeringResp -> {
                    if (offeringResp.getItems() != null && !offeringResp.getItems().isEmpty()) {
                        vn.edu.ctu.component_gateway.dto.liferay.LiferayOffering offering = offeringResp.getItems().get(0);
                        return liferayService.getAddressesForOrganization(offering.getOrganizationId())
                                .flatMap(addressResponse -> {
                                    if (addressResponse.getItems() == null || addressResponse.getItems().isEmpty()) {
                                        return Mono.just(Collections.<OOAPIAddress>emptyList());
                                    }
                                    return Flux.fromIterable(addressResponse.getItems())
                                            .flatMap(this::transformSingleAddress)
                                            .collectList();
                                });
                    }
                    return Mono.just(Collections.<OOAPIAddress>emptyList());
                });

        // Kết hợp tất cả
        return Mono.zip(offeringResponseMono, priceMono, roomMono, addressesMono)
                .map(tuple -> {
                    vn.edu.ctu.component_gateway.dto.liferay.LiferayOfferingResponse offeringResp = tuple.getT1();
                    List<OOAPIPriceInformation> priceInfo = tuple.getT2();
                    OOAPIRoom room = tuple.getT3();
                    List<OOAPIAddress> addresses = tuple.getT4();

                    if (offeringResp.getItems() == null || offeringResp.getItems().isEmpty()) {
                        log.warn("⚠️ No offering details found for component offering ID {}", componentOffering.getId());
                        return null;
                    }

                    vn.edu.ctu.component_gateway.dto.liferay.LiferayOffering lfOffering = offeringResp.getItems().get(0);

                    // Build OOAPI Offering
                    PrimaryCode primaryCode = PrimaryCode.builder()
                            .codeType("componentCode")
                            .code(lfOffering.getPrimaryCode() != null && !lfOffering.getPrimaryCode().isEmpty() 
                                    ? lfOffering.getPrimaryCode() 
                                    : lfOffering.getOfferingID())
                            .build();

                    List<LocalizedString> names = wrapInLocalizedString(lfOffering.getName());
                    List<LocalizedString> descriptions = wrapInLocalizedString(lfOffering.getDescription());

                    // Xử lý modeOfDelivery
                    List<String> modeOfDelivery = (lfOffering.getModeOfDelivery() != null)
                            ? Collections.singletonList(getPickListValue(lfOffering.getModeOfDelivery(), "key", "online"))
                            : Collections.emptyList();

                    // Xử lý resultValueType
                    String resultValueType = null;
                    if (lfOffering.getResultValueType() != null && !lfOffering.getResultValueType().isEmpty()) {
                        resultValueType = getPickListValue(lfOffering.getResultValueType().get(0), "key", null);
                    }

                    // Xử lý otherCodes
                    List<Code> otherCodes = new java.util.ArrayList<>();
                    if (lfOffering.getOtherCodes() != null && !lfOffering.getOtherCodes().isEmpty()) {
                        otherCodes.add(Code.builder().codeType("componentCode").code(lfOffering.getOtherCodes()).build());
                    }
                    otherCodes.add(Code.builder().codeType("liferayId").code(String.valueOf(lfOffering.getId())).build());

                    return OOAPIOffering.builder()
                            .offeringId(lfOffering.getExternalReferenceCode())
                            .primaryCode(primaryCode)
                            .offeringType(getPickListValue(lfOffering.getOfferingType(), "key", "component"))
                            .academicSession(lfOffering.getAcademicSessionERC())
                            .name(names)
                            .abbreviation(lfOffering.getAbbreviation())
                            .description(descriptions)
                            .teachingLanguage(lfOffering.getTeachingLanguage())
                            .modeOfDelivery(modeOfDelivery)
                            .maxNumberStudents(lfOffering.getMaxNumberStudents())
                            .enrolledNumberStudents(lfOffering.getEnrolledNumberStudents())
                            .pendingNumberStudents(lfOffering.getPendingNumberStudents())
                            .minNumberStudents(lfOffering.getMinNumberStudents())
                            .resultExpected(lfOffering.getResultExpected())
                            .resultValueType(resultValueType)
                            .link(lfOffering.getLink())
                            .otherCodes(otherCodes)
                            .consumers(Collections.emptyList())
                            .ext(new HashMap<>())
                            .startDateTime(lfOffering.getStartDate())
                            .endDateTime(lfOffering.getEndDate())
                            .enrollStartDate(lfOffering.getEnrollStartDate())
                            .enrollEndDate(lfOffering.getEnrollEndDate())
                            .resultWeight(componentOffering.getResultWeight())
                            .addresses(addresses)
                            .priceInformation(priceInfo)
                            .room(room)
                            .component(componentOffering.getComponentERC())
                            .courseOffering(componentOffering.getCourseOfferingERC())
                            .organization(lfOffering.getOrganizationERC())
                            .build();
                })
                .filter(offering -> offering != null); // Filter out nulls
    }

    /**
     * Transform Price Information
     */
    private OOAPIPriceInformation transformPriceInformation(vn.edu.ctu.component_gateway.dto.liferay.LiferayCost cost) {
        List<LocalizedString> displayAmount = Collections.emptyList();
        if (cost.getDisplayAmount() != null && !cost.getDisplayAmount().isEmpty()) {
            displayAmount = wrapInLocalizedString(cost.getDisplayAmount());
        }

        return OOAPIPriceInformation.builder()
                .costType(getPickListValue(cost.getCostType(), "key", "total costs"))
                .amount(cost.getAmounts())
                .vatAmount(cost.getVatAmount())
                .amountWithoutVat(cost.getAmountWithoutVat())
                .currency(cost.getCurrency())
                .displayAmount(displayAmount)
                .ext(new HashMap<>())
                .build();
    }

    /**
     * Transform Room
     */
    private Mono<OOAPIRoom> transformRoom(vn.edu.ctu.component_gateway.dto.liferay.LiferayRoom room) {
        PrimaryCode primaryCode = PrimaryCode.builder()
                .codeType("componentCode")
                .code(room.getPrimaryCode() != null && !room.getPrimaryCode().isEmpty() 
                        ? room.getPrimaryCode() 
                        : room.getRoomID())
                .build();

        List<Code> otherCodes = new java.util.ArrayList<>();
        if (room.getOtherCodes() != null && !room.getOtherCodes().isEmpty()) {
            otherCodes.add(Code.builder().codeType("componentCode").code(room.getOtherCodes()).build());
        }
        otherCodes.add(Code.builder().codeType("liferayId").code(String.valueOf(room.getId())).build());

        // Lấy geolocation nếu có ID
        Mono<GeoLocation> geolocationMono = Mono.justOrEmpty(room.getGeolocationId())
                .flatMap(geoId -> {
                    log.info("📍 Fetching geolocation for room {} with geolocation ID: {}", room.getName(), geoId);
                    return liferayService.getGeolocationById(geoId);
                })
                .map(liferayGeo -> GeoLocation.builder()
                        .latitude(liferayGeo.getLatitude())
                        .longitude(liferayGeo.getLongtituede()) // Note: typo from Liferay API
                        .build())
                .doOnNext(geo -> log.info("✅ Geolocation found: lat={}, lon={}", geo.getLatitude(), geo.getLongitude()))
                .onErrorResume(e -> {
                    log.warn("⚠️ Could not fetch geolocation for room {}: {}", room.getName(), e.getMessage());
                    return Mono.empty();
                });

        return geolocationMono
                .defaultIfEmpty(GeoLocation.builder().build()) // Empty geolocation if not found
                .map(geolocation -> OOAPIRoom.builder()
                        .roomId(room.getExternalReferenceCode())
                        .primaryCode(primaryCode)
                        .roomType(getPickListValue(room.getRoomType(), "key", "general"))
                        .abbreviation(room.getAbbreviation())
                        .name(wrapInLocalizedString(room.getName()))
                        .description(wrapInLocalizedString(room.getDescription()))
                        .totalSeats(room.getTotalSeats())
                        .availableSeats(room.getAvailableSeats())
                        .floor(room.getFloor())
                        .wing(room.getWing())
                        .geolocation(geolocation.getLatitude() != null ? geolocation : null)
                        .otherCodes(otherCodes)
                        .building(room.getBuildingERC())
                        .consumers(Collections.emptyList())
                        .ext(new HashMap<>())
                        .build());
    }
}