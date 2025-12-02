package vn.edu.ctu.unified_ooapi_gateway.service.offering;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.offering.liferay.*;
import vn.edu.ctu.unified_ooapi_gateway.dto.offering.ooapi.*;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service("offeringTransformService")
@RequiredArgsConstructor
public class TransformService {

    private final LiferayService liferayService;

    /**
     * ChuyÃ¡Â»Æ’n Ã„â€˜Ã¡Â»â€¢i mÃ¡Â»â„¢t Offering (theo ID) sang chuÃ¡ÂºÂ©n OOAPI
     */
    public Mono<OOAPIOffering> transformOfferingById(Long id) {
        log.info("Ã°Å¸Å¡â‚¬ Starting Offering transformation to OOAPI for ID: {}", id);

        // BÃ†Â°Ã¡Â»â€ºc 1: LÃ¡ÂºÂ¥y offering gÃ¡Â»â€˜c
        Mono<LiferayOffering> offeringMono = liferayService.getOfferingById(id);
        return transformOffering(offeringMono);
    }

    /**
     * ChuyÃ¡Â»Æ’n Ã„â€˜Ã¡Â»â€¢i mÃ¡Â»â„¢t Offering (theo ERC) sang chuÃ¡ÂºÂ©n OOAPI
     */
    public Mono<OOAPIOffering> transformOfferingByErc(String erc) {
        log.info("Ã°Å¸Å¡â‚¬ Starting Offering transformation to OOAPI for ERC: {}", erc);

        // BÃ†Â°Ã¡Â»â€ºc 1: LÃ¡ÂºÂ¥y offering gÃ¡Â»â€˜c
        Mono<LiferayOffering> offeringMono = liferayService.getOfferingByErc(erc);
        return transformOffering(offeringMono);
    }

