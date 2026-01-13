package vn.edu.ctu.unified_ooapi_gateway.service.person;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.person.liferay.*;
import vn.edu.ctu.unified_ooapi_gateway.dto.person.ooapi.*;

import java.util.*;

@Slf4j
@Service("personTransformService")
@RequiredArgsConstructor
public class TransformService {

    private final LiferayService liferayService;
    private final AssociationLiferayService associationService;

    public Mono<OOAPIPersonResponse> transformToOOAPI() {
        log.info("Ã°Å¸Å¡â‚¬ Starting Person transformation...");
        return liferayService.getPersons()
            .flatMap(liferayResp -> {
                if (liferayResp.getItems() == null) return Mono.just(buildEmptyResponse());
                
                return Flux.fromIterable(liferayResp.getItems())
                    .flatMap(this::transformSinglePerson)
                    .collectList()
                    .map(items -> buildResponse(liferayResp, items));
            });
    }

    public Mono<OOAPIPersonResponse> transformToOOAPI(String primaryCode, Integer pageSize, 
                                                       Integer pageNumber, String consumer, 
                                                       String q, String affiliations, String sort) {
        log.info("Ã°Å¸Å¡â‚¬ Starting Person transformation with params - primaryCode: {}, pageSize: {}, pageNumber: {}, q: {}, affiliations: {}, sort: {}", 
                 primaryCode, pageSize, pageNumber, q, affiliations, sort);
        
        return liferayService.getPersons(primaryCode, pageSize, pageNumber, consumer, q, affiliations, sort)
            .flatMap(liferayResp -> {
                if (liferayResp.getItems() == null) return Mono.just(buildEmptyResponse());
                
                return Flux.fromIterable(liferayResp.getItems())
                    .flatMap(person -> transformSinglePerson(person, consumer))
                    .collectList()
                    .map(items -> buildResponse(liferayResp, items));
            });
    }

    private Mono<OOAPIPerson> transformSinglePerson(LiferayPerson lfPerson) {
        return transformSinglePerson(lfPerson, null);
    }

    private Mono<OOAPIPerson> transformSinglePerson(LiferayPerson lfPerson, String consumerKey) {
        // 1. GÃ¡Â»Âi API lÃ¡ÂºÂ¥y Address cho Person nÃƒÂ y
        return liferayService.getAddressesForPerson(lfPerson.getId())
            .flatMap(addrResp -> {
                // NÃ¡ÂºÂ¿u cÃƒÂ³ address, lÃ¡ÂºÂ¥y cÃƒÂ¡i Ã„â€˜Ã¡ÂºÂ§u tiÃƒÂªn Ã„â€˜Ã¡Â»Æ’ xÃ¡Â»Â­ lÃƒÂ½ (OOAPI Person chÃ¡Â»â€° chÃ¡Â»Â©a 1 address object)
                if (addrResp.getItems() != null && !addrResp.getItems().isEmpty()) {
                    LiferayAddress firstAddr = addrResp.getItems().get(0);
                    // 2. GÃ¡Â»Âi tiÃ¡ÂºÂ¿p API lÃ¡ÂºÂ¥y Geolocation cho Address nÃƒÂ y
                    return liferayService.getGeolocationsForAddress(firstAddr.getId())
                        .map(geoResp -> {
                            LiferayGeolocation geo = (geoResp.getItems() != null && !geoResp.getItems().isEmpty()) 
                                ? geoResp.getItems().get(0) : null;
                            return buildOOAPIAddress(firstAddr, geo);
                        });
                } else {
                    return Mono.justOrEmpty(null); // KhÃƒÂ´ng cÃƒÂ³ address
                }
            })
            .map(ooapiAddress -> buildOOAPIPerson(lfPerson, ooapiAddress, consumerKey))
            .defaultIfEmpty(buildOOAPIPerson(lfPerson, null, consumerKey)); // NÃ¡ÂºÂ¿u khÃƒÂ´ng cÃƒÂ³ address, vÃ¡ÂºÂ«n trÃ¡ÂºÂ£ vÃ¡Â»Â person
    }

    private OOAPIAddress buildOOAPIAddress(LiferayAddress lfAddr, LiferayGeolocation lfGeo) {
        GeoLocation geo = null;
        if (lfGeo != null) {
            geo = GeoLocation.builder()
                .latitude(lfGeo.getLatitude())
                .longitude(lfGeo.getLongtituede()) // LÃ¡Â»â€”i chÃƒÂ­nh tÃ¡ÂºÂ£ tÃ¡Â»Â« Liferay
                .build();
        }
        
        // LÃ¡ÂºÂ¥y additional string
        List<LocalizedString> additional = new ArrayList<>();
        if (lfAddr.getAdditional() != null) {
            additional.add(LocalizedString.builder().language("vi-VN").value(lfAddr.getAdditional()).build());
        }

        String type = "postal";
        if (lfAddr.getType() != null && lfAddr.getType().containsKey("key")) {
            type = lfAddr.getType().get("key");
        }

        return OOAPIAddress.builder()
            .addressType(type)
            .street(lfAddr.getStreet())
            .streetNumber(lfAddr.getStreetNumber() != null ? String.valueOf(lfAddr.getStreetNumber()) : null)
            .city(lfAddr.getCity())
            .postalCode(lfAddr.getPostalCode())
            .countryCode(lfAddr.getCountryCode())
            .additional(additional)
            .geolocation(geo)
            .ext(new HashMap<>())
            .build();
    }

    private OOAPIPerson buildOOAPIPerson(LiferayPerson lf, OOAPIAddress address) {
        return buildOOAPIPerson(lf, address, null);
    }

