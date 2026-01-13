package vn.edu.ctu.courses_gateway.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.edu.ctu.courses_gateway.dto.liferay.*;
import vn.edu.ctu.courses_gateway.dto.ooapi.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OfferingTransformService {

    private final LiferayApiService liferayService;
    private static final String DEFAULT_LANGUAGE = "vi-VN";

    /**
     * Transform offerings response từ Liferay sang OOAPI format
     */
    public Mono<OOAPIOfferingResponse> transformOfferingsResponse(
            Mono<LiferayCourseOfferingResponse> courseOfferingsResponseMono,
            Integer pageNumber) {
        
        return courseOfferingsResponseMono
                .flatMap(courseOfferingsResp -> {
                    if (courseOfferingsResp.getItems() == null || courseOfferingsResp.getItems().isEmpty()) {
                        log.debug("No course offerings found");
                        return Mono.just(buildEmptyResponse(pageNumber));
                    }
                    
                    log.debug("Transforming {} course offerings", courseOfferingsResp.getItems().size());
                    
                    // Transform từng courseOffering
                    return Flux.fromIterable(courseOfferingsResp.getItems())
                            .flatMap(this::transformOffering)
                            .collectList()
                            .map(items -> buildResponse(courseOfferingsResp, items, pageNumber));
                });
    }
    
    /**
     * Transform offerings response với client-side filtering
     */
    public Mono<OOAPIOfferingResponse> transformOfferingsResponse(
            Mono<LiferayCourseOfferingResponse> courseOfferingsResponseMono,
            Integer pageNumber,
            String teachingLanguage,
            String modeOfDelivery,
            Boolean resultExpected,
            String since,
            String until) {
        
        return courseOfferingsResponseMono
                .flatMap(courseOfferingsResp -> {
                    if (courseOfferingsResp.getItems() == null || courseOfferingsResp.getItems().isEmpty()) {
                        log.debug("No course offerings found");
                        return Mono.just(buildEmptyResponse(pageNumber));
                    }
                    
                    log.debug("Processing {} course offerings before transformation and filtering", courseOfferingsResp.getItems().size());
                    
                    // Transform TẤT CẢ offerings trước (vì cần nested data)
                    return Flux.fromIterable(courseOfferingsResp.getItems())
                            .flatMap(this::transformOffering)
                            .collectList()
                            .map(allItems -> {
                                // Client-side filtering SAU KHI transform - Tối ưu: chain filters
                                List<OOAPIOffering> filteredItems = allItems.stream()
                                        .filter(offering -> {
                                            // 1. Filter by teachingLanguage
                                            if (teachingLanguage != null && !teachingLanguage.isEmpty()) {
                                                return offering.getTeachingLanguage() != null 
                                                        && offering.getTeachingLanguage().equals(teachingLanguage);
                                            }
                                            return true;
                                        })
                                        .filter(offering -> {
                                            // 2. Filter by modeOfDelivery
                                            if (modeOfDelivery != null && !modeOfDelivery.isEmpty()) {
                                                return offering.getModeOfDelivery() != null
                                                        && offering.getModeOfDelivery().stream()
                                                                .anyMatch(modeOfDelivery::equals);
                                            }
                                            return true;
                                        })
                                        .filter(offering -> {
                                            // 3. Filter by resultExpected
                                            if (resultExpected != null) {
                                                return offering.getResultExpected() != null 
                                                        && offering.getResultExpected().equals(resultExpected);
                                            }
                                            return true;
                                        })
                                        .filter(offering -> {
                                            // 4. Filter by since (startDate >= since)
                                            if (since != null && !since.isEmpty()) {
                                                if (offering.getStartDate() == null) return false;
                                                try {
                                                    LocalDate sinceDate = LocalDate.parse(since);
                                                    return !offering.getStartDate().isBefore(sinceDate);
                                                } catch (Exception e) {
                                                    log.warn("Failed to parse since date: {}", since);
                                                    return false;
                                                }
                                            }
                                            return true;
                                        })
                                        .filter(offering -> {
                                            // 5. Filter by until (endDate <= until)
                                            if (until != null && !until.isEmpty()) {
                                                if (offering.getEndDate() == null) return false;
                                                try {
                                                    LocalDate untilDate = LocalDate.parse(until);
                                                    return !offering.getEndDate().isAfter(untilDate);
                                                } catch (Exception e) {
                                                    log.warn("Failed to parse until date: {}", until);
                                                    return false;
                                                }
                                            }
                                            return true;
                                        })
                                        .collect(Collectors.toList());
                                
                                log.info("Filtered {} offerings from {} total (teachingLanguage={}, modeOfDelivery={}, resultExpected={}, since={}, until={})",
                                        filteredItems.size(), allItems.size(), 
                                        teachingLanguage, modeOfDelivery, resultExpected, since, until);
                                
                                return buildResponse(courseOfferingsResp, filteredItems, pageNumber);
                            });
                });
    }

    /**
     * Transform một courseOffering sang OOAPIOffering
     * Lấy offering details và price information
     */
    private Mono<OOAPIOffering> transformOffering(LiferayCourseOffering courseOffering) {
        log.debug("Transforming courseOffering: {}", courseOffering.getId());
        
        // Lấy offering details từ courseOffering
        Mono<LiferayOfferingResponse> offeringMono = liferayService
                .getOfferingsByCourseOfferingId(courseOffering.getId());
        
        return offeringMono.flatMap(offeringResp -> {
            if (offeringResp.getItems() == null || offeringResp.getItems().isEmpty()) {
                log.warn("No offering found for courseOffering {}", courseOffering.getId());
                return Mono.empty();
            }
            
            LiferayOffering offering = offeringResp.getItems().get(0);
            log.info("Found offering: {} for courseOffering {}", offering.getId(), courseOffering.getId());
            log.info("Offering organizationId: {}, organizationERC: {}", 
                    offering.getOrganizationId(), offering.getOrganizationERC());
            
            // Lấy price information
            Mono<LiferayPriceInformationResponse> priceMono = offering.getId() != null
                    ? liferayService.getPriceInformation(offering.getId())
                    : Mono.just(new LiferayPriceInformationResponse());
            
            // Lấy addresses từ organization
            Mono<LiferayAddressResponse> addressesMono = offering.getOrganizationId() != null
                    ? liferayService.getOrganizationAddresses(offering.getOrganizationId())
                            .doOnSuccess(resp -> log.info("Fetched {} addresses for organization {}", 
                                    resp.getItems() != null ? resp.getItems().size() : 0, 
                                    offering.getOrganizationId()))
                    : Mono.just(new LiferayAddressResponse());
            
            // Combine tất cả data
            return Mono.zip(priceMono, addressesMono)
                    .flatMap(tuple -> {
                        List<LiferayPriceInformation> prices = tuple.getT1().getItems() != null 
                                ? tuple.getT1().getItems() : Collections.emptyList();
                        List<LiferayAddress> addresses = tuple.getT2().getItems() != null 
                                ? tuple.getT2().getItems() : Collections.emptyList();
                        
                        // Transform addresses với geolocation
                        return transformAddressesWithGeoLocation(addresses)
                                .map(transformedAddresses -> buildOOAPIOffering(
                                        courseOffering, 
                                        offering, 
                                        prices, 
                                        transformedAddresses));
                    });
        });
    }

    /**
     * Transform addresses và lấy geolocation cho mỗi address
     */
    private Mono<List<OOAPIAddress>> transformAddressesWithGeoLocation(List<LiferayAddress> addresses) {
        if (addresses == null || addresses.isEmpty()) {
            return Mono.just(Collections.emptyList());
        }

        return Flux.fromIterable(addresses)
                .flatMap(address -> {
                    Mono<LiferayGeoLocationResponse> geoMono = address.getId() != null
                            ? liferayService.getGeoLocationByAddressId(address.getId())
                            : Mono.just(new LiferayGeoLocationResponse());

                    return geoMono.map(geoResp -> {
                        LiferayGeoLocation geo = null;
                        if (geoResp.getItems() != null && !geoResp.getItems().isEmpty()) {
                            geo = geoResp.getItems().get(0);
                        }
                        return mapAddress(address, geo);
                    });
                })
                .collectList();
    }

    /**
     * Build OOAPIOffering từ Liferay data
     */
    private OOAPIOffering buildOOAPIOffering(
            LiferayCourseOffering courseOffering,
            LiferayOffering offering,
            List<LiferayPriceInformation> prices,
            List<OOAPIAddress> addresses) {
        
        return OOAPIOffering.builder()
                .offeringId(offering.getExternalReferenceCode())
                .primaryCode(mapPrimaryCode(offering))
                .offeringType(mapOfferingType(offering.getOfferingType()))
                .academicSession(offering.getAcademicSessionERC())
                .name(mapLocalizedString(offering.getName()))
                .abbreviation(offering.getAbbreviation())
                .description(mapLocalizedString(offering.getDescription()))
                .teachingLanguage(offering.getTeachingLanguage())
                .modeOfDelivery(mapModeOfDelivery(offering.getModeOfDelivery()))
                .maxNumberStudents(offering.getMaxNumberStudents())
                .minNumberStudents(offering.getMinNumberStudents())
                .enrolledNumberStudents(offering.getEnrolledNumberStudents())
                .pendingNumberStudents(offering.getPendingNumberStudents())
                .resultExpected(offering.getResultExpected())
                .resultValueType(mapResultValueType(offering.getResultValueType()))
                .link(offering.getLink())
                .otherCodes(mapOtherCodes(offering))
                .consumers(mapConsumers(offering.getConsumers()))
                .startDate(parseDate(offering.getStartDate()))
                .endDate(parseDate(offering.getEndDate()))
                .enrollStartDate(parseDate(offering.getEnrollStartDate()))
                .enrollEndDate(parseDate(offering.getEnrollEndDate()))
                .flexibleEntryPeriodStart(parseDate(offering.getFlexibleEntryPeriodStart()))
                .flexibleEntryPeriodEnd(parseDate(offering.getFlexibleEntryPeriodEnd()))
                .addresses(addresses.isEmpty() ? null : addresses)
                .priceInformation(mapPriceInformation(prices))
                .course(courseOffering.getCourseERC())
                .programOffering(courseOffering.getProgramOfferingERC())
                .organization(offering.getOrganizationERC())
                .ext(new HashMap<>())
                .build();
    }

    // ==================== Mapping Methods ====================

    private PrimaryCode mapPrimaryCode(LiferayOffering offering) {
        if (offering.getOfferingID() == null) return null;
        return PrimaryCode.builder()
                .codeType("identifier")
                .code(offering.getOfferingID())
                .build();
    }

    private String mapOfferingType(Map<String, String> typeMap) {
        if (typeMap == null || typeMap.isEmpty()) return null;
        return typeMap.get("key");
    }

    private List<String> mapModeOfDelivery(Map<String, String> modeMap) {
        if (modeMap == null || modeMap.isEmpty()) return null;
        String key = modeMap.get("key");
        return key != null ? Collections.singletonList(key) : null;
    }

    private String mapResultValueType(List<Map<String, String>> resultTypes) {
        if (resultTypes == null || resultTypes.isEmpty()) return null;
        // Ghép các key lại thành string, ví dụ: "Dso, Letter"
        return resultTypes.stream()
                .map(map -> map.get("key"))
                .filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
    }

    private List<Code> mapOtherCodes(LiferayOffering offering) {
        List<Code> codes = new ArrayList<>();
        if (offering.getId() != null) {
            codes.add(Code.builder()
                    .codeType("liferayId")
                    .code(String.valueOf(offering.getId()))
                    .build());
        }
        return codes.isEmpty() ? null : codes;
    }

    private List<Consumer> mapConsumers(String consumers) {
        // Liferay trả về consumers dạng string, cần parse nếu cần
        // Hiện tại return null vì chưa có format cụ thể
        return null;
    }

    private List<OOAPIOffering.PriceInformation> mapPriceInformation(List<LiferayPriceInformation> prices) {
        if (prices == null || prices.isEmpty()) return null;
        
        return prices.stream()
                .map(price -> OOAPIOffering.PriceInformation.builder()
                        .costType(mapCostType(price.getCostType()))
                        .amount(price.getAmounts())
                        .vatAmount(price.getVatAmount())
                        .amountWithoutVat(price.getAmountWithoutVat())
                        .currency(price.getCurrency())
                        .displayAmount(parseDisplayAmount(price.getDisplayAmount()))
                        .ext(new HashMap<>())
                        .build())
                .collect(Collectors.toList());
    }

    private String mapCostType(Map<String, String> costTypeMap) {
        if (costTypeMap == null || costTypeMap.isEmpty()) return null;
        return costTypeMap.get("key");
    }

    private List<LocalizedString> parseDisplayAmount(String displayAmount) {
        if (displayAmount == null || displayAmount.trim().isEmpty()) return null;
        
        // displayAmount có format: "6.000.000 VND, 5.100.999 VND"
        // Chuyển thành LocalizedString array
        return Collections.singletonList(
                LocalizedString.builder()
                        .language(DEFAULT_LANGUAGE)
                        .value(displayAmount)
                        .build()
        );
    }

    private List<LocalizedString> mapLocalizedString(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        return Collections.singletonList(
                LocalizedString.builder()
                        .language(DEFAULT_LANGUAGE)
                        .value(value)
                        .build()
        );
    }

    private OOAPIAddress mapAddress(LiferayAddress address, LiferayGeoLocation geoLocation) {
        return OOAPIAddress.builder()
                .addressType(mapAddressType(address.getType()))
                .street(address.getStreet())
                .streetNumber(address.getStreetNumber() != null ? 
                        address.getStreetNumber().toString() : null)
                .additional(mapLocalizedString(address.getAdditional()))
                .postalCode(address.getPostalCode())
                .city(address.getCity())
                .countryCode(address.getCountryCode())
                .geolocation(mapGeoLocation(geoLocation))
                .ext(new HashMap<>())
                .build();
    }

    private String mapAddressType(Map<String, String> typeMap) {
        if (typeMap == null || typeMap.isEmpty()) return null;
        return typeMap.get("key");
    }

    private OOAPIGeoLocation mapGeoLocation(LiferayGeoLocation geoLocation) {
        if (geoLocation == null) return null;
        return OOAPIGeoLocation.builder()
                .latitude(geoLocation.getLatitude())
                .longitude(geoLocation.getLongitude())
                .build();
    }

    private LocalDate parseDate(String dateString) {
        if (dateString == null || dateString.trim().isEmpty()) return null;
        try {
            if (dateString.contains("T")) {
                return OffsetDateTime.parse(dateString).toLocalDate();
            }
            return LocalDate.parse(dateString);
        } catch (Exception e) {
            log.warn("Failed to parse date: {}", dateString);
            return null;
        }
    }

    private OOAPIOfferingResponse buildResponse(
            LiferayCourseOfferingResponse liferayResp,
            List<OOAPIOffering> items,
            Integer pageNumber) {
        
        int totalCount = liferayResp.getTotalCount() != null ? liferayResp.getTotalCount() : 0;
        int pageSize = liferayResp.getPageSize() != null ? liferayResp.getPageSize() : 10;
        int totalPages = (int) Math.ceil((double) totalCount / pageSize);

        return OOAPIOfferingResponse.builder()
                .pageSize(pageSize)
                .pageNumber(pageNumber)
                .totalPages(totalPages)
                .hasNextPage(pageNumber < totalPages)
                .hasPreviousPage(pageNumber > 1)
                .items(items)
                .ext(new HashMap<>())
                .build();
    }

    private OOAPIOfferingResponse buildEmptyResponse(Integer pageNumber) {
        return OOAPIOfferingResponse.builder()
                .pageSize(10)
                .pageNumber(pageNumber)
                .totalPages(0)
                .hasNextPage(false)
                .hasPreviousPage(false)
                .items(Collections.emptyList())
                .ext(new HashMap<>())
                .build();
    }
}