    /**
     * HÃƒÂ m chung Ã„â€˜Ã¡Â»Æ’ chuyÃ¡Â»Æ’n Ã„â€˜Ã¡Â»â€¢i Offering
     */
    private Mono<OOAPIOffering> transformOffering(Mono<LiferayOffering> offeringMono) {

        // BÃ†Â°Ã¡Â»â€ºc 2: DÃ¡Â»Â±a vÃƒÂ o offering, lÃ¡ÂºÂ¥y danh sÃƒÂ¡ch address (Ã„â€˜ÃƒÂ£ gÃ¡Â»â„¢p geolocation)
        Mono<List<OOAPIAddress>> ooapiAddressesMono = offeringMono.flatMap(lfOffering -> {
            log.debug("Offering has Organization ID: {}", lfOffering.getOrganizationId());
            // LÃ¡ÂºÂ¥y danh sÃƒÂ¡ch Address cho Organization
            return liferayService.getAddressesForOrganization(lfOffering.getOrganizationId())
                    .flatMap(addressResponse -> {
                        if (addressResponse.getItems() == null || addressResponse.getItems().isEmpty()) {
                            log.warn("Ã¢Å¡Â Ã¯Â¸Â No addresses found for org ID {}", lfOffering.getOrganizationId());
                            return Mono.just(Collections.<OOAPIAddress>emptyList());
                        }
                        // VÃ¡Â»â€ºi mÃ¡Â»â€”i address, gÃ¡Â»Âi thÃƒÂªm geolocation
                        return Flux.fromIterable(addressResponse.getItems())
                                .flatMap(this::transformSingleAddress) // HÃƒÂ m nÃƒÂ y gÃ¡Â»Âi geolocation bÃƒÂªn trong
                                .collectList();
                    });
        });

        // BÃ†Â°Ã¡Â»â€ºc 2.5: LÃ¡ÂºÂ¥y price information cho offering
        Mono<List<PriceInformation>> priceInformationMono = offeringMono.flatMap(lfOffering -> {
            log.debug("Offering has ID: {}", lfOffering.getId());
            return liferayService.getPriceInformationForOffering(lfOffering.getId())
                    .map(costResponse -> {
                        if (costResponse.getItems() == null || costResponse.getItems().isEmpty()) {
                            log.warn("Ã¢Å¡Â Ã¯Â¸Â No price information found for offering ID {}", lfOffering.getId());
                            return Collections.<PriceInformation>emptyList();
                        }
                        return costResponse.getItems().stream()
                                .map(this::transformPriceInformation)
                                .collect(Collectors.toList());
                    });
        });

        // BÃ†Â°Ã¡Â»â€ºc 2.6: LÃ¡ÂºÂ¥y CourseOffering nÃ¡ÂºÂ¿u cÃƒÂ³ (Ã„â€˜Ã¡Â»Æ’ lÃ¡ÂºÂ¥y course vÃƒÂ  programOffering ERC thÃ¡Â»Â±c sÃ¡Â»Â±)
        Mono<LiferayCourseOffering> courseOfferingMono = offeringMono.flatMap(lfOffering -> {
            if (lfOffering.getCourseOfferingId() != null && lfOffering.getCourseOfferingId() > 0) {
                log.debug("Offering has CourseOffering ID: {}", lfOffering.getCourseOfferingId());
                return liferayService.getCourseOfferingById(lfOffering.getCourseOfferingId());
            }
            return Mono.empty();
        });

        // BÃ†Â°Ã¡Â»â€ºc 2.7: LÃ¡ÂºÂ¥y ComponentOffering nÃ¡ÂºÂ¿u cÃƒÂ³ (Ã„â€˜Ã¡Â»Æ’ lÃ¡ÂºÂ¥y component vÃƒÂ  courseOffering ERC thÃ¡Â»Â±c sÃ¡Â»Â±)
        Mono<LiferayComponentOffering> componentOfferingMono = offeringMono.flatMap(lfOffering -> {
            if (lfOffering.getComponentOfferingId() != null && lfOffering.getComponentOfferingId() > 0) {
                log.debug("Offering has ComponentOffering ID: {}", lfOffering.getComponentOfferingId());
                return liferayService.getComponentOfferingById(lfOffering.getComponentOfferingId());
            }
            return Mono.empty();
        });

        // BÃ†Â°Ã¡Â»â€ºc 2.8: LÃ¡ÂºÂ¥y Rooms cho ComponentOffering nÃ¡ÂºÂ¿u cÃƒÂ³
        Mono<List<Room>> roomsMono = componentOfferingMono.flatMap(componentOffering -> {
            if (componentOffering != null && componentOffering.getId() != null && componentOffering.getId() > 0) {
                log.debug("ComponentOffering has ID: {}", componentOffering.getId());
                return liferayService.getRoomsForComponentOffering(componentOffering.getId())
                        .flatMap(roomResponse -> {
                            if (roomResponse.getItems() == null || roomResponse.getItems().isEmpty()) {
                                log.warn("Ã¢Å¡Â Ã¯Â¸Â No rooms found for component offering ID {}", componentOffering.getId());
                                return Mono.just(Collections.<Room>emptyList());
                            }
                            // VÃ¡Â»â€ºi mÃ¡Â»â€”i room, gÃ¡Â»Âi thÃƒÂªm geolocation
                            return Flux.fromIterable(roomResponse.getItems())
                                    .flatMap(this::transformSingleRoom) // HÃƒÂ m nÃƒÂ y gÃ¡Â»Âi geolocation bÃƒÂªn trong
                                    .collectList();
                        });
            }
            return Mono.just(Collections.<Room>emptyList());
        }).defaultIfEmpty(Collections.emptyList());

        // BÃ†Â°Ã¡Â»â€ºc 3: KÃ¡ÂºÂ¿t hÃ¡Â»Â£p cÃ¡ÂºÂ£ Offering, Address, Price Information, CourseOffering, ComponentOffering vÃƒÂ  Rooms Ã„â€˜ÃƒÂ£ xÃ¡Â»Â­ lÃƒÂ½
        return Mono.zip(offeringMono, ooapiAddressesMono, priceInformationMono, courseOfferingMono.defaultIfEmpty(new LiferayCourseOffering()), componentOfferingMono.defaultIfEmpty(new LiferayComponentOffering()), roomsMono)
                .map(tuple -> {
                    LiferayOffering lfOff = tuple.getT1();
                    List<OOAPIAddress> ooapiAddresses = tuple.getT2();
                    List<PriceInformation> priceInfo = tuple.getT3();
                    LiferayCourseOffering courseOffering = tuple.getT4();
                    LiferayComponentOffering componentOffering = tuple.getT5();
                    List<Room> rooms = tuple.getT6();

                    log.info("Ã¢Å“â€¦ Combining Offering '{}' with {} addresses and {} price items", lfOff.getName(), ooapiAddresses.size(), priceInfo.size());

                    // --- BÃ¡ÂºÂ¯t Ã„â€˜Ã¡ÂºÂ§u quÃƒÂ¡ trÃƒÂ¬nh ÃƒÂ¡nh xÃ¡ÂºÂ¡ ---

                    PrimaryCode primaryCode = PrimaryCode.builder()
                            .codeType("offeringCode")
                            .code(lfOff.getPrimaryCode() != null ? lfOff.getPrimaryCode() : lfOff.getOfferingID())
                            .build();

                    List<LocalizedString> names = wrapInLocalizedString(lfOff.getName());
                    List<LocalizedString> descriptions = wrapInLocalizedString(lfOff.getDescription());

                    // XÃ¡Â»Â­ lÃƒÂ½ mÃ¡ÂºÂ£ng picklist (Liferay lÃƒÂ  1 object, OOAPI lÃƒÂ  1 list string)
                    String modeOfDeliveryKey = getPickListValue(lfOff.getModeOfDelivery(), "key", null);
                    List<String> modeOfDelivery = (modeOfDeliveryKey != null) ? 
                            Collections.singletonList(modeOfDeliveryKey) : Collections.emptyList();
                    
                    // XÃ¡Â»Â­ lÃƒÂ½ Liferay List<Map> sang OOAPI String
                    String resultValueType = (lfOff.getResultValueType() != null && !lfOff.getResultValueType().isEmpty()) ?
                            getPickListValue(lfOff.getResultValueType().get(0), "key", null) : null;

                    // XÃ¡Â»Â­ lÃƒÂ½ OtherCodes
                    List<Code> otherCodes = new java.util.ArrayList<>();
                    if (lfOff.getOtherCodes() != null && !lfOff.getOtherCodes().isEmpty()) {
                        otherCodes.add(Code.builder().codeType("offeringCode").code(lfOff.getOtherCodes()).build());
                    }
                    otherCodes.add(Code.builder().codeType("liferayId").code(String.valueOf(lfOff.getId())).build());

                    // LÃ¡ÂºÂ¥y offering type Ã„â€˜Ã¡Â»Æ’ xÃ¡Â»Â­ lÃƒÂ½ logic
                    String offeringTypeValue = getPickListValue(lfOff.getOfferingType(), "key", "component");
                    
                    // Build offering vÃ¡Â»â€ºi cÃƒÂ¡c trÃ†Â°Ã¡Â»Âng phÃ¡Â»Â¥ thuÃ¡Â»â„¢c vÃƒÂ o offering type
                    OOAPIOffering.OOAPIOfferingBuilder builder = OOAPIOffering.builder()
                            .offeringId(lfOff.getExternalReferenceCode())
                            .primaryCode(primaryCode)
                            .offeringType(offeringTypeValue)
                            .academicSession(lfOff.getAcademicSessionERC())
                            .name(names)
                            .abbreviation(lfOff.getAbbreviation())
                            .description(descriptions)
                            .teachingLanguage(lfOff.getTeachingLanguage())
                            .modeOfDelivery(modeOfDelivery)
                            .maxNumberStudents(lfOff.getMaxNumberStudents())
                            .enrolledNumberStudents(lfOff.getEnrolledNumberStudents())
                            .pendingNumberStudents(lfOff.getPendingNumberStudents())
                            .minNumberStudents(lfOff.getMinNumberStudents())
                            .resultExpected(lfOff.getResultExpected())
                            .resultValueType(resultValueType)
                            .link(lfOff.getLink())
                            .otherCodes(otherCodes)
                            .consumers(Collections.emptyList())
                            .ext(new HashMap<>())
                            // Dates (Ã„â€˜Ã¡Â»â€¹nh dÃ¡ÂºÂ¡ng lÃ¡ÂºÂ¡i nÃ¡ÂºÂ¿u cÃ¡ÂºÂ§n)
                            .startDate(formatDate(lfOff.getStartDate()))
                            .endDate(formatDate(lfOff.getEndDate()))
                            .enrollStartDate(formatDate(lfOff.getEnrollStartDate()))
                            .enrollEndDate(formatDate(lfOff.getEnrollEndDate()))
                            .flexibleEntryPeriodStart(formatDate(lfOff.getFlexibleEntryPeriodStart()))
                            .flexibleEntryPeriodEnd(formatDate(lfOff.getFlexibleEntryPeriodEnd()))
                            // GÃ¡ÂºÂ¯n danh sÃƒÂ¡ch address Ã„â€˜ÃƒÂ£ xÃ¡Â»Â­ lÃƒÂ½
                            .addresses(ooapiAddresses)
                            // GÃ¡ÂºÂ¯n price information
                            .priceInformation(priceInfo)
                            // Organization luÃƒÂ´n cÃƒÂ³
                            .organization(lfOff.getOrganizationERC());
                    
                    // XÃ¡Â»Â­ lÃƒÂ½ cÃƒÂ¡c trÃ†Â°Ã¡Â»Âng liÃƒÂªn kÃ¡ÂºÂ¿t theo offering type
                    if ("program".equalsIgnoreCase(offeringTypeValue)) {
                        // offeringType = "program": cÃƒÂ³ program, KHÃƒâ€NG cÃƒÂ³ component, course, programOffering
                        builder.program(lfOff.getProgramERC());
                        log.debug("Program offering - added program: {}", lfOff.getProgramERC());
                        
                    } else if ("course".equalsIgnoreCase(offeringTypeValue)) {
                        // offeringType = "course": cÃƒÂ³ course, programOffering, KHÃƒâ€NG cÃƒÂ³ program, component
                        // LÃ¡ÂºÂ¥y course ERC vÃƒÂ  programOffering ERC tÃ¡Â»Â« CourseOffering object
                        String courseERC = null;
                        String programOfferingERC = null;
                        
                        if (courseOffering != null && courseOffering.getId() != null) {
                            // Ã†Â¯u tiÃƒÂªn lÃ¡ÂºÂ¥y tÃ¡Â»Â« field r_courseOfferings_c_courseERC (Course ERC)
                            courseERC = courseOffering.getCourseERC();
                            // NÃ¡ÂºÂ¿u khÃƒÂ´ng cÃƒÂ³, fallback sang courseOfferingsERC
                            if (courseERC == null || courseERC.isEmpty()) {
                                courseERC = courseOffering.getCourseOfferingsERC();
                            }
                            
                            // Ã†Â¯u tiÃƒÂªn lÃ¡ÂºÂ¥y tÃ¡Â»Â« field r_programOfferings_c_programOfferingERC (ProgramOffering ERC)
                            programOfferingERC = courseOffering.getProgramOfferingERC();
                            // NÃ¡ÂºÂ¿u khÃƒÂ´ng cÃƒÂ³, fallback sang programOfferingsERC
                            if (programOfferingERC == null || programOfferingERC.isEmpty()) {
                                programOfferingERC = courseOffering.getProgramOfferingsERC();
                            }
                        }
                        
                        // Fallback cuÃ¡Â»â€˜i cÃƒÂ¹ng vÃ¡Â»Â Offering nÃ¡ÂºÂ¿u CourseOffering khÃƒÂ´ng cÃƒÂ³
                        if (courseERC == null || courseERC.isEmpty()) {
                            courseERC = lfOff.getCourseERC();
                        }
                        if (programOfferingERC == null || programOfferingERC.isEmpty()) {
                            programOfferingERC = lfOff.getProgramERC();
                        }
                        
                        builder.course(courseERC)
                               .programOffering(programOfferingERC);
                        log.debug("Course offering - added course: {}, programOffering: {}", courseERC, programOfferingERC);
                        
                    } else if ("component".equalsIgnoreCase(offeringTypeValue)) {
                        // offeringType = "component": cÃƒÂ³ room, component, courseOffering (ERC), KHÃƒâ€NG cÃƒÂ³ program, programOffering, course
                        // LÃ¡ÂºÂ¥y component ERC vÃƒÂ  courseOffering ERC tÃ¡Â»Â« ComponentOffering object
                        String componentERC = null;
                        String courseOfferingERC = null;
                        
                        if (componentOffering != null && componentOffering.getId() != null) {
                            // Ã†Â¯u tiÃƒÂªn lÃ¡ÂºÂ¥y tÃ¡Â»Â« field r_offerings_c_componentERC (Component ERC)
                            componentERC = componentOffering.getComponentERC();
                            // NÃ¡ÂºÂ¿u khÃƒÂ´ng cÃƒÂ³, fallback sang componentOfferingsERC
                            if (componentERC == null || componentERC.isEmpty()) {
                                componentERC = componentOffering.getComponentOfferingsERC();
                            }
                            
                            // LÃ¡ÂºÂ¥y r_componentOfferings_c_courseOfferingERC (CourseOffering ERC - parent)
                            courseOfferingERC = componentOffering.getCourseOfferingERC();
                        }
                        
                        // Fallback cuÃ¡Â»â€˜i cÃƒÂ¹ng vÃ¡Â»Â Offering nÃ¡ÂºÂ¿u ComponentOffering khÃƒÂ´ng cÃƒÂ³
                        if (componentERC == null || componentERC.isEmpty()) {
                            componentERC = lfOff.getComponentERC();
                        }
                        
                        builder.component(componentERC)
                               .courseOffering(courseOfferingERC)
                               .room(rooms);
                        log.debug("Component offering - added component: {}, courseOffering: {}, rooms: {}", componentERC, courseOfferingERC, rooms.size());
                    }
                    
                    return builder.build();
                });
    }