    private OOAPIPerson buildOOAPIPerson(LiferayPerson lf, OOAPIAddress address, String consumerKey) {
        // Affiliations: Liferay trÃ¡ÂºÂ£ vÃ¡Â»Â object {key, name}, OOAPI cÃ¡ÂºÂ§n List<String> [key]
        List<String> affiliations = new ArrayList<>();
        if (lf.getAffiliations() != null && lf.getAffiliations().containsKey("key")) {
            affiliations.add(lf.getAffiliations().get("key"));
        }

        // Gender
        String gender = "unknown";
        if (lf.getGender() != null && lf.getGender().containsKey("key")) {
            gender = lf.getGender().get("key");
        }

        // Other Codes
        List<Code> otherCodes = new ArrayList<>();
        if (lf.getOtherCodes() != null) {
            otherCodes.add(Code.builder().codeType("legacy").code(lf.getOtherCodes()).build());
        }
        otherCodes.add(Code.builder().codeType("liferayId").code(String.valueOf(lf.getId())).build());

        // Date substring (yyyy-MM-dd)
        String dob = (lf.getDateOfBirth() != null && lf.getDateOfBirth().length() >= 10) 
                     ? lf.getDateOfBirth().substring(0, 10) : null;

        // Consumers
        List<Consumer> consumers = new ArrayList<>();
        if (consumerKey != null && !consumerKey.isEmpty()) {
            consumers.add(Consumer.builder().consumerKey(consumerKey).build());
        }
        
        // Language of choice: Liferay String Ã¢â€ â€™ OOAPI List<String>
        List<String> languageOfChoice = new ArrayList<>();
        if (lf.getLanguageOfChoice() != null && !lf.getLanguageOfChoice().isEmpty()) {
            languageOfChoice.add(lf.getLanguageOfChoice());
        }

        return OOAPIPerson.builder()
            .personId(lf.getExternalReferenceCode())
            .primaryCode(PrimaryCode.builder().codeType("identifier").code(lf.getPersonId()).build())
            .givenName(lf.getGivenName())
            .surname(lf.getSurname())
            .surnamePrefix(lf.getSurnamePrefix())
            .displayName(lf.getDisplayName())
            .initials(lf.getInitials())
            .dateOfBirth(dob)
            .cityOfBirth(lf.getCityOfBirth())
            .countryOfBirth(lf.getCountryOfBirth())
            .nationality(lf.getNationality())
            .activeEnrollment(lf.getActiveEnrollment())
            .affiliations(affiliations)
            .mail(lf.getMail())
            .secondaryMail(lf.getSecondaryMail())
            .telephoneNumber(lf.getTelephoneNumber())
            .mobileNumber(lf.getMobileNumber())
            .gender(gender)
            .titlePrefix(lf.getTitlePrefix())
            .titleSuffix(lf.getTitleSuffix())
            .office(lf.getOffice())
            .iceName(lf.getICEName())  // Liferay: iCEName
            .icePhoneNumber(lf.getICEPhoneNumber())  // Liferay: iCEPhoneNumber
            .iceRelation(lf.getICERelation())  // Liferay: iCERelation
            .languageOfChoice(languageOfChoice.isEmpty() ? null : languageOfChoice)
            .address(address) // GÃ¡ÂºÂ¯n address Ã„â€˜ÃƒÂ£ gÃ¡Â»â„¢p (hoÃ¡ÂºÂ·c null)
            .otherCodes(otherCodes)
            .consumers(consumers)
            .ext(new HashMap<>())
            .build();
    }

    private OOAPIPersonResponse buildResponse(LiferayPersonResponse lf, List<OOAPIPerson> items) {
        return OOAPIPersonResponse.builder()
            .pageSize(lf.getPageSize())
            .pageNumber(lf.getPage())
            .totalPages(lf.getLastPage())
            .hasNextPage(lf.getPage() < lf.getLastPage())
            .hasPreviousPage(lf.getPage() > 1)
            .items(items)
            .ext(new HashMap<>())
            .build();
    }
    
    private OOAPIPersonResponse buildEmptyResponse() {
        return OOAPIPersonResponse.builder().items(new ArrayList<>()).build();
    }

    // ========== REVERSE TRANSFORMATION: OOAPI Ã¢â€ â€™ LIFERAY ==========

    /**
     * TÃ¡ÂºÂ¡o Person mÃ¡Â»â€ºi: Transform OOAPI request Ã¢â€ â€™ Liferay format vÃƒÂ  thÃ¡Â»Â±c hiÃ¡Â»â€¡n nested creates
     */
    public Mono<OOAPIPersonCreateResponse> createPersonFromOOAPI(OOAPIPersonRequest request) {
        log.info("Ã°Å¸Å¡â‚¬ Starting Person creation from OOAPI request...");
        
        // 1. Transform OOAPI Ã¢â€ â€™ Liferay Person
        LiferayPerson liferayPerson = buildLiferayPerson(request);
        
        // 2. Build person vÃ¡Â»â€ºi addresses nested array nÃ¡ÂºÂ¿u cÃƒÂ³
        if (request.getAddress() != null) {
            List<LiferayAddress> addresses = new ArrayList<>();
            addresses.add(buildLiferayAddress(request.getAddress()));
            liferayPerson.setAddresses(addresses);
            log.debug("Ã°Å¸â€œÂ Added address to person object");
        }
        
        // 3. TÃ¡ÂºÂ¡o Person trong Liferay (vÃ¡Â»â€ºi addresses nÃ¡ÂºÂ¿u cÃƒÂ³)
        return liferayService.createPerson(liferayPerson)
            .map(createdPerson -> {
                log.info("Ã¢Å“â€¦ Person created with ID: {}", createdPerson.getId());
                boolean hasAddress = request.getAddress() != null;
                return buildCreateResponse(createdPerson, hasAddress);
            })
            .doOnSuccess(resp -> log.info("Ã¢Å“â€¦ Person creation completed: {}", resp.getPersonId()))
            .doOnError(e -> log.error("Ã¢ÂÅ’ Error creating person: {}", e.getMessage()));
    }
    
    /**
     * GET /persons/{personId}
     * LÃ¡ÂºÂ¥y thÃƒÂ´ng tin 1 person theo ID
     */
    public Mono<OOAPIPerson> getPersonByIdFromOOAPI(String personId) {
        log.info("Ã°Å¸â€Â Getting person by ID: {}", personId);
        
        return liferayService.getPersonById(personId)
            .flatMap(this::transformSinglePerson)
            .doOnSuccess(person -> log.info("Ã¢Å“â€¦ Person retrieved: {}", personId))
            .doOnError(e -> log.error("Ã¢ÂÅ’ Error getting person {}: {}", personId, e.getMessage()));
    }

