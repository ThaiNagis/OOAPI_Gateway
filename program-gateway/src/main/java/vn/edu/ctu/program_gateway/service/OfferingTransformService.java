package vn.edu.ctu.program_gateway.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.edu.ctu.program_gateway.dto.liferay.*;
import vn.edu.ctu.program_gateway.dto.ooapi.*;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OfferingTransformService {

    private final LiferayService liferayService;

    /**
     * Lấy danh sách offerings cho một program và transform sang OOAPI format
     * 
     * @param programId ID của program (externalReferenceCode)
     * @param pageNumber Số trang (bắt đầu từ 1)
     * @param pageSize Kích thước trang
     */
    public Mono<OOAPIOfferingResponse> getOfferingsForProgram(String programId, int pageNumber, int pageSize) {
        log.info("🔍 Fetching offerings for program ID: {} (page={}, size={})", programId, pageNumber, pageSize);
        
        // Bước 1: Lấy program để có được numeric ID
        return liferayService.getPrograms()
                .flatMap(liferayResp -> {
                    if (liferayResp == null || liferayResp.getItems() == null || liferayResp.getItems().isEmpty()) {
                        log.warn("⚠️ No programs found in Liferay");
                        return Mono.just(buildEmptyResponse(pageNumber, pageSize));
                    }
                    
                    log.info("📋 Total programs from Liferay: {}", liferayResp.getItems().size());
                    
                    // Tìm program với programId tương ứng
                    return Flux.fromIterable(liferayResp.getItems())
                            .doOnNext(lfProg -> log.debug("Checking program: ERC={}, ID={}", 
                                    lfProg.getExternalReferenceCode(), lfProg.getId()))
                            .filter(lfProg -> programId.equals(lfProg.getExternalReferenceCode()))
                            .next()
                            .switchIfEmpty(Mono.error(new RuntimeException("Program not found with ID: " + programId)))
                            .flatMap(lfProg -> {
                                log.info("✅ Found program: ERC={}, numeric ID={}, name={}", 
                                        lfProg.getExternalReferenceCode(), lfProg.getId(), lfProg.getName());
                                
                                // Bước 2: Lấy program offerings cho program này
                                return liferayService.getProgramOfferingsForProgram(lfProg.getId())
                                        .flatMap(programOfferingResp -> {
                                            log.info("📥 ProgramOffering response received: totalCount={}, items={}", 
                                                    programOfferingResp.getTotalCount(),
                                                    programOfferingResp.getItems() != null ? programOfferingResp.getItems().size() : "null");
                                            
                                            if (programOfferingResp.getItems() == null || programOfferingResp.getItems().isEmpty()) {
                                                log.info("ℹ️ No program offerings found for program: {}", programId);
                                                return Mono.just(buildEmptyResponse(pageNumber, pageSize));
                                            }
                                            
                                            // Bước 3: Với mỗi program offering, lấy các offerings
                                            return Flux.fromIterable(programOfferingResp.getItems())
                                                    .flatMap(programOffering -> 
                                                        liferayService.getOfferingsForProgramOffering(programOffering.getId())
                                                                .flatMapMany(offeringResp -> {
                                                                    if (offeringResp.getItems() == null || offeringResp.getItems().isEmpty()) {
                                                                        log.debug("No offerings found for program offering ID: {}", programOffering.getId());
                                                                        return Flux.empty();
                                                                    }
                                                                    return Flux.fromIterable(offeringResp.getItems());
                                                                })
                                                    )
                                                    .flatMap(offering -> transformSingleOffering(offering, programId))
                                                    .collectList()
                                                    .map(ooapiOfferings -> {
                                                        log.info("✅ Successfully transformed {} offering items.", ooapiOfferings.size());
                                                        
                                                        // Apply pagination
                                                        int totalItems = ooapiOfferings.size();
                                                        int totalPages = (int) Math.ceil((double) totalItems / pageSize);
                                                        int fromIndex = (pageNumber - 1) * pageSize;
                                                        int toIndex = Math.min(fromIndex + pageSize, totalItems);
                                                        
                                                        List<OOAPIOffering> paginatedItems = fromIndex < totalItems 
                                                            ? ooapiOfferings.subList(fromIndex, toIndex) 
                                                            : Collections.emptyList();
                                                        
                                                        return buildResponse(pageNumber, pageSize, totalPages, paginatedItems);
                                                    });
                                        });
                            });
                });
    }

    /**
     * Transform một LiferayOffering thành OOAPIOffering
     */
    private Mono<OOAPIOffering> transformSingleOffering(LiferayOffering lfOffering, String programId) {
        log.debug("Transforming offering: '{}' (ID: {})", lfOffering.getName(), lfOffering.getId());

        // Bước 1: Lấy addresses cho organization
        Mono<List<OOAPIAddress>> ooapiAddressesMono = liferayService.getAddressesForOrganization(lfOffering.getROfferingsCOrganizationId())
                .flatMap(addressResponse -> {
                    if (addressResponse.getItems() == null || addressResponse.getItems().isEmpty()) {
                        log.debug("No addresses found for org ID {}", lfOffering.getROfferingsCOrganizationId());
                        return Mono.just(Collections.<OOAPIAddress>emptyList());
                    }
                    return Flux.fromIterable(addressResponse.getItems())
                            .flatMap(this::transformSingleAddress)
                            .collectList();
                });

        // Bước 2: Lấy price information
        Mono<List<OOAPIPriceInformation>> priceInfoMono = liferayService.getCostsForOffering(lfOffering.getId())
                .flatMap(costResponse -> {
                    if (costResponse.getItems() == null || costResponse.getItems().isEmpty()) {
                        log.debug("No price information found for offering ID {}", lfOffering.getId());
                        return Mono.just(Collections.<OOAPIPriceInformation>emptyList());
                    }
                    return Mono.just(
                        costResponse.getItems().stream()
                                .map(this::transformCostToPriceInfo)
                                .collect(Collectors.toList())
                    );
                });

        // Bước 3: Kết hợp tất cả và build OOAPIOffering
        return Mono.zip(ooapiAddressesMono, priceInfoMono)
                .map(tuple -> {
                    List<OOAPIAddress> addresses = tuple.getT1();
                    List<OOAPIPriceInformation> priceInfo = tuple.getT2();
                    
                    // Build primary code
                    PrimaryCode primaryCode = PrimaryCode.builder()
                            .codeType("identifier")
                            .code(lfOffering.getPrimaryCode() != null && !lfOffering.getPrimaryCode().isEmpty() 
                                    ? lfOffering.getPrimaryCode() 
                                    : lfOffering.getOfferingID())
                            .build();

                    // Build name
                    List<LocalizedString> names = Collections.singletonList(
                            LocalizedString.builder().language("vi-VN").value(lfOffering.getName()).build()
                    );

                    // Build description
                    List<LocalizedString> descriptions = Collections.singletonList(
                            LocalizedString.builder().language("vi-VN").value(lfOffering.getDescription()).build()
                    );

                    // Xử lý modeOfDelivery
                    List<String> modeOfDelivery = new ArrayList<>();
                    if (lfOffering.getModeOfDelivery() != null) {
                        String mode = getPickListValue(lfOffering.getModeOfDelivery(), "key", "situated");
                        modeOfDelivery.add(mode);
                    }

                    // Xử lý resultValueType
                    String resultValueType = null;
                    if (lfOffering.getResultValueType() != null && !lfOffering.getResultValueType().isEmpty()) {
                        resultValueType = lfOffering.getResultValueType().stream()
                                .map(item -> getPickListValue(item, "key", null))
                                .filter(Objects::nonNull)
                                .collect(Collectors.joining(", "));
                    }

                    // Xử lý otherCodes
                    List<Code> otherCodes = new ArrayList<>();
                    if (lfOffering.getOtherCodes() != null && !lfOffering.getOtherCodes().isEmpty()) {
                        otherCodes.add(Code.builder().codeType("legacyCode").code(lfOffering.getOtherCodes()).build());
                    }
                    otherCodes.add(Code.builder().codeType("liferayId").code(String.valueOf(lfOffering.getId())).build());

                    // Build offering
                    return OOAPIOffering.builder()
                            .offeringId(lfOffering.getExternalReferenceCode())
                            .primaryCode(primaryCode)
                            .offeringType(getPickListValue(lfOffering.getOfferingType(), "key", "component"))
                            .academicSession(lfOffering.getRAcademicSessionOfferingCAcademicSessionERC())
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
                            .startDate(lfOffering.getStartDate())
                            .endDate(lfOffering.getEndDate())
                            .enrollStartDate(lfOffering.getEnrollStartDate())
                            .enrollEndDate(lfOffering.getEnrollEndDate())
                            .flexibleEntryPeriodStart(lfOffering.getFlexibleEntryPeriodStart())
                            .flexibleEntryPeriodEnd(lfOffering.getFlexibleEntryPeriodEnd())
                            .addresses(addresses)
                            .priceInformation(priceInfo)
                            .program(programId)
                            .organization(lfOffering.getROfferingsCOrganizationERC())
                            .build();
                });
    }

    /**
     * Transform LiferayCost thành OOAPIPriceInformation
     */
    private OOAPIPriceInformation transformCostToPriceInfo(LiferayCost cost) {
        // Parse displayAmount thành List<LocalizedString>
        List<LocalizedString> displayAmounts = new ArrayList<>();
        if (cost.getDisplayAmount() != null && !cost.getDisplayAmount().isEmpty()) {
            // Giả sử displayAmount là string phân cách bởi dấu phẩy
            // Ví dụ: "6.000.000 VND, 5.100.999 VND"
            String[] amounts = cost.getDisplayAmount().split(",");
            for (String amount : amounts) {
                displayAmounts.add(LocalizedString.builder()
                        .language("vi-VN")
                        .value(amount.trim())
                        .build());
            }
        }

        return OOAPIPriceInformation.builder()
                .costType(getPickListValue(cost.getCostType(), "key", "total costs"))
                .amount(cost.getAmounts())
                .vatAmount(cost.getVatAmount())
                .amountWithoutVat(cost.getAmountWithoutVat())
                .currency(cost.getCurrency())
                .displayAmount(displayAmounts)
                .ext(new HashMap<>())
                .build();
    }

    /**
     * Transform LiferayAddress thành OOAPIAddress (tái sử dụng từ CourseTransformService)
     */
    private Mono<OOAPIAddress> transformSingleAddress(LiferayAddress lfAddr) {
        log.debug("Transforming address for ID: {}", lfAddr.getId());

        Mono<LiferayGeolocation> geolocationMono = liferayService.getGeolocationsForAddress(lfAddr.getId())
                .map(geoResponse -> {
                    if (geoResponse.getItems() != null && !geoResponse.getItems().isEmpty()) {
                        return geoResponse.getItems().get(0);
                    }
                    return null;
                });

        return geolocationMono.map(lfGeo -> {
            
            GeoLocation ooapiGeo = null;
            if (lfGeo != null && lfGeo.getLatitude() != null && lfGeo.getLongtituede() != null) {
                ooapiGeo = GeoLocation.builder()
                        .latitude(lfGeo.getLatitude())
                        .longitude(lfGeo.getLongtituede())
                        .build();
            }

            String addrType = getPickListValue(lfAddr.getType(), "key", "postal");
            
            List<LocalizedString> additionalStrings = new ArrayList<>();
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
                    .geolocation(ooapiGeo)
                    .ext(new HashMap<>())
                    .build();
        });
    }

    /**
     * Xây dựng response OOAPI hoàn chỉnh với phân trang
     */
    private OOAPIOfferingResponse buildResponse(int pageNumber, int pageSize, int totalPages, 
                                                 List<OOAPIOffering> items) {
        return OOAPIOfferingResponse.builder()
                .pageSize(pageSize)
                .pageNumber(pageNumber)
                .hasNextPage(pageNumber < totalPages)
                .hasPreviousPage(pageNumber > 1)
                .totalPages(totalPages)
                .items(items)
                .ext(new HashMap<>())
                .build();
    }

    /**
     * Xây dựng response OOAPI rỗng
     */
    private OOAPIOfferingResponse buildEmptyResponse(int pageNumber, int pageSize) {
        return OOAPIOfferingResponse.builder()
                .pageSize(pageSize)
                .pageNumber(pageNumber)
                .totalPages(0)
                .hasNextPage(false)
                .hasPreviousPage(false)
                .items(Collections.emptyList())
                .ext(new HashMap<>())
                .build();
    }

    /**
     * Lấy giá trị từ Picklist (Map)
     */
    private String getPickListValue(Map<String, String> picklist, String preferredKey, String defaultValue) {
        if (picklist == null) return defaultValue;
        String value = picklist.get(preferredKey);
        return (value != null && !value.isEmpty()) ? value : defaultValue;
    }
}