    /**
     * ChuyÃ¡Â»Æ’n Ã„â€˜Ã¡Â»â€¢i mÃ¡Â»â„¢t LiferayCost thÃƒÂ nh PriceInformation
     */
    private PriceInformation transformPriceInformation(LiferayCost lfCost) {
        log.debug("Transforming price information for cost ID: {}", lfCost.getId());
        
        String costTypeKey = getPickListValue(lfCost.getCostType(), "key", null);
        
        // Parse displayAmount thÃƒÂ nh list LocalizedString
        // VÃƒÂ­ dÃ¡Â»Â¥: "6.000.000 VND, 5.100.999 VND" -> mÃƒÂºltiples entries
        List<LocalizedString> displayAmounts = new java.util.ArrayList<>();
        if (lfCost.getDisplayAmount() != null && !lfCost.getDisplayAmount().isEmpty()) {
            displayAmounts.add(LocalizedString.builder()
                    .language("vi-VN")
                    .value(lfCost.getDisplayAmount())
                    .build());
        }
        
        return PriceInformation.builder()
                .costType(costTypeKey)
                .amount(lfCost.getAmounts())
                .vatAmount(lfCost.getVatAmount())
                .amountWithoutVat(lfCost.getAmountWithoutVat())
                .currency(lfCost.getCurrency())
                .displayAmount(displayAmounts)
                .ext(new HashMap<>())
                .build();
    }

