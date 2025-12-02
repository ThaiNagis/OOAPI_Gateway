package vn.edu.ctu.unified_ooapi_gateway.service.group;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.group.liferay.*;
import vn.edu.ctu.unified_ooapi_gateway.dto.group.ooapi.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service("groupPersonTransformService")
@RequiredArgsConstructor
public class PersonTransformService {

    private final LiferayService liferayService;

    /**
     * Transform danh sÃƒÆ’Ã‚Â¡ch Persons tÃƒÂ¡Ã‚Â»Ã‚Â« Liferay sang OOAPI vÃƒÂ¡Ã‚Â»Ã¢â‚¬Âºi query parameters
     */
    public Mono<OOAPIPersonResponse> getPersonsByGroupId(String groupId, vn.edu.ctu.unified_ooapi_gateway.dto.group.GroupQueryParams params) {
        Integer pageSize = params.getPageSize() != null ? params.getPageSize() : 20;
        Integer pageNumber = params.getPageNumber() != null ? params.getPageNumber() : 1;
        
        log.info("ÃƒÂ°Ã…Â¸Ã¢â‚¬ÂÃ¢â‚¬Å¾ Transforming persons for group {} (pageSize={}, pageNumber={}, q={}, affiliations={}, consumer={}, sort={})", 
                groupId, pageSize, pageNumber, params.getQ(), params.getAffiliations(), params.getConsumer(), params.getSort());
        
        return liferayService.getPersonsByGroupId(groupId, pageSize, pageNumber)
                .flatMap(liferayResponse -> {
                    if (liferayResponse.getItems() == null || liferayResponse.getItems().isEmpty()) {
                        log.warn("ÃƒÂ¢Ã…Â¡Ã‚Â ÃƒÂ¯Ã‚Â¸Ã‚Â No persons found for group {}", groupId);
                        return Mono.just(buildEmptyResponse(pageSize, pageNumber));
                    }
                    
                    log.info("ÃƒÂ°Ã…Â¸Ã¢â‚¬Å“Ã‚Â¦ Processing {} persons from Liferay", liferayResponse.getItems().size());
                    
                    // Transform tÃƒÂ¡Ã‚Â»Ã‚Â«ng person vÃƒÂ¡Ã‚Â»Ã¢â‚¬Âºi nested calls cho address
                    Flux<OOAPIPerson> personFlux = Flux.fromIterable(liferayResponse.getItems())
                            .flatMap(this::transformSinglePerson);
                    
                    // Apply filters vÃƒÆ’Ã‚Â  sorting
                    return personFlux.collectList()
                            .map(persons -> {
                                List<OOAPIPerson> filteredPersons = applyFiltersAndSort(persons, params);
                                return buildResponse(filteredPersons, liferayResponse, pageSize, pageNumber);
                            });
                })
                .doOnSuccess(resp -> log.info("ÃƒÂ¢Ã…â€œÃ¢â‚¬Â¦ Transformed {} persons for group {}", 
                        resp.getItems().size(), groupId))
                .doOnError(e -> log.error("ÃƒÂ¢Ã‚ÂÃ…â€™ Error transforming persons for group {}", groupId, e));
    }

    /**
     * Transform mÃƒÂ¡Ã‚Â»Ã¢â€žÂ¢t Person tÃƒÂ¡Ã‚Â»Ã‚Â« Liferay sang OOAPI, bao gÃƒÂ¡Ã‚Â»Ã¢â‚¬Å“m address vÃƒÆ’Ã‚Â  geolocation
     */
    private Mono<OOAPIPerson> transformSinglePerson(LiferayPerson lp) {
        String personIdStr = String.valueOf(lp.getId());
        
        return liferayService.getAddressesByPersonId(personIdStr)
                .flatMap(addressResponse -> {
                    if (addressResponse.getItems() != null && !addressResponse.getItems().isEmpty()) {
                        LiferayAddress firstAddress = addressResponse.getItems().get(0);
                        return transformAddress(firstAddress);
                    }
                    return Mono.just((Address) null);
                })
                .map(address -> buildOOAPIPerson(lp, address))
                .onErrorResume(e -> {
                    log.warn("ÃƒÂ¢Ã…Â¡Ã‚Â ÃƒÂ¯Ã‚Â¸Ã‚Â Error fetching address for person {}, continuing without address", 
                            lp.getPersonId(), e);
                    return Mono.just(buildOOAPIPerson(lp, null));
                });
    }