    /**
     * Transform OOAPI PersonRequest Ã¢â€ â€™ Liferay Person format
     */
    private LiferayPerson buildLiferayPerson(OOAPIPersonRequest req) {
        LiferayPerson lf = new LiferayPerson();
        
        // Basic info
        if (req.getPrimaryCode() != null) {
            lf.setPersonId(req.getPrimaryCode().getCode()); // Map primaryCode.code Ã¢â€ â€™ personId
            lf.setPrimaryCode(req.getPrimaryCode().getCode()); // Map to primaryCode field
        }
        lf.setGivenName(req.getGivenName());
        lf.setSurname(req.getSurname());
        lf.setSurnamePrefix(req.getSurnamePrefix());
        lf.setDisplayName(req.getDisplayName());
        lf.setInitials(req.getInitials());
        lf.setActiveEnrollment(req.getActiveEnrollment());
        
        // Dates - OOAPI: yyyy-MM-dd, Liferay: yyyy-MM-ddTHH:mm:ss.SSSZ
        if (req.getDateOfBirth() != null) {
            lf.setDateOfBirth(req.getDateOfBirth() + "T00:00:00.000Z");
        }
        if (req.getDateOfNationality() != null) {
            lf.setDateOfNationality(req.getDateOfNationality() + "T00:00:00.000Z");
        }
        
        lf.setCityOfBirth(req.getCityOfBirth());
        lf.setCountryOfBirth(req.getCountryOfBirth());
        lf.setNationality(req.getNationality());
        
        // Affiliations: OOAPI List<String> Ã¢â€ â€™ Liferay {key, name}
        if (req.getAffiliations() != null && !req.getAffiliations().isEmpty()) {
            Map<String, String> affiliationMap = new HashMap<>();
            String key = req.getAffiliations().get(0); // LÃ¡ÂºÂ¥y affiliation Ã„â€˜Ã¡ÂºÂ§u tiÃƒÂªn
            affiliationMap.put("key", key);
            affiliationMap.put("name", capitalizeFirst(key));
            lf.setAffiliations(affiliationMap);
        }
        
        // Contact
        lf.setMail(req.getMail());
        lf.setSecondaryMail(req.getSecondaryMail());
        lf.setTelephoneNumber(req.getTelephoneNumber());
        lf.setMobileNumber(req.getMobileNumber());
        
        // Gender: OOAPI String Ã¢â€ â€™ Liferay {key, name}
        if (req.getGender() != null) {
            Map<String, String> genderMap = new HashMap<>();
            genderMap.put("key", req.getGender());
            genderMap.put("name", getGenderName(req.getGender()));
            lf.setGender(genderMap);
        }
        
        lf.setTitlePrefix(req.getTitlePrefix());
        lf.setTitleSuffix(req.getTitleSuffix());
        lf.setOffice(req.getOffice());
        
        // ICE contact - Map to Liferay field names (iCEName, iCEPhoneNumber, iCERelation)
        lf.setICEName(req.getIceName());
        lf.setICEPhoneNumber(req.getIcePhoneNumber());
        lf.setICERelation(req.getIceRelation());
        
        // Language of choice: OOAPI List<String> Ã¢â€ â€™ Liferay String (first language)
        if (req.getLanguageOfChoice() != null && !req.getLanguageOfChoice().isEmpty()) {
            lf.setLanguageOfChoice(req.getLanguageOfChoice().get(0));
        }
        
        // Other codes
        if (req.getOtherCodes() != null && !req.getOtherCodes().isEmpty()) {
            lf.setOtherCodes(req.getOtherCodes().get(0).getCode());
        }
        
        return lf;
    }

    /**
     * Transform OOAPI Address Ã¢â€ â€™ Liferay Address
     */
    private LiferayAddress buildLiferayAddress(OOAPIAddress addr) {
        LiferayAddress lf = new LiferayAddress();
        
        lf.setStreet(addr.getStreet());
        if (addr.getStreetNumber() != null) {
            try {
                lf.setStreetNumber(Integer.parseInt(addr.getStreetNumber()));
            } catch (NumberFormatException e) {
                lf.setStreetNumber(0);
            }
        }
        lf.setCity(addr.getCity());
        lf.setPostalCode(addr.getPostalCode());
        lf.setCountryCode(addr.getCountryCode());
        
        // Additional
        if (addr.getAdditional() != null && !addr.getAdditional().isEmpty()) {
            lf.setAdditional(addr.getAdditional().get(0).getValue());
        }
        
        // Type: OOAPI String Ã¢â€ â€™ Liferay {key, name} (REQUIRED by Liferay)
        // Valid values: teaching, visit, permanent, temporary, boarding, contact
        Map<String, String> typeMap = new HashMap<>();
        if (addr.getAddressType() != null && !addr.getAddressType().isEmpty()) {
            String key = addr.getAddressType().toLowerCase();
            typeMap.put("key", key);
            typeMap.put("name", getAddressTypeName(key));
        } else {
            // Default to "permanent" (ThÃ†Â°Ã¡Â»Âng trÃƒÂº) if not provided
            typeMap.put("key", "permanent");
            typeMap.put("name", "ThÃ†Â°Ã¡Â»Âng trÃƒÂº");
        }
        lf.setType(typeMap);
        
        // Geolocation nested array
        if (addr.getGeolocation() != null) {
            List<LiferayGeolocation> geolocations = new ArrayList<>();
            geolocations.add(buildLiferayGeolocation(addr.getGeolocation()));
            lf.setGeolocations(geolocations);
            log.debug("Ã°Å¸Å’Â Added geolocation to address");
        }
        
        return lf;
    }

    /**
     * Transform OOAPI Geolocation Ã¢â€ â€™ Liferay Geolocation
     */
    private LiferayGeolocation buildLiferayGeolocation(GeoLocation geo) {
        LiferayGeolocation lf = new LiferayGeolocation();
        lf.setLatitude(geo.getLatitude());
        lf.setLongtituede(geo.getLongitude()); // Typo tÃ¡Â»Â« Liferay API
        return lf;
    }