    /**
     * ChuyÃ¡Â»Æ’n Ã„â€˜Ã¡Â»â€¢i mÃ¡Â»â„¢t LiferayRoom thÃƒÂ nh Room (OOAPI)
     * HÃƒÂ m nÃƒÂ y gÃ¡Â»Âi API Geolocation
     */
    private Mono<Room> transformSingleRoom(LiferayRoom lfRoom) {
        log.debug("Transforming room for ID: {}", lfRoom.getId());

        // BÃ†Â°Ã¡Â»â€ºc 1: GÃ¡Â»Âi API lÃ¡ÂºÂ¥y Geolocation nÃ¡ÂºÂ¿u cÃƒÂ³ geoLocationId
        Mono<LiferayGeolocation> geolocationMono = Mono.justOrEmpty(lfRoom.getGeoLocationId())
                .filter(id -> id > 0)
                .flatMap(liferayService::getGeolocationById)
                .defaultIfEmpty(new LiferayGeolocation());

        // BÃ†Â°Ã¡Â»â€ºc 2: ChÃ¡Â»Â lÃ¡ÂºÂ¥y Geolocation xong, sau Ã„â€˜ÃƒÂ³ build Room
        return geolocationMono.map(lfGeo -> {
            
            GeoLocation ooapiGeo = null;
            if (lfGeo != null && lfGeo.getLatitude() != null && lfGeo.getLongtituede() != null) {
                ooapiGeo = GeoLocation.builder()
                        .latitude(lfGeo.getLatitude())
                        .longitude(lfGeo.getLongtituede())
                        .build();
            }

            // LÃ¡ÂºÂ¥y roomType tÃ¡Â»Â« Map (Liferay picklist)
            String roomTypeValue = null;
            if (lfRoom.getRoomType() != null && !lfRoom.getRoomType().isEmpty()) {
                roomTypeValue = getPickListValue(lfRoom.getRoomType(), "key", null);
            }

            PrimaryCode primaryCode = null;
            if (lfRoom.getRoomID() != null && !lfRoom.getRoomID().isEmpty()) {
                primaryCode = PrimaryCode.builder()
                        .codeType("roomCode")
                        .code(lfRoom.getRoomID())
                        .build();
            }

            List<LocalizedString> names = wrapInLocalizedString(lfRoom.getName());
            List<LocalizedString> descriptions = wrapInLocalizedString(lfRoom.getDescription());

            return Room.builder()
                    .roomId(lfRoom.getExternalReferenceCode())
                    .primaryCode(primaryCode)
                    .abbreviation(lfRoom.getAbbreviation())
                    .name(names)
                    .description(descriptions)
                    .roomType(roomTypeValue)
                    .totalSeats(lfRoom.getTotalSeats())
                    .availableSeats(lfRoom.getAvailableSeats())
                    .floor(lfRoom.getFloor())
                    .wing(lfRoom.getWing())
                    .geolocation(ooapiGeo)
                    .ext(new HashMap<>())
                    .build();
        });
    }

