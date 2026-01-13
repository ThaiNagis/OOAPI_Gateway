package vn.edu.ctu.offering_gateway.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.edu.ctu.offering_gateway.dto.liferay.*;
import vn.edu.ctu.offering_gateway.dto.ooapi.*;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransformService {

    private final LiferayService liferayService;

    /**
     * Chuyển đổi một Offering (theo ID) sang chuẩn OOAPI
     */
    public Mono<OOAPIOffering> transformOfferingById(Long id) {
        log.info("🚀 Starting Offering transformation to OOAPI for ID: {}", id);

        // Bước 1: Lấy offering gốc
        Mono<LiferayOffering> offeringMono = liferayService.getOfferingById(id);
        return transformOffering(offeringMono);
    }

    /**
     * Chuyển đổi một Offering (theo ERC) sang chuẩn OOAPI
     */
    public Mono<OOAPIOffering> transformOfferingByErc(String erc) {
        log.info("🚀 Starting Offering transformation to OOAPI for ERC: {}", erc);

        // Bước 1: Lấy offering gốc
        Mono<LiferayOffering> offeringMono = liferayService.getOfferingByErc(erc);
        return transformOffering(offeringMono);
    }

    /**
     * Hàm chung để chuyển đổi Offering
     */
    private Mono<OOAPIOffering> transformOffering(Mono<LiferayOffering> offeringMono) {

        // Bước 2: Dựa vào offering, lấy danh sách address (đã gộp geolocation)
        Mono<List<OOAPIAddress>> ooapiAddressesMono = offeringMono.flatMap(lfOffering -> {
            log.debug("Offering has Organization ID: {}", lfOffering.getOrganizationId());
            // Lấy danh sách Address cho Organization
            return liferayService.getAddressesForOrganization(lfOffering.getOrganizationId())
                    .flatMap(addressResponse -> {
                        if (addressResponse.getItems() == null || addressResponse.getItems().isEmpty()) {
                            log.warn("⚠️ No addresses found for org ID {}", lfOffering.getOrganizationId());
                            return Mono.just(Collections.<OOAPIAddress>emptyList());
                        }
                        // Với mỗi address, gọi thêm geolocation
                        return Flux.fromIterable(addressResponse.getItems())
                                .flatMap(this::transformSingleAddress) // Hàm này gọi geolocation bên trong
                                .collectList();
                    });
        });

        // Bước 2.5: Lấy price information cho offering
        Mono<List<PriceInformation>> priceInformationMono = offeringMono.flatMap(lfOffering -> {
            log.debug("Offering has ID: {}", lfOffering.getId());
            return liferayService.getPriceInformationForOffering(lfOffering.getId())
                    .map(costResponse -> {
                        if (costResponse.getItems() == null || costResponse.getItems().isEmpty()) {
                            log.warn("⚠️ No price information found for offering ID {}", lfOffering.getId());
                            return Collections.<PriceInformation>emptyList();
                        }
                        return costResponse.getItems().stream()
                                .map(this::transformPriceInformation)
                                .collect(Collectors.toList());
                    });
        });

        // Bước 2.6: Lấy CourseOffering nếu có (để lấy course và programOffering ERC thực sự)
        Mono<LiferayCourseOffering> courseOfferingMono = offeringMono.flatMap(lfOffering -> {
            if (lfOffering.getCourseOfferingId() != null && lfOffering.getCourseOfferingId() > 0) {
                log.debug("Offering has CourseOffering ID: {}", lfOffering.getCourseOfferingId());
                return liferayService.getCourseOfferingById(lfOffering.getCourseOfferingId());
            }
            return Mono.empty();
        });

        // Bước 2.7: Lấy ComponentOffering nếu có (để lấy component và courseOffering ERC thực sự)
        Mono<LiferayComponentOffering> componentOfferingMono = offeringMono.flatMap(lfOffering -> {
            if (lfOffering.getComponentOfferingId() != null && lfOffering.getComponentOfferingId() > 0) {
                log.debug("Offering has ComponentOffering ID: {}", lfOffering.getComponentOfferingId());
                return liferayService.getComponentOfferingById(lfOffering.getComponentOfferingId());
            }
            return Mono.empty();
        });

        // Bước 2.8: Lấy Rooms cho ComponentOffering nếu có
        Mono<List<Room>> roomsMono = componentOfferingMono.flatMap(componentOffering -> {
            if (componentOffering != null && componentOffering.getId() != null && componentOffering.getId() > 0) {
                log.debug("ComponentOffering has ID: {}", componentOffering.getId());
                return liferayService.getRoomsForComponentOffering(componentOffering.getId())
                        .flatMap(roomResponse -> {
                            if (roomResponse.getItems() == null || roomResponse.getItems().isEmpty()) {
                                log.warn("⚠️ No rooms found for component offering ID {}", componentOffering.getId());
                                return Mono.just(Collections.<Room>emptyList());
                            }
                            // Với mỗi room, gọi thêm geolocation
                            return Flux.fromIterable(roomResponse.getItems())
                                    .flatMap(this::transformSingleRoom) // Hàm này gọi geolocation bên trong
                                    .collectList();
                        });
            }
            return Mono.just(Collections.<Room>emptyList());
        }).defaultIfEmpty(Collections.emptyList());

        // Bước 3: Kết hợp cả Offering, Address, Price Information, CourseOffering, ComponentOffering và Rooms đã xử lý
        return Mono.zip(offeringMono, ooapiAddressesMono, priceInformationMono, courseOfferingMono.defaultIfEmpty(new LiferayCourseOffering()), componentOfferingMono.defaultIfEmpty(new LiferayComponentOffering()), roomsMono)
                .map(tuple -> {
                    LiferayOffering lfOff = tuple.getT1();
                    List<OOAPIAddress> ooapiAddresses = tuple.getT2();
                    List<PriceInformation> priceInfo = tuple.getT3();
                    LiferayCourseOffering courseOffering = tuple.getT4();
                    LiferayComponentOffering componentOffering = tuple.getT5();
                    List<Room> rooms = tuple.getT6();

                    log.info("✅ Combining Offering '{}' with {} addresses and {} price items", lfOff.getName(), ooapiAddresses.size(), priceInfo.size());

                    // --- Bắt đầu quá trình ánh xạ ---

                    PrimaryCode primaryCode = PrimaryCode.builder()
                            .codeType("offeringCode")
                            .code(lfOff.getPrimaryCode() != null ? lfOff.getPrimaryCode() : lfOff.getOfferingID())
                            .build();

                    List<LocalizedString> names = wrapInLocalizedString(lfOff.getName());
                    List<LocalizedString> descriptions = wrapInLocalizedString(lfOff.getDescription());

                    // Xử lý mảng picklist (Liferay là 1 object, OOAPI là 1 list string)
                    String modeOfDeliveryKey = getPickListValue(lfOff.getModeOfDelivery(), "key", null);
                    List<String> modeOfDelivery = (modeOfDeliveryKey != null) ? 
                            Collections.singletonList(modeOfDeliveryKey) : Collections.emptyList();
                    
                    // Xử lý Liferay List<Map> sang OOAPI String
                    String resultValueType = (lfOff.getResultValueType() != null && !lfOff.getResultValueType().isEmpty()) ?
                            getPickListValue(lfOff.getResultValueType().get(0), "key", null) : null;

                    // Xử lý OtherCodes
                    List<Code> otherCodes = new java.util.ArrayList<>();
                    if (lfOff.getOtherCodes() != null && !lfOff.getOtherCodes().isEmpty()) {
                        otherCodes.add(Code.builder().codeType("offeringCode").code(lfOff.getOtherCodes()).build());
                    }
                    otherCodes.add(Code.builder().codeType("liferayId").code(String.valueOf(lfOff.getId())).build());

                    // Lấy offering type để xử lý logic
                    String offeringTypeValue = getPickListValue(lfOff.getOfferingType(), "key", "component");
                    
                    // Build offering với các trường phụ thuộc vào offering type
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
                            // Dates (định dạng lại nếu cần)
                            .startDate(formatDate(lfOff.getStartDate()))
                            .endDate(formatDate(lfOff.getEndDate()))
                            .enrollStartDate(formatDate(lfOff.getEnrollStartDate()))
                            .enrollEndDate(formatDate(lfOff.getEnrollEndDate()))
                            .flexibleEntryPeriodStart(formatDate(lfOff.getFlexibleEntryPeriodStart()))
                            .flexibleEntryPeriodEnd(formatDate(lfOff.getFlexibleEntryPeriodEnd()))
                            // Gắn danh sách address đã xử lý
                            .addresses(ooapiAddresses)
                            // Gắn price information
                            .priceInformation(priceInfo)
                            // Organization luôn có
                            .organization(lfOff.getOrganizationERC());
                    
                    // Xử lý các trường liên kết theo offering type
                    if ("program".equalsIgnoreCase(offeringTypeValue)) {
                        // offeringType = "program": có program, KHÔNG có component, course, programOffering
                        builder.program(lfOff.getProgramERC());
                        log.debug("Program offering - added program: {}", lfOff.getProgramERC());
                        
                    } else if ("course".equalsIgnoreCase(offeringTypeValue)) {
                        // offeringType = "course": có course, programOffering, KHÔNG có program, component
                        // Lấy course ERC và programOffering ERC từ CourseOffering object
                        String courseERC = null;
                        String programOfferingERC = null;
                        
                        if (courseOffering != null && courseOffering.getId() != null) {
                            // Ưu tiên lấy từ field r_courseOfferings_c_courseERC (Course ERC)
                            courseERC = courseOffering.getCourseERC();
                            // Nếu không có, fallback sang courseOfferingsERC
                            if (courseERC == null || courseERC.isEmpty()) {
                                courseERC = courseOffering.getCourseOfferingsERC();
                            }
                            
                            // Ưu tiên lấy từ field r_programOfferings_c_programOfferingERC (ProgramOffering ERC)
                            programOfferingERC = courseOffering.getProgramOfferingERC();
                            // Nếu không có, fallback sang programOfferingsERC
                            if (programOfferingERC == null || programOfferingERC.isEmpty()) {
                                programOfferingERC = courseOffering.getProgramOfferingsERC();
                            }
                        }
                        
                        // Fallback cuối cùng về Offering nếu CourseOffering không có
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
                        // offeringType = "component": có room, component, courseOffering (ERC), KHÔNG có program, programOffering, course
                        // Lấy component ERC và courseOffering ERC từ ComponentOffering object
                        String componentERC = null;
                        String courseOfferingERC = null;
                        
                        if (componentOffering != null && componentOffering.getId() != null) {
                            // Ưu tiên lấy từ field r_offerings_c_componentERC (Component ERC)
                            componentERC = componentOffering.getComponentERC();
                            // Nếu không có, fallback sang componentOfferingsERC
                            if (componentERC == null || componentERC.isEmpty()) {
                                componentERC = componentOffering.getComponentOfferingsERC();
                            }
                            
                            // Lấy r_componentOfferings_c_courseOfferingERC (CourseOffering ERC - parent)
                            courseOfferingERC = componentOffering.getCourseOfferingERC();
                        }
                        
                        // Fallback cuối cùng về Offering nếu ComponentOffering không có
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
     * Chuyển đổi một LiferayCost thành PriceInformation
     */
    private PriceInformation transformPriceInformation(LiferayCost lfCost) {
        log.debug("Transforming price information for cost ID: {}", lfCost.getId());
        
        String costTypeKey = getPickListValue(lfCost.getCostType(), "key", null);
        
        // Parse displayAmount thành list LocalizedString
        // Ví dụ: "6.000.000 VND, 5.100.999 VND" -> múltiples entries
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
     * Chuyển đổi một LiferayRoom thành Room (OOAPI)
     * Hàm này gọi API Geolocation
     */
    private Mono<Room> transformSingleRoom(LiferayRoom lfRoom) {
        log.debug("Transforming room for ID: {}", lfRoom.getId());

        // Bước 1: Gọi API lấy Geolocation nếu có geoLocationId
        Mono<LiferayGeolocation> geolocationMono = Mono.justOrEmpty(lfRoom.getGeoLocationId())
                .filter(id -> id > 0)
                .flatMap(liferayService::getGeolocationById)
                .defaultIfEmpty(new LiferayGeolocation());

        // Bước 2: Chờ lấy Geolocation xong, sau đó build Room
        return geolocationMono.map(lfGeo -> {
            
            GeoLocation ooapiGeo = null;
            if (lfGeo != null && lfGeo.getLatitude() != null && lfGeo.getLongtituede() != null) {
                ooapiGeo = GeoLocation.builder()
                        .latitude(lfGeo.getLatitude())
                        .longitude(lfGeo.getLongtituede())
                        .build();
            }

            // Lấy roomType từ Map (Liferay picklist)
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
     * Định dạng ngày "yyyy-MM-ddTHH:mm:ss.SSSZ" sang "yyyy-MM-dd"
     */
     private String formatDate(String dateTimeString) {
        if (dateTimeString == null || dateTimeString.length() < 10) {
            return null;
        }
        return dateTimeString.substring(0, 10); // Lấy 10 ký tự đầu tiên
     }
}