    /**
     * Build OOAPI Create Response (201)
     */
    private OOAPIPersonCreateResponse buildCreateResponse(LiferayPerson createdPerson, boolean addressCreated) {
        List<LocalizedString> messages = new ArrayList<>();
        
        String baseMessage = "Person created successfully with ID: " + createdPerson.getPersonId();
        String baseMessageVi = "TÃ¡ÂºÂ¡o ngÃ†Â°Ã¡Â»Âi dÃƒÂ¹ng thÃƒÂ nh cÃƒÂ´ng vÃ¡Â»â€ºi mÃƒÂ£: " + createdPerson.getPersonId();
        
        if (addressCreated) {
            baseMessage += ". Address created successfully.";
            baseMessageVi += ". Ã„ÂÃ¡Â»â€¹a chÃ¡Â»â€° Ã„â€˜ÃƒÂ£ Ã„â€˜Ã†Â°Ã¡Â»Â£c tÃ¡ÂºÂ¡o thÃƒÂ nh cÃƒÂ´ng.";
        }
        
        messages.add(LocalizedString.builder()
            .language("en-GB")
            .value(baseMessage)
            .build());
        messages.add(LocalizedString.builder()
            .language("vi-VN")
            .value(baseMessageVi)
            .build());
        
        return OOAPIPersonCreateResponse.builder()
            .personId(createdPerson.getExternalReferenceCode()) // UUID
            .message(messages)
            .redirect(null) // Optional deeplink
            .build();
    }