    /**
     * ChuyÃ¡Â»Æ’n Ã„â€˜Ã¡Â»â€¢i mÃ¡Â»â„¢t LiferayAddress thÃƒÂ nh OOAPIAddress
     * HÃƒÂ m nÃƒÂ y gÃ¡Â»Âi API Geolocation
     */
    private Mono<OOAPIAddress> transformSingleAddress(LiferayAddress lfAddr) {
        log.debug("Transforming address for ID: {}", lfAddr.getId());

        // BÃ†Â°Ã¡Â»â€ºc 1: GÃ¡Â»Âi API lÃ¡ÂºÂ¥y Geolocation (giÃ¡ÂºÂ£ sÃ¡Â»Â­ chÃ¡Â»â€° lÃ¡ÂºÂ¥y 1)
        Mono<LiferayGeolocation> geolocationMono = liferayService.getGeolocationsForAddress(lfAddr.getId())
                .map(geoResponse -> {
                    if (geoResponse.getItems() != null && !geoResponse.getItems().isEmpty()) {
                        return geoResponse.getItems().get(0); // LÃ¡ÂºÂ¥y cÃƒÂ¡i Ã„â€˜Ã¡ÂºÂ§u tiÃƒÂªn
                    }
                    return null; // KhÃƒÂ´ng tÃƒÂ¬m thÃ¡ÂºÂ¥y
                });

        // BÃ†Â°Ã¡Â»â€ºc 2: ChÃ¡Â»Â lÃ¡ÂºÂ¥y Geolocation xong, sau Ã„â€˜ÃƒÂ³ build OOAPIAddress
        return geolocationMono.map(lfGeo -> {
            
            GeoLocation ooapiGeo = null;
            if (lfGeo != null && lfGeo.getLatitude() != null && lfGeo.getLongtituede() != null) {
                ooapiGeo = GeoLocation.builder()
                        .latitude(lfGeo.getLatitude())
                        .longitude(lfGeo.getLongtituede()) // ChÃƒÂº ÃƒÂ½ lÃ¡Â»â€”i chÃƒÂ­nh tÃ¡ÂºÂ£ tÃ¡Â»Â« Liferay
                        .build();
            }

            String addrType = getPickListValue(lfAddr.getType(), "key", "postal");
            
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
                    .geolocation(ooapiGeo) // GÃ¡ÂºÂ¯n geolocation Ã„â€˜ÃƒÂ£ xÃ¡Â»Â­ lÃƒÂ½
                    .ext(new HashMap<>())
                    .build();
        });
    }

    /**
     * LÃ¡ÂºÂ¥y giÃƒÂ¡ trÃ¡Â»â€¹ tÃ¡Â»Â« Picklist (Map)
     */
    private String getPickListValue(Map<String, String> picklist, String preferredKey, String defaultValue) {
        if (picklist == null) return defaultValue;
        String value = picklist.get(preferredKey);
        return (value != null && !value.isEmpty()) ? value : defaultValue;
    }

    /**
     * GÃƒÂ³i mÃ¡Â»â„¢t String Ã„â€˜Ã†Â¡n giÃ¡ÂºÂ£n thÃƒÂ nh List<LocalizedString>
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
     * Ã„ÂÃ¡Â»â€¹nh dÃ¡ÂºÂ¡ng ngÃƒÂ y "yyyy-MM-ddTHH:mm:ss.SSSZ" sang "yyyy-MM-dd"
     */
     private String formatDate(String dateTimeString) {
        if (dateTimeString == null || dateTimeString.length() < 10) {
            return null;
        }
        return dateTimeString.substring(0, 10); // LÃ¡ÂºÂ¥y 10 kÃƒÂ½ tÃ¡Â»Â± Ã„â€˜Ã¡ÂºÂ§u tiÃƒÂªn
     }
}