    /**
     * Transform Address tÃƒÂ¡Ã‚Â»Ã‚Â« Liferay sang OOAPI, bao gÃƒÂ¡Ã‚Â»Ã¢â‚¬Å“m geolocation
     */
    private Mono<Address> transformAddress(LiferayAddress la) {
        String addressIdStr = String.valueOf(la.getId());
        log.info("ÃƒÂ°Ã…Â¸Ã¢â‚¬ÂÃ¢â‚¬Å¾ Transforming address {}: {}, {}", addressIdStr, la.getStreet(), la.getCity());
        
        return liferayService.getGeolocationsByAddressId(addressIdStr)
                .map(geoResponse -> {
                    GeoLocation geoLocation = null;
                    if (geoResponse.getItems() != null && !geoResponse.getItems().isEmpty()) {
                        LiferayGeolocation lg = geoResponse.getItems().get(0);
                        log.info("ÃƒÂ¢Ã…â€œÃ¢â‚¬Â¦ Found geolocation for address {}: lat={}, long={}", 
                                addressIdStr, lg.getLatitude(), lg.getLongtituede());
                        geoLocation = GeoLocation.builder()
                                .latitude(lg.getLatitude())
                                .longitude(lg.getLongtituede())
                                .build();
                    } else {
                        log.warn("ÃƒÂ¢Ã…Â¡Ã‚Â ÃƒÂ¯Ã‚Â¸Ã‚Â No geolocation items found for address {}", addressIdStr);
                    }
                    
                    return Address.builder()
                            .addressType(mapAddressType(la.getType()))
                            .street(la.getStreet())
                            .streetNumber(la.getStreetNumber() != null ? String.valueOf(la.getStreetNumber()) : null)
                            .additional(buildAdditional(la.getAdditional()))
                            .postalCode(la.getPostalCode())
                            .city(la.getCity())
                            .countryCode(la.getCountryCode())
                            .geolocation(geoLocation)
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("ÃƒÂ¢Ã‚ÂÃ…â€™ Error fetching geolocation for address {}, continuing without geolocation", 
                            addressIdStr, e);
                    return Mono.just(Address.builder()
                            .addressType(mapAddressType(la.getType()))
                            .street(la.getStreet())
                            .streetNumber(la.getStreetNumber() != null ? String.valueOf(la.getStreetNumber()) : null)
                            .additional(buildAdditional(la.getAdditional()))
                            .postalCode(la.getPostalCode())
                            .city(la.getCity())
                            .countryCode(la.getCountryCode())
                            .build());
                });
    }

    /**
     * Build OOAPIPerson tÃƒÂ¡Ã‚Â»Ã‚Â« LiferayPerson vÃƒÆ’Ã‚Â  Address
     */
    private OOAPIPerson buildOOAPIPerson(LiferayPerson lp, Address address) {
        return OOAPIPerson.builder()
                .personId(lp.getExternalReferenceCode())
                .primaryCode(buildPrimaryCode(lp.getPrimaryCode()))
                .givenName(lp.getGivenName())
                .surnamePrefix(lp.getSurnamePrefix())
                .surname(lp.getSurname())
                .displayName(lp.getDisplayName())
                .initials(lp.getInitials())
                .activeEnrollment(lp.getActiveEnrollment())
                .dateOfBirth(formatDate(lp.getDateOfBirth()))
                .cityOfBirth(lp.getCityOfBirth())
                .countryOfBirth(lp.getCountryOfBirth())
                .nationality(lp.getNationality())
                .dateOfNationality(formatDate(lp.getDateOfNationality()))
                .affiliations(buildAffiliations(lp.getAffiliations()))
                .mail(lp.getMail())
                .secondaryMail(lp.getSecondaryMail())
                .telephoneNumber(lp.getTelephoneNumber())
                .mobileNumber(lp.getMobileNumber())
                .gender(mapGender(lp.getGender()))
                .titlePrefix(lp.getTitlePrefix())
                .titleSuffix(lp.getTitleSuffix())
                .office(lp.getOffice())
                .address(address)
                .iCEName(lp.getIceName())
                .iCEPhoneNumber(lp.getIcePhoneNumber())
                .iCERelation(lp.getIceRelation())
                .languageOfChoice(buildLanguageList(lp.getLanguageOfChoice()))
                .otherCodes(buildOtherCodes(lp.getOtherCodes()))
                .build();
    }