    // Helper methods
    private String capitalizeFirst(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    private String getGenderName(String key) {
        switch (key) {
            case "M": return "Male";
            case "F": return "Female";
            case "X": return "Non-binary";
            case "U": return "Unknown";
            default: return "Unknown";
        }
    }
    
    /**
     * Map address type key to Vietnamese name
     */
    private String getAddressTypeName(String key) {
        return switch (key) {
            case "teaching" -> "CÃ†Â¡ sÃ¡Â»Å¸";
            case "visit" -> "TrÃ¡Â»Â¥ sÃ¡Â»Å¸ chÃƒÂ­nh";
            case "permanent" -> "ThÃ†Â°Ã¡Â»Âng trÃƒÂº";
            case "temporary" -> "TÃ¡ÂºÂ¡m trÃƒÂº";
            case "boarding" -> "NÃ¡Â»â„¢i trÃƒÂº";
            case "contact" -> "Ã„ÂÃ¡Â»â€¹a chÃ¡Â»â€° liÃƒÂªn lÃ¡ÂºÂ¡c";
            default -> capitalizeFirst(key);
        };
    }
    
    /**
     * GET /persons/{personId}/associations
     * LÃ¡ÂºÂ¥y danh sÃƒÂ¡ch associations cÃ¡Â»Â§a person
     */
    public Mono<OOAPIAssociationResponse> getPersonAssociations(String personId, Integer pageSize, Integer pageNumber,
                                                                 String consumer, String associationType, String role, 
                                                                 String state, String resultState, String sort) {
        log.info("Ã°Å¸â€Â Getting associations for person: {} with filters - associationType: {}, role: {}, state: {}, resultState: {}", 
                 personId, associationType, role, state, resultState);
        
        return associationService.getAssociationsForPerson(personId)
            .flatMap(liferayResp -> {
                if (liferayResp.getItems() == null || liferayResp.getItems().isEmpty()) {
                    log.info("No associations found for person: {}", personId);
                    return Mono.just(buildEmptyAssociationResponse(pageSize, pageNumber));
                }
                
                // Transform tÃ¡Â»Â«ng association vÃ¡Â»â€ºi nested data
                return Flux.fromIterable(liferayResp.getItems())
                    .flatMap(this::transformAssociation)
                    .filter(assoc -> filterAssociation(assoc, associationType, role, state, resultState))
                    .collectList()
                    .map(items -> {
                        // Apply sorting
                        if (sort != null && !sort.isEmpty()) {
                            items = sortAssociations(items, sort);
                        }
                        return buildAssociationResponse(liferayResp, items, pageSize, pageNumber);
                    });
            })
            .doOnSuccess(resp -> log.info("Ã¢Å“â€¦ Returned {} associations after filtering", resp.getItems().size()))
            .onErrorResume(e -> {
                log.error("Ã¢ÂÅ’ Error getting associations: {}", e.getMessage());
                return Mono.just(buildEmptyAssociationResponse(pageSize, pageNumber));
            });
    }
    
    /**
     * Filter association by query parameters
     */
    private boolean filterAssociation(OOAPIAssociation assoc, String associationType, String role, 
                                      String state, String resultState) {
        // Filter by associationType
        if (associationType != null && !associationType.isEmpty()) {
            if (assoc.getAssociationType() == null || !assoc.getAssociationType().equals(associationType)) {
                return false;
            }
        }
        
        // Filter by role
        if (role != null && !role.isEmpty()) {
            if (assoc.getRole() == null || !assoc.getRole().equals(role)) {
                return false;
            }
        }
        
        // Filter by state
        if (state != null && !state.isEmpty()) {
            if (assoc.getState() == null || !assoc.getState().equals(state)) {
                return false;
            }
        }
        
        // Filter by resultState
        if (resultState != null && !resultState.isEmpty()) {
            if (assoc.getResult() == null || assoc.getResult().getState() == null || 
                !assoc.getResult().getState().equals(resultState)) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * Sort associations by field
     */
    private java.util.List<OOAPIAssociation> sortAssociations(java.util.List<OOAPIAssociation> items, String sort) {
        boolean descending = sort.startsWith("-");
        String field = descending ? sort.substring(1) : sort;
        
        java.util.Comparator<OOAPIAssociation> comparator;
        
        switch (field) {
            case "associationId":
                comparator = java.util.Comparator.comparing(a -> a.getAssociationId() != null ? a.getAssociationId() : "");
                break;
            case "associationType":
                comparator = java.util.Comparator.comparing(a -> a.getAssociationType() != null ? a.getAssociationType() : "");
                break;
            case "role":
                comparator = java.util.Comparator.comparing(a -> a.getRole() != null ? a.getRole() : "");
                break;
            case "state":
                comparator = java.util.Comparator.comparing(a -> a.getState() != null ? a.getState() : "");
                break;
            default:
                // Default sort by associationId
                comparator = java.util.Comparator.comparing(a -> a.getAssociationId() != null ? a.getAssociationId() : "");
        }
        
        if (descending) {
            comparator = comparator.reversed();
        }
        
        items.sort(comparator);
        return items;
    }
    
    private Mono<OOAPIAssociation> transformAssociation(LiferayAssociation lfAssoc) {
        log.debug("Transforming association: {}", lfAssoc.getId());
        
        // LÃ¡ÂºÂ¥y offering data nÃ¡ÂºÂ¿u cÃƒÂ³
        if (lfAssoc.getR_associationes_c_offeringId() != null) {
            return associationService.getOffering(lfAssoc.getR_associationes_c_offeringId())
                .flatMap(offering -> 
                    transformOfferingWithDetails(offering)
                        .flatMap(expandedOffering -> {
                            // LÃ¡ÂºÂ¥y academic session vÃƒÂ  result
                            Mono<OOAPIAcademicSessionSimple> academicSessionMono = 
                                getAcademicSessionIfNeeded(offering);
                            Mono<OOAPIResult> resultMono = 
                                getResultIfNeeded(lfAssoc);
                            
                            // Combine vÃ¡Â»â€ºi nullable values
                            return academicSessionMono
                                .flatMap(academicSession -> 
                                    resultMono
                                        .map(result -> buildOOAPIAssociation(lfAssoc, expandedOffering, result, academicSession))
                                        .switchIfEmpty(Mono.just(buildOOAPIAssociation(lfAssoc, expandedOffering, null, academicSession)))
                                )
                                .switchIfEmpty(
                                    resultMono
                                        .map(result -> buildOOAPIAssociation(lfAssoc, expandedOffering, result, null))
                                        .switchIfEmpty(Mono.just(buildOOAPIAssociation(lfAssoc, expandedOffering, null, null)))
                                );
                        })
                )
                .switchIfEmpty(
                    getResultIfNeeded(lfAssoc)
                        .map(result -> buildOOAPIAssociation(lfAssoc, null, result, null))
                        .switchIfEmpty(Mono.just(buildOOAPIAssociation(lfAssoc, null, null, null)))
                )
                .onErrorResume(e -> {
                    log.error("Error transforming association {}: {}. Returning basic association", lfAssoc.getId(), e.getMessage());
                    return Mono.just(buildOOAPIAssociation(lfAssoc, null, null, null));
                });
        }
        
        return getResultIfNeeded(lfAssoc)
            .map(result -> buildOOAPIAssociation(lfAssoc, null, result, null))
            .switchIfEmpty(Mono.just(buildOOAPIAssociation(lfAssoc, null, null, null)))
            .onErrorResume(e -> {
                log.error("Error getting result for association {}: {}. Returning basic association", lfAssoc.getId(), e.getMessage());
                return Mono.just(buildOOAPIAssociation(lfAssoc, null, null, null));
            });
    }
    
    private Mono<OOAPIAcademicSessionSimple> getAcademicSessionIfNeeded(LiferayOffering offering) {
        if (offering.getR_academicSessionOffering_c_academicSessionId() != null && 
            offering.getR_academicSessionOffering_c_academicSessionId() > 0) {
            return associationService.getAcademicSession(offering.getR_academicSessionOffering_c_academicSessionId())
                .map(this::transformAcademicSession)
                .onErrorResume(e -> {
                    log.warn("Error fetching academic session: {}", e.getMessage());
                    return Mono.empty();
                });
        }
        return Mono.empty();
    }
    
    /**
     * Lấy result dựa trên associationType
     * - programOfferingAssociation → getProgramResult
     * - courseOfferingAssociation → getCourseResult  
     * - componentOfferingAssociation → getComponentResult
     */
    private Mono<OOAPIResult> getResultIfNeeded(LiferayAssociation lfAssoc) {
        if (lfAssoc.getId() == null || lfAssoc.getAssociationType() == null) {
            return Mono.empty();
        }
        
        String assocType = getMapValue(lfAssoc.getAssociationType(), "key");
        if (assocType == null || assocType.isEmpty()) {
            return Mono.empty();
        }
        
        log.info("🔍 Getting result for association {} with type: {}", lfAssoc.getId(), assocType);
        
        // So sánh case-insensitive vì Liferay có thể trả về "CourseOfferingAssociation" hoặc "courseOfferingAssociation"
        String assocTypeLower = assocType.toLowerCase();
        Mono<LiferayResultResponse> resultMono;
        
        if (assocTypeLower.contains("program")) {
            log.info("📚 Fetching PROGRAM result for association {}", lfAssoc.getId());
            resultMono = associationService.getProgramResult(lfAssoc.getId());
        } else if (assocTypeLower.contains("course")) {
            log.info("📖 Fetching COURSE result for association {}", lfAssoc.getId());
            resultMono = associationService.getCourseResult(lfAssoc.getId());
        } else if (assocTypeLower.contains("component")) {
            log.info("📝 Fetching COMPONENT result for association {}", lfAssoc.getId());
            resultMono = associationService.getComponentResult(lfAssoc.getId());
        } else {
            log.warn("❌ Unknown association type: {}", assocType);
            return Mono.empty();
        }
        
        return resultMono
            .flatMap(response -> {
                if (response.getItems() != null && !response.getItems().isEmpty()) {
                    LiferayResult firstResult = response.getItems().get(0);
                    log.info("✅ Found result: {} for association {}", firstResult.getId(), lfAssoc.getId());
                    return Mono.just(transformResult(firstResult));
                }
                log.warn("⚠️ No result items found for association {}", lfAssoc.getId());
                return Mono.empty();
            })
            .onErrorResume(e -> {
                log.error("❌ Error fetching {} result for association {}: {}", assocType, lfAssoc.getId(), e.getMessage());
                return Mono.empty();
            });
    }
    
    private OOAPIAssociation buildOOAPIAssociation(LiferayAssociation lfAssoc, 
                                                    OOAPIOfferingExpanded offering,
                                                    OOAPIResult result,
                                                    OOAPIAcademicSessionSimple academicSession) {
        return OOAPIAssociation.builder()
            .associationId(lfAssoc.getExternalReferenceCode())
            .associationType(getMapValue(lfAssoc.getAssociationType(), "key"))
            .role(getMapValue(lfAssoc.getRole(), "key"))
            .state(getMapValue(lfAssoc.getState(), "key"))
            .remoteState(getMapValue(lfAssoc.getRemoteState(), "key"))
            .result(result)
            .offering(offering)
            .academicSession(academicSession)
            .build();
    }
    
    private OOAPIResult transformResult(LiferayResult lfResult) {
        // Parse studyLoad
        OOAPIResult.StudyLoad studyLoad = null;
        if (lfResult.getStudyLoad() != null) {
            String studyLoadUnit = getMapValue(lfResult.getStudyLoad(), "key");
            Integer value = null;
            try {
                value = Integer.parseInt(studyLoadUnit);
            } catch (Exception e) {
                // Ignore parse error
            }
            studyLoad = OOAPIResult.StudyLoad.builder()
                .studyLoadUnit("ects")
                .value(value)
                .build();
        }
        
        return OOAPIResult.builder()
            .state(getMapValue(lfResult.getState(), "key"))
            .pass(getMapValue(lfResult.getPass(), "key"))
            .comment(lfResult.getComment())
            .score(lfResult.getScore())
            .resultDate(convertDateFormat(lfResult.getResultDate()))
            .studyLoad(studyLoad)
            .build();
    }
    
    private Mono<OOAPIOfferingExpanded> transformOfferingWithDetails(LiferayOffering lfOff) {
        log.debug("Transforming offering with details: {}", lfOff.getId());
        
        // LÃ¡ÂºÂ¥y addresses
        return getOrganizationAddresses(lfOff)
            .flatMap(addresses -> {
                // LÃ¡ÂºÂ¥y academic session nÃ¡ÂºÂ¿u cÃƒÂ³
                if (lfOff.getR_academicSessionOffering_c_academicSessionId() != null && 
                    lfOff.getR_academicSessionOffering_c_academicSessionId() > 0) {
                    return associationService.getAcademicSession(lfOff.getR_academicSessionOffering_c_academicSessionId())
                        .map(this::transformAcademicSession)
                        .flatMap(academicSession -> 
                            getPriceInformationIfNeeded(lfOff)
                                .map(priceInfo -> buildOOAPIOfferingExpanded(lfOff, addresses, academicSession, priceInfo))
                        )
                        .switchIfEmpty(getPriceInformationIfNeeded(lfOff)
                            .map(priceInfo -> buildOOAPIOfferingExpanded(lfOff, addresses, null, priceInfo)));
                }
                
                // KhÃƒÂ´ng cÃƒÂ³ academic session
                return getPriceInformationIfNeeded(lfOff)
                    .map(priceInfo -> buildOOAPIOfferingExpanded(lfOff, addresses, null, priceInfo));
            })
            .onErrorResume(e -> {
                log.error("Error transforming offering: {}", e.getMessage());
                return Mono.just(buildOOAPIOfferingExpanded(lfOff, List.of(), null, List.of()));
            });
    }
    
    private Mono<List<PriceInformation>> getPriceInformationIfNeeded(LiferayOffering lfOff) {
        if (lfOff.getId() != null && lfOff.getId() > 0) {
            return associationService.getPriceInformation(lfOff.getId())
                .map(this::transformPriceInformation)
                .onErrorResume(e -> Mono.just(List.of()));
        }
        return Mono.just(List.of());
    }
    
    private Mono<List<OOAPIAddress>> getOrganizationAddresses(LiferayOffering lfOff) {
        if (lfOff.getR_offerings_c_organizationId() == null || lfOff.getR_offerings_c_organizationId() <= 0) {
            return Mono.just(List.of());
        }
        
        return associationService.getOrganizationAddresses(lfOff.getR_offerings_c_organizationId())
            .flatMap(addrResp -> {
                if (addrResp.getItems() == null || addrResp.getItems().isEmpty()) {
                    return Mono.just(List.<OOAPIAddress>of());
                }
                return Flux.fromIterable(addrResp.getItems())
                    .flatMap(addr -> {
                        if (addr.getId() != null) {
                            // Sử dụng associationService.getGeoLocationsByAddress
                            return associationService.getGeoLocationsByAddress(addr.getId())
                                .map(geoResp -> {
                                    if (geoResp.getItems() != null && !geoResp.getItems().isEmpty()) {
                                        return buildOOAPIAddress(addr, geoResp.getItems().get(0));
                                    }
                                    return buildOOAPIAddress(addr, null);
                                })
                                .onErrorResume(e -> Mono.just(buildOOAPIAddress(addr, null)));
                        }
                        return Mono.just(buildOOAPIAddress(addr, null));
                    })
                    .collectList();
            })
            .onErrorResume(e -> {
                log.warn("Error getting addresses: {}", e.getMessage());
                return Mono.just(List.of());
            });
    }
    
    private OOAPIAcademicSessionSimple transformAcademicSession(LiferayAcademicSession lfSession) {
        return OOAPIAcademicSessionSimple.builder()
            .academicSessionId(lfSession.getExternalReferenceCode())
            .academicSessionType(getMapValue(lfSession.getAcademicSessionType(), "key"))
            .primaryCode(PrimaryCode.builder()
                .codeType("identifier")
                .code(lfSession.getAcademicSessionID())
                .build())
            .name(buildLocalizedString(lfSession.getName()))
            .startDate(convertDateFormat(lfSession.getStartDate()))
            .endDate(convertDateFormat(lfSession.getEndDate()))
            .year(lfSession.getYear())
            .build();
    }
    
    private List<PriceInformation> transformPriceInformation(List<LiferayCost> costs) {
        if (costs == null || costs.isEmpty()) return List.of();
        
        return costs.stream()
            .map(cost -> PriceInformation.builder()
                .costType(getMapValue(cost.getCostType(), "key"))
                .amount(cost.getAmounts())
                .vatAmount(cost.getVatAmount())
                .amountWithoutVat(cost.getAmountWithoutVat())
                .currency(cost.getCurrency())
                .displayAmount(buildLocalizedString(cost.getDisplayAmount()))
                .build())
            .toList();
    }
    
    private OOAPIOfferingExpanded buildOOAPIOfferingExpanded(LiferayOffering lfOff, 
                                                             List<OOAPIAddress> addresses,
                                                             OOAPIAcademicSessionSimple academicSession,
                                                             List<PriceInformation> priceInfo) {
        // Build otherCodes nÃ¡ÂºÂ¿u cÃƒÂ³
        List<Code> otherCodes = null;
        if (lfOff.getOtherCodes() != null && !lfOff.getOtherCodes().isEmpty()) {
            otherCodes = List.of(Code.builder()
                .codeType("identifier")
                .code(lfOff.getOtherCodes())
                .build());
        }
        
        return OOAPIOfferingExpanded.builder()
            .offeringId(lfOff.getExternalReferenceCode())
            .primaryCode(PrimaryCode.builder()
                .codeType("identifier")
                .code(lfOff.getPrimaryCode())
                .build())
            .offeringType(getMapValue(lfOff.getOfferingType(), "key"))
            .academicSession(academicSession != null ? academicSession.getAcademicSessionId() : 
                lfOff.getR_academicSessionOffering_c_academicSessionERC())
            .name(buildLocalizedString(lfOff.getName()))
            .abbreviation(lfOff.getAbbreviation())
            .description(buildLocalizedString(lfOff.getDescription()))
            .teachingLanguage(lfOff.getTeachingLanguage())
            .modeOfDelivery(lfOff.getModeOfDelivery() != null ? 
                List.of(getMapValue(lfOff.getModeOfDelivery(), "key")) : null)
            .maxNumberStudents(lfOff.getMaxNumberStudents())
            .minNumberStudents(lfOff.getMinNumberStudents())
            .enrolledNumberStudents(lfOff.getEnrolledNumberStudents())
            .pendingNumberStudents(lfOff.getPendingNumberStudents())
            .resultExpected(lfOff.getResultExpected())
            .resultValueType(buildResultValueType(lfOff.getResultValueType()))
            .link(lfOff.getLink())
            .otherCodes(otherCodes)
            .startDate(convertDateFormat(lfOff.getStartDate()))
            .endDate(convertDateFormat(lfOff.getEndDate()))
            .enrollStartDate(convertDateFormat(lfOff.getEnrollStartDate()))
            .enrollEndDate(convertDateFormat(lfOff.getEnrollEndDate()))
            .flexibleEntryPeriodStart(convertDateFormat(lfOff.getFlexibleEntryPeriodStart()))
            .flexibleEntryPeriodEnd(convertDateFormat(lfOff.getFlexibleEntryPeriodEnd()))
            .addresses(addresses.isEmpty() ? null : addresses)
            .priceInformation(priceInfo.isEmpty() ? null : priceInfo)
            .organization(lfOff.getR_offerings_c_organizationERC())
            .program(lfOff.getR_programOff_c_programOfferingERC())
            .build();
    }
    
    private List<LocalizedString> buildLocalizedString(String value) {
        if (value == null || value.isEmpty()) return null;
        return List.of(LocalizedString.builder()
            .language("vi-VN")
            .value(value)
            .build());
    }
    
    private String buildResultValueType(List<Map<String, String>> types) {
        if (types == null || types.isEmpty()) return null;
        return getMapValue(types.get(0), "key");
    }
    
    private String convertDateFormat(String liferayDate) {
        if (liferayDate == null) return null;
        // Liferay: "2025-06-06T00:00:00.000Z" -> OOAPI: "2025-06-06"
        if (liferayDate.contains("T")) {
            return liferayDate.substring(0, 10);
        }
        return liferayDate;
    }
    
    private String getMapValue(Map<String, String> map, String key) {
        if (map == null) return null;
        return map.get(key);
    }
    
    private OOAPIAssociationResponse buildEmptyAssociationResponse(Integer pageSize, Integer pageNumber) {
        return OOAPIAssociationResponse.builder()
            .pageSize(pageSize != null ? pageSize : 10)
            .pageNumber(pageNumber != null ? pageNumber : 1)
            .hasPreviousPage(false)
            .hasNextPage(false)
            .totalPages(0)
            .items(List.of())
            .build();
    }
    
    private OOAPIAssociationResponse buildAssociationResponse(LiferayAssociationResponse liferayResp, 
                                                               List<OOAPIAssociation> items,
                                                               Integer pageSize, Integer pageNumber) {
        int size = pageSize != null ? pageSize : 10;
        int page = pageNumber != null ? pageNumber : 1;
        int total = liferayResp.getTotalCount() != null ? liferayResp.getTotalCount() : items.size();
        int totalPages = (int) Math.ceil((double) total / size);
        
        return OOAPIAssociationResponse.builder()
            .pageSize(size)
            .pageNumber(page)
            .hasPreviousPage(page > 1)
            .hasNextPage(page < totalPages)
            .totalPages(totalPages)
            .items(items)
            .build();
    }
    
    // ==================== GROUPS TRANSFORMATION ====================
    
    /**
     * Get groups for a person by personId with filters
     */
    public Mono<OOAPIGroupResponse> getPersonGroups(String personId, Integer pageSize, Integer pageNumber,
                                                     String consumer, String q, String groupType, String sort) {
        log.info("Ã°Å¸â€Â Getting groups for person: {} with filters - q: {}, groupType: {}", personId, q, groupType);
        
        // First, get person to find numeric ID
        return getPersonByIdFromOOAPI(personId)
            .flatMap(person -> {
                // Extract numeric ID from person
                // Assuming we need to look up person by ERC first to get numeric ID
                return liferayService.getPersonById(personId)
                    .flatMap(liferayPerson -> {
                        if (liferayPerson.getId() == null) {
                            log.warn("No numeric ID found for person: {}", personId);
                            return Mono.just(buildEmptyGroupResponse(pageSize, pageNumber));
                        }
                        
                        return liferayService.getGroupsForPerson(liferayPerson.getId())
                            .flatMap(liferayResp -> {
                                if (liferayResp.getItems() == null || liferayResp.getItems().isEmpty()) {
                                    log.info("No groups found for person: {}", personId);
                                    return Mono.just(buildEmptyGroupResponse(pageSize, pageNumber));
                                }
                                
                                // Transform and filter groups
                                return Flux.fromIterable(liferayResp.getItems())
                                    .map(this::transformGroup)
                                    .filter(group -> filterGroup(group, q, groupType))
                                    .collectList()
                                    .map(items -> {
                                        // Apply sorting
                                        if (sort != null && !sort.isEmpty()) {
                                            items = sortGroups(items, sort);
                                        }
                                        return buildGroupResponse(liferayResp, items, pageSize, pageNumber);
                                    });
                            });
                    });
            })
            .doOnSuccess(resp -> log.info("Ã¢Å“â€¦ Returned {} groups after filtering", resp.getItems().size()))
            .onErrorResume(e -> {
                log.error("Ã¢ÂÅ’ Error getting groups: {}", e.getMessage());
                return Mono.just(buildEmptyGroupResponse(pageSize, pageNumber));
            });
    }
    
    /**
     * Filter group by query parameters
     */
    private boolean filterGroup(OOAPIGroup group, String q, String groupType) {
        // Filter by search query (q)
        if (q != null && !q.isEmpty()) {
            String searchLower = q.toLowerCase();
            boolean matchName = group.getName() != null && 
                group.getName().stream().anyMatch(ls -> 
                    ls.getValue() != null && ls.getValue().toLowerCase().contains(searchLower));
            boolean matchDescription = group.getDescription() != null && 
                group.getDescription().stream().anyMatch(ls -> 
                    ls.getValue() != null && ls.getValue().toLowerCase().contains(searchLower));
            boolean matchPrimaryCode = group.getPrimaryCode() != null && 
                group.getPrimaryCode().getCode() != null && 
                group.getPrimaryCode().getCode().toLowerCase().contains(searchLower);
            
            if (!matchName && !matchDescription && !matchPrimaryCode) {
                return false;
            }
        }
        
        // Filter by groupType
        if (groupType != null && !groupType.isEmpty()) {
            if (group.getGroupType() == null || !group.getGroupType().equals(groupType)) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * Sort groups by field
     */
    private java.util.List<OOAPIGroup> sortGroups(java.util.List<OOAPIGroup> items, String sort) {
        boolean descending = sort.startsWith("-");
        String field = descending ? sort.substring(1) : sort;
        
        java.util.Comparator<OOAPIGroup> comparator;
        
        switch (field) {
            case "name":
                comparator = java.util.Comparator.comparing(g -> 
                    g.getName() != null && !g.getName().isEmpty() && g.getName().get(0).getValue() != null 
                        ? g.getName().get(0).getValue() : "");
                break;
            case "groupId":
                comparator = java.util.Comparator.comparing(g -> g.getGroupId() != null ? g.getGroupId() : "");
                break;
            case "startDate":
                comparator = java.util.Comparator.comparing(g -> g.getStartDate() != null ? g.getStartDate() : "");
                break;
            default:
                // Default sort by name
                comparator = java.util.Comparator.comparing(g -> 
                    g.getName() != null && !g.getName().isEmpty() && g.getName().get(0).getValue() != null 
                        ? g.getName().get(0).getValue() : "");
        }
        
        if (descending) {
            comparator = comparator.reversed();
        }
        
        items.sort(comparator);
        return items;
    }
    
    /**
     * Transform LiferayGroup to OOAPIGroup
     */
    private OOAPIGroup transformGroup(LiferayGroup lfGroup) {
        log.debug("Transforming group: {} - {}", lfGroup.getId(), lfGroup.getName());
        
        // Build primaryCode
        PrimaryCode primaryCode = null;
        if (lfGroup.getPrimaryCode() != null && !lfGroup.getPrimaryCode().isEmpty()) {
            primaryCode = PrimaryCode.builder()
                .codeType("identifier")
                .code(lfGroup.getPrimaryCode())
                .build();
        }
        
        // Build name (LocalizedString list)
        List<LocalizedString> name = null;
        if (lfGroup.getName() != null && !lfGroup.getName().isEmpty()) {
            name = List.of(LocalizedString.builder()
                .language("vi-VN")
                .value(lfGroup.getName())
                .build());
        }
        
        // Build description (LocalizedString list)
        List<LocalizedString> description = null;
        if (lfGroup.getDescription() != null && !lfGroup.getDescription().isEmpty()) {
            description = List.of(LocalizedString.builder()
                .language("vi-VN")
                .value(lfGroup.getDescription())
                .build());
        }
        
        // Build otherCodes
        List<Code> otherCodes = null;
        if (lfGroup.getOtherCodes() != null && !lfGroup.getOtherCodes().isEmpty()) {
            otherCodes = List.of(Code.builder()
                .codeType("identifier")
                .code(lfGroup.getOtherCodes())
                .build());
        }
        
        // Map groupType from picklist
        String groupType = mapGroupType(lfGroup.getGroupType());
        
        return OOAPIGroup.builder()
            .groupId(lfGroup.getExternalReferenceCode())
            .primaryCode(primaryCode)
            .groupType(groupType)
            .name(name)
            .description(description)
            .startDate(convertDateFormat(lfGroup.getStartDate()))
            .endDate(convertDateFormat(lfGroup.getEndDate()))
            .personCount(lfGroup.getPersonCount())
            .otherCodes(otherCodes)
            .consumers(null) // No consumer data in Liferay
            .organization(lfGroup.getR_organizationHasGroup_c_organizationERC())
            .ext(null)
            .build();
    }
    
    /**
     * Map Liferay groupType to OOAPI groupType
     */
    private String mapGroupType(Map<String, String> groupTypeMap) {
        if (groupTypeMap == null) return null;
        
        String key = groupTypeMap.get("key");
        if (key == null) return null;
        
        // Map tÃ¡Â»Â« Liferay key sang OOAPI groupType
        return switch (key.toLowerCase()) {
            case "class" -> "learning group";
            case "project" -> "project group";
            case "study" -> "learning group";
            default -> key;
        };
    }
    
    private OOAPIGroupResponse buildEmptyGroupResponse(Integer pageSize, Integer pageNumber) {
        return OOAPIGroupResponse.builder()
            .pageSize(pageSize != null ? pageSize : 10)
            .pageNumber(pageNumber != null ? pageNumber : 1)
            .hasPreviousPage(false)
            .hasNextPage(false)
            .totalPages(0)
            .items(List.of())
            .build();
    }
    
    private OOAPIGroupResponse buildGroupResponse(LiferayGroupResponse liferayResp, 
                                                   List<OOAPIGroup> items,
                                                   Integer pageSize, Integer pageNumber) {
        int size = pageSize != null ? pageSize : 10;
        int page = pageNumber != null ? pageNumber : 1;
        int total = liferayResp.getTotalCount() != null ? liferayResp.getTotalCount() : items.size();
        int totalPages = (int) Math.ceil((double) total / size);
        
        return OOAPIGroupResponse.builder()
            .pageSize(size)
            .pageNumber(page)
            .hasPreviousPage(page > 1)
            .hasNextPage(page < totalPages)
            .totalPages(totalPages)
            .items(items)
            .build();
    }
}