    // Helper methods
    private PrimaryCode buildPrimaryCode(String code) {
        if (code == null || code.isEmpty()) return null;
        return PrimaryCode.builder().codeType("identifier").code(code).build();
    }

    private String mapGender(LiferayPerson.PicklistValue gender) {
        return gender != null ? gender.getKey() : null;
    }

    private List<String> buildAffiliations(LiferayPerson.PicklistValue affiliations) {
        if (affiliations == null || affiliations.getKey() == null) return Collections.emptyList();
        return Collections.singletonList(affiliations.getKey());
    }

    private List<String> buildLanguageList(String language) {
        if (language == null || language.isEmpty()) return Collections.emptyList();
        String locale = "VN".equals(language) ? "vi-VN" : language;
        return Collections.singletonList(locale);
    }

    private List<Code> buildOtherCodes(String otherCodes) {
        if (otherCodes == null || otherCodes.isEmpty()) return Collections.emptyList();
        return Collections.singletonList(Code.builder().codeType("other").code(otherCodes).build());
    }

    private String mapAddressType(LiferayAddress.PicklistValue type) {
        if (type == null || type.getKey() == null) return "postal";
        return "postal"; // Map all types to "postal" for simplicity
    }

    private List<LocalizedString> buildAdditional(String additional) {
        if (additional == null || additional.isEmpty()) return null;
        return Collections.singletonList(LocalizedString.builder()
                .language("vi-VN")
                .value(additional)
                .build());
    }

    private String formatDate(String isoDate) {
        if (isoDate == null || isoDate.isEmpty()) return null;
        try {
            LocalDate date = LocalDate.parse(isoDate.substring(0, 10));
            return date.format(DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (Exception e) {
            log.warn("ÃƒÂ¢Ã…Â¡Ã‚Â ÃƒÂ¯Ã‚Â¸Ã‚Â Failed to parse date: {}", isoDate, e);
            return isoDate;
        }
    }

    private OOAPIPersonResponse buildResponse(List<OOAPIPerson> persons, 
                                              LiferayPersonResponse liferayResponse,
                                              Integer pageSize, Integer pageNumber) {
        int currentPage = pageNumber != null ? pageNumber : 1;
        int size = pageSize != null ? pageSize : 20;
        int totalCount = liferayResponse.getTotalCount() != null ? liferayResponse.getTotalCount() : 0;
        int totalPages = (int) Math.ceil((double) totalCount / size);
        
        return OOAPIPersonResponse.builder()
                .pageSize(size)
                .pageNumber(currentPage)
                .hasPreviousPage(currentPage > 1)
                .hasNextPage(currentPage < totalPages)
                .totalPages(totalPages)
                .items(persons)
                .build();
    }

    private OOAPIPersonResponse buildEmptyResponse(Integer pageSize, Integer pageNumber) {
        int size = pageSize != null ? pageSize : 20;
        int page = pageNumber != null ? pageNumber : 1;
        
        return OOAPIPersonResponse.builder()
                .pageSize(size)
                .pageNumber(page)
                .hasPreviousPage(false)
                .hasNextPage(false)
                .totalPages(0)
                .items(new ArrayList<>())
                .build();
    }

    /**
     * Apply filters vÃƒÆ’Ã‚Â  sorting cho danh sÃƒÆ’Ã‚Â¡ch persons
     */
    private List<OOAPIPerson> applyFiltersAndSort(List<OOAPIPerson> persons, vn.edu.ctu.unified_ooapi_gateway.dto.group.GroupQueryParams params) {
        List<OOAPIPerson> result = new ArrayList<>(persons);
        
        // Filter by search query (q)
        if (params.getQ() != null && !params.getQ().isEmpty()) {
            String query = params.getQ().toLowerCase();
            result = result.stream()
                    .filter(p -> matchesQuery(p, query))
                    .collect(java.util.stream.Collectors.toList());
        }
        
        // Filter by affiliations
        if (params.getAffiliations() != null && !params.getAffiliations().isEmpty()) {
            result = result.stream()
                    .filter(p -> hasAnyAffiliation(p, params.getAffiliations()))
                    .collect(java.util.stream.Collectors.toList());
        }
        
        // Filter by consumer
        if (params.getConsumer() != null && !params.getConsumer().isEmpty()) {
            result = result.stream()
                    .filter(p -> hasConsumer(p, params.getConsumer()))
                    .collect(java.util.stream.Collectors.toList());
        }
        
        // Apply sorting
        if (params.getSort() != null && !params.getSort().isEmpty()) {
            result = applySorting(result, params.getSort());
        }
        
        return result;
    }

    /**
     * KiÃƒÂ¡Ã‚Â»Ã†â€™m tra person cÃƒÆ’Ã‚Â³ match vÃƒÂ¡Ã‚Â»Ã¢â‚¬Âºi search query khÃƒÆ’Ã‚Â´ng
     */
    private boolean matchesQuery(OOAPIPerson person, String query) {
        if (person.getGivenName() != null && person.getGivenName().toLowerCase().contains(query)) return true;
        if (person.getSurname() != null && person.getSurname().toLowerCase().contains(query)) return true;
        if (person.getDisplayName() != null && person.getDisplayName().toLowerCase().contains(query)) return true;
        if (person.getMail() != null && person.getMail().toLowerCase().contains(query)) return true;
        return false;
    }

    /**
     * KiÃƒÂ¡Ã‚Â»Ã†â€™m tra person cÃƒÆ’Ã‚Â³ bÃƒÂ¡Ã‚ÂºÃ‚Â¥t kÃƒÂ¡Ã‚Â»Ã‚Â³ affiliation nÃƒÆ’Ã‚Â o trong danh sÃƒÆ’Ã‚Â¡ch khÃƒÆ’Ã‚Â´ng
     */
    private boolean hasAnyAffiliation(OOAPIPerson person, List<String> targetAffiliations) {
        if (person.getAffiliations() == null || person.getAffiliations().isEmpty()) return false;
        return person.getAffiliations().stream()
                .anyMatch(targetAffiliations::contains);
    }

    /**
     * KiÃƒÂ¡Ã‚Â»Ã†â€™m tra person cÃƒÆ’Ã‚Â³ consumer key khÃƒÆ’Ã‚Â´ng
     */
    private boolean hasConsumer(OOAPIPerson person, String consumerKey) {
        if (person.getConsumers() == null || person.getConsumers().isEmpty()) return false;
        return person.getConsumers().stream()
                .anyMatch(c -> consumerKey.equals(c.getConsumerKey()));
    }

    /**
     * Apply sorting cho danh sÃƒÆ’Ã‚Â¡ch persons
     */
    private List<OOAPIPerson> applySorting(List<OOAPIPerson> persons, List<String> sortParams) {
        List<OOAPIPerson> result = new ArrayList<>(persons);
        
        // Parse sort parameters vÃƒÆ’Ã‚Â  apply
        for (String sortParam : sortParams) {
            String[] parts = sortParam.split(",");
            String field = parts[0].trim();
            String direction = parts.length > 1 ? parts[1].trim() : "asc";
            boolean ascending = !"desc".equalsIgnoreCase(direction);
            
            result.sort((p1, p2) -> {
                int comparison = compareByField(p1, p2, field);
                return ascending ? comparison : -comparison;
            });
        }
        
        return result;
    }

    /**
     * So sÃƒÆ’Ã‚Â¡nh 2 persons theo field
     */
    private int compareByField(OOAPIPerson p1, OOAPIPerson p2, String field) {
        switch (field.toLowerCase()) {
            case "givenname":
                return compareStrings(p1.getGivenName(), p2.getGivenName());
            case "surname":
                return compareStrings(p1.getSurname(), p2.getSurname());
            case "displayname":
                return compareStrings(p1.getDisplayName(), p2.getDisplayName());
            case "mail":
                return compareStrings(p1.getMail(), p2.getMail());
            case "dateofbirth":
                return compareStrings(p1.getDateOfBirth(), p2.getDateOfBirth());
            case "personid":
                return compareStrings(p1.getPersonId(), p2.getPersonId());
            default:
                return 0;
        }
    }

    /**
     * Helper method Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚Â»Ã†â€™ so sÃƒÆ’Ã‚Â¡nh strings (null-safe)
     */
    private int compareStrings(String s1, String s2) {
        if (s1 == null && s2 == null) return 0;
        if (s1 == null) return 1;
        if (s2 == null) return -1;
        return s1.compareTo(s2);
    }
}
