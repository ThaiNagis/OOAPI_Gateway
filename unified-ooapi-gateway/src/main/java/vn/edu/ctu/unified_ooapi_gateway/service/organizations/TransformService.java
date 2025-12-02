package vn.edu.ctu.unified_ooapi_gateway.service.organizations;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.*;
import vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.*;

import java.util.Collections;
import java.util.Optional;
import java.util.HashMap;
import java.util.List;

@Slf4j
@Service("organizationsTransformService")
@RequiredArgsConstructor
public class TransformService {

    private final LiferayService liferayService;

    /**
     * Chuyá»ƒn Ä‘á»•i response tá»« Liferay sang chuáº©n OOAPI
     */
    public Mono<OOAPIOrganizationResponse> transformToOOAPI(String primaryCode,
                                                             Integer pageSize,
                                                             Integer pageNumber,
                                                             String consumer,
                                                             String q,
                                                             String organizationType,
                                                             java.util.List<String> sort) {
        log.info("ðŸš€ Starting Organization transformation to OOAPI... params: primaryCode={}, pageSize={}, pageNumber={}, consumer={}, q={}, organizationType={}, sort={}",
                primaryCode, pageSize, pageNumber, consumer, q, organizationType, sort);

        return liferayService.getOrganizations(primaryCode, pageSize, pageNumber, consumer, q, organizationType, sort)
                .flatMap(liferayResp -> {
                    if (liferayResp == null || liferayResp.getItems() == null || liferayResp.getItems().isEmpty()) {
                        log.warn("âš ï¸ No organizations received from Liferay.");
                        return Mono.just(buildEmptyResponse()); // Tráº£ vá» response rá»—ng
                    }

                    log.info("ðŸ“¦ Received {} organization items from Liferay. Processing...", liferayResp.getItems().size());

                    // DÃ¹ng Flux Ä‘á»ƒ xá»­ lÃ½ báº¥t Ä‘á»“ng bá»™ tá»«ng item
                    return Flux.fromIterable(liferayResp.getItems())
                            .flatMap(this::transformSingleOrganization) // Gá»i hÃ m chuyá»ƒn Ä‘á»•i cho tá»«ng item
                            .collectList()
                            .map(ooapiItems -> {
                                log.info("âœ… Successfully transformed {} organization items.", ooapiItems.size());
                                return buildResponse(liferayResp, ooapiItems); // XÃ¢y dá»±ng response cuá»‘i cÃ¹ng
                            });
                });
    }

    /**
     * Chuyá»ƒn Ä‘á»•i má»™t Organization theo ID
     */
    public Mono<OOAPIOrganization> transformSingleOrgToOOAPI(String organizationId) {
        log.info("ðŸš€ Fetching and transforming organization with ID: {}", organizationId);
        
        return liferayService.getOrganizationById(organizationId)
                .flatMap(this::transformSingleOrganization)
                .doOnSuccess(org -> log.info("âœ… Successfully transformed organization: {}", organizationId))
                .doOnError(e -> log.error("âŒ Error transforming organization: {}", organizationId, e));
    }

    /**
     * Chuyá»ƒn Ä‘á»•i má»™t LiferayOrganization thÃ nh OOAPIOrganization
     * ÄÃ¢y lÃ  hÃ m tá»•ng há»£p API
     */
    private Mono<OOAPIOrganization> transformSingleOrganization(LiferayOrganization lfOrg) {
        if (lfOrg == null) {
            log.warn("âš ï¸ Received null LiferayOrganization");
            return Mono.empty();
        }
        
        log.debug("Transforming organization: '{}' (ID: {})", lfOrg.getName(), lfOrg.getId());

        // BÆ°á»›c 1: Gá»i API Ä‘á»ƒ láº¥y danh sÃ¡ch Address cho Organization nÃ y
        Mono<List<OOAPIAddress>> ooapiAddressesMono = liferayService.getAddressesForOrganization(lfOrg.getId())
                .flatMap(addressResponse -> {
                    if (addressResponse.getItems() == null || addressResponse.getItems().isEmpty()) {
                        log.debug("No addresses found for org ID {}", lfOrg.getId());
                        return Mono.just(Collections.<OOAPIAddress>emptyList());
                    }
                    // Vá»›i má»—i address, gá»i thÃªm geolocation
                    return Flux.fromIterable(addressResponse.getItems())
                            .flatMap(this::transformSingleAddress) // HÃ m nÃ y gá»i geolocation bÃªn trong
                            .collectList();
                })
                .onErrorResume(e -> {
                    log.error("âŒ Error fetching addresses for org ID {}: {}", lfOrg.getId(), e.getMessage());
                    return Mono.just(Collections.<OOAPIAddress>emptyList());
                });

        // BÆ°á»›c 2: Chá» láº¥y Address xong, sau Ä‘Ã³ build OOAPIOrganization
        return ooapiAddressesMono.map(ooapiAddresses -> {
            
            // Láº¥y organizationType tá»« picklist key
            String orgType = "organization"; // Máº·c Ä‘á»‹nh
            if (lfOrg.getOrganizationType() != null && lfOrg.getOrganizationType().containsKey("key")) {
                orgType = lfOrg.getOrganizationType().get("key");
            }

            // Táº¡o primaryCode
            PrimaryCode primaryCode = PrimaryCode.builder()
                    .codeType("identifier")
                    .code(lfOrg.getPrimaryCode() != null ? lfOrg.getPrimaryCode() : lfOrg.getOrganizationID())
                    .build();

            // Táº¡o otherCodes
            List<Code> otherCodes = new java.util.ArrayList<>();
            if (lfOrg.getOtherCodes() != null && !lfOrg.getOtherCodes().isEmpty()) {
                otherCodes.add(Code.builder().codeType("legacyCode").code(lfOrg.getOtherCodes()).build());
            }
            otherCodes.add(Code.builder().codeType("liferayId").code(String.valueOf(lfOrg.getId())).build());


            // Táº¡o tÃªn Ä‘a ngÃ´n ngá»¯
            List<LocalizedString> names = Collections.singletonList(
                    LocalizedString.builder()
                            .language("vi-VN")
                            .value(lfOrg.getName())
                            .build()
            );

            // Táº¡o mÃ´ táº£ Ä‘a ngÃ´n ngá»¯
            List<LocalizedString> descriptions = Collections.singletonList(
                    LocalizedString.builder()
                            .language("vi-VN")
                            .value(lfOrg.getDescription())
                            .build()
            );

            return OOAPIOrganization.builder()
                    .organizationId(lfOrg.getExternalReferenceCode())
                    .primaryCode(primaryCode)
                    .organizationType(orgType)
                    .name(names)
                    .shortName(lfOrg.getShortName())
                    .description(descriptions)
                    .addresses(ooapiAddresses) // Gáº¯n danh sÃ¡ch address Ä‘Ã£ xá»­ lÃ½
                    .otherCodes(otherCodes)
                    .parent(lfOrg.getParentOrganizationERC()) // Láº¥y ERC cá»§a cha
                    .children(Collections.emptyList()) // KhÃ´ng cÃ³ dá»¯ liá»‡u children trá»±c tiáº¿p
                    .consumers(Collections.emptyList())
                    .ext(new HashMap<>())
                    .build();
        });
    }

    /**
     * Chuyá»ƒn Ä‘á»•i má»™t LiferayAddress thÃ nh OOAPIAddress
     * HÃ m nÃ y gá»i API Geolocation
     */
    private Mono<OOAPIAddress> transformSingleAddress(LiferayAddress lfAddr) {
        log.debug("Transforming address for ID: {}", lfAddr.getId());

        // BÆ°á»›c 1: Gá»i API láº¥y Geolocation (giáº£ sá»­ chá»‰ láº¥y 1)
        Mono<LiferayGeolocation> geolocationMono = liferayService.getGeolocationsForAddress(lfAddr.getId())
                .map(geoResponse -> {
                    if (geoResponse.getItems() != null && !geoResponse.getItems().isEmpty()) {
                        return geoResponse.getItems().get(0); // Láº¥y cÃ¡i Ä‘áº§u tiÃªn
                    }
                    return null; // KhÃ´ng tÃ¬m tháº¥y
                });

        // BÆ°á»›c 2: Chá» láº¥y Geolocation xong, sau Ä‘Ã³ build OOAPIAddress
        return geolocationMono.map(lfGeo -> {
            
            Geolocation ooapiGeo = null;
            if (lfGeo != null && lfGeo.getLatitude() != null && lfGeo.getLongitude() != null) {
                ooapiGeo = Geolocation.builder()
                        .latitude(lfGeo.getLatitude())
                        .longitude(lfGeo.getLongitude())
                        .build();
            }

            // Láº¥y addressType tá»« picklist key
            String addrType = "postal"; // Máº·c Ä‘á»‹nh
            if (lfAddr.getType() != null && lfAddr.getType().containsKey("key")) {
                addrType = lfAddr.getType().get("key");
            }
            
            // Xá»­ lÃ½ 'additional' vÃ  'hamletArea'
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
                    .geolocation(ooapiGeo) // Gáº¯n geolocation Ä‘Ã£ xá»­ lÃ½
                    .ext(new HashMap<>())
                    .build();
        });
    }

    /**
     * XÃ¢y dá»±ng response OOAPI hoÃ n chá»‰nh
     */
    private OOAPIOrganizationResponse buildResponse(LiferayOrganizationResponse lf, List<OOAPIOrganization> items) {
        int currentPage = (lf.getPage() != null) ? lf.getPage() : 1;
        int lastPage = (lf.getLastPage() != null) ? lf.getLastPage() : 1;

        return OOAPIOrganizationResponse.builder()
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
     * XÃ¢y dá»±ng response OOAPI rá»—ng
     */
    private OOAPIOrganizationResponse buildEmptyResponse() {
        return OOAPIOrganizationResponse.builder()
                .pageSize(0)
                .pageNumber(1)
                .totalPages(1)
                .hasNextPage(false)
                .hasPreviousPage(false)
                .items(Collections.emptyList())
                .ext(new HashMap<>())
                .build();
    }

    /**
     * Chuyá»ƒn Ä‘á»•i danh sÃ¡ch Programs cá»§a má»™t Organization
     */
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIProgramResponse> transformProgramsToOOAPI(
            String organizationERC,
            Integer pageSize,
            Integer pageNumber,
            String consumer,
            String q,
            String teachingLanguage,
            String programType,
            String qualificationAwarded,
            String levelOfQualification,
            String sector,
            String fieldsOfStudy,
            String sort) {
        log.info("ðŸš€ Starting Programs transformation to OOAPI for org: {} with filters", organizationERC);
        
        return liferayService.getProgramsForOrganization(
                organizationERC, pageSize, pageNumber, consumer, q, 
                teachingLanguage, programType, qualificationAwarded, 
                levelOfQualification, sector, fieldsOfStudy, sort)
                .flatMap(liferayResp -> {
                    if (liferayResp == null || liferayResp.getItems() == null || liferayResp.getItems().isEmpty()) {
                        log.warn("âš ï¸ No programs received from Liferay for org: {}", organizationERC);
                        return Mono.just(buildEmptyProgramResponse());
                    }

                    log.info("ðŸ“¦ Received {} program items from Liferay. Processing...", liferayResp.getItems().size());

                    // DÃ¹ng Flux Ä‘á»ƒ xá»­ lÃ½ báº¥t Ä‘á»“ng bá»™ tá»«ng item
                    return Flux.fromIterable(liferayResp.getItems())
                            .flatMap(lfProg -> transformSingleProgram(lfProg, organizationERC))
                            .collectList()
                            .map(ooapiPrograms -> {
                                log.info("âœ… Successfully transformed {} program items.", ooapiPrograms.size());
                                return buildProgramResponse(liferayResp, ooapiPrograms);
                            });
                })
                .onErrorResume(e -> {
                    log.error("âŒ Error during programs transformation for org {}", organizationERC, e);
                    return Mono.just(buildEmptyProgramResponse());
                });
    }

    /**
     * Chuyá»ƒn Ä‘á»•i má»™t LiferayProgram thÃ nh OOAPIProgram
     */
    private Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIProgram> transformSingleProgram(
            vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayProgram lfProg, 
            String organizationERC) {
        log.debug("Transforming program: '{}' (ID: {})", lfProg.getProgramID(), lfProg.getId());

        // Láº¥y Ä‘á»‹a chá»‰ cá»§a organization Ä‘á»ƒ gáº¯n vÃ o program
        Long orgId = lfProg.getR_organizationHasProgram_c_organizationId();
        Mono<List<OOAPIAddress>> addressesMono;
        
        if (orgId != null && orgId > 0) {
            addressesMono = liferayService.getAddressesForOrganization(orgId)
                    .flatMap(addressResponse -> {
                        if (addressResponse.getItems() == null || addressResponse.getItems().isEmpty()) {
                            return Mono.just(Collections.<OOAPIAddress>emptyList());
                        }
                        return Flux.fromIterable(addressResponse.getItems())
                                .flatMap(this::transformSingleAddress)
                                .collectList();
                    });
        } else {
            addressesMono = Mono.just(Collections.emptyList());
        }

        return addressesMono.map(addresses -> {
            // Xá»­ lÃ½ programType
            String progType = "program";
            if (lfProg.getProgramType() != null && lfProg.getProgramType().containsKey("key")) {
                progType = lfProg.getProgramType().get("key");
            }

            // Táº¡o primaryCode
            PrimaryCode primaryCode = PrimaryCode.builder()
                    .codeType("identifier")
                    .code(lfProg.getProgramID())
                    .build();

            // Táº¡o tÃªn chÆ°Æ¡ng trÃ¬nh
            List<LocalizedString> names = Collections.singletonList(
                    LocalizedString.builder()
                            .language("vi-VN")
                            .value(lfProg.getDescription())
                            .build()
            );

            // Táº¡o mÃ´ táº£
            List<LocalizedString> descriptions = Collections.singletonList(
                    LocalizedString.builder()
                            .language("vi-VN")
                            .value(lfProg.getDescription())
                            .build()
            );

            // Xá»­ lÃ½ qualificationAwarded
            String qualification = "None";
            if (lfProg.getQualificationAwarded() != null && lfProg.getQualificationAwarded().containsKey("key")) {
                qualification = lfProg.getQualificationAwarded().get("key");
            }

            // Xá»­ lÃ½ studyLoad
            vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.StudyLoad studyLoad = null;
            if (lfProg.getStudyLoad() != null && lfProg.getStudyLoad().containsKey("key")) {
                try {
                    studyLoad = vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.StudyLoad.builder()
                            .studyLoadUnit("ects")
                            .value(Integer.parseInt(lfProg.getStudyLoad().get("key")))
                            .build();
                } catch (NumberFormatException e) {
                    log.warn("Cannot parse studyLoad value: {}", lfProg.getStudyLoad().get("key"));
                }
            }

            // Tạo otherCodes
            List<Code> otherCodes = new java.util.ArrayList<>();
            otherCodes.add(Code.builder().codeType("liferayId").code(String.valueOf(lfProg.getId())).build());
            if (lfProg.getKhoaDaoTao() != null && !lfProg.getKhoaDaoTao().isEmpty()) {
                otherCodes.add(Code.builder().codeType("cohort").code(lfProg.getKhoaDaoTao()).build());
            }
            
            // === Bổ sung các trường từ Liferay API ===
            
            // modeOfStudy - từ modeOfStudyType array, lấy key đầu tiên
            String modeOfStudy = null;
            if (lfProg.getModeOfStudyType() != null && !lfProg.getModeOfStudyType().isEmpty()) {
                java.util.Map<String, String> firstMode = lfProg.getModeOfStudyType().get(0);
                if (firstMode != null && firstMode.containsKey("key")) {
                    modeOfStudy = firstMode.get("key");
                }
            }
            
            // modeOfDelivery - từ array, lấy tất cả keys
            java.util.List<String> modeOfDelivery = null;
            if (lfProg.getModeOfDelivery() != null && !lfProg.getModeOfDelivery().isEmpty()) {
                modeOfDelivery = lfProg.getModeOfDelivery().stream()
                        .filter(m -> m.containsKey("key"))
                        .map(m -> m.get("key"))
                        .toList();
            }
            
            // firstStartDate - từ frisrtStartDate (typo trong Liferay)
            String firstStartDate = lfProg.getFrisrtStartDate();
            
            // levelOfQualification - từ picklist
            String levelOfQualification = null;
            if (lfProg.getLevelOfQualification() != null && lfProg.getLevelOfQualification().containsKey("key")) {
                levelOfQualification = lfProg.getLevelOfQualification().get("key");
            }
            
            // level - từ picklist
            String level = null;
            if (lfProg.getLevel() != null && lfProg.getLevel().containsKey("key")) {
                level = lfProg.getLevel().get("key");
            }
            
            // sector - từ picklist
            String sector = null;
            if (lfProg.getSector() != null && lfProg.getSector().containsKey("key")) {
                sector = lfProg.getSector().get("key");
            }
            
            // fieldsOfStudy - từ text field
            String fieldsOfStudy = lfProg.getFieldsOfStudy();
            
            // enrollment - từ text field
            java.util.List<LocalizedString> enrollment = null;
            if (lfProg.getEnrollment() != null && !lfProg.getEnrollment().isEmpty()) {
                enrollment = Collections.singletonList(
                        LocalizedString.builder()
                                .language("vi-VN")
                                .value(lfProg.getEnrollment())
                                .build()
                );
            }
            
            // resources - từ text field
            java.util.List<String> resources = null;
            if (lfProg.getResources() != null && !lfProg.getResources().isEmpty()) {
                resources = Collections.singletonList(lfProg.getResources());
            }
            
            // learningOutcomes - từ text field
            java.util.List<java.util.List<LocalizedString>> learningOutcomes = null;
            if (lfProg.getLearningOutcomes() != null && !lfProg.getLearningOutcomes().isEmpty()) {
                learningOutcomes = Collections.singletonList(
                        Collections.singletonList(
                                LocalizedString.builder()
                                        .language("vi-VN")
                                        .value(lfProg.getLearningOutcomes())
                                        .build()
                        )
                );
            }
            
            // assessment - từ text field
            java.util.List<LocalizedString> assessment = null;
            if (lfProg.getAssessment() != null && !lfProg.getAssessment().isEmpty()) {
                assessment = Collections.singletonList(
                        LocalizedString.builder()
                                .language("vi-VN")
                                .value(lfProg.getAssessment())
                                .build()
                );
            }
            
            // admissionRequirements - từ text field
            java.util.List<LocalizedString> admissionRequirements = null;
            if (lfProg.getAdmissionRequirements() != null && !lfProg.getAdmissionRequirements().isEmpty()) {
                admissionRequirements = Collections.singletonList(
                        LocalizedString.builder()
                                .language("vi-VN")
                                .value(lfProg.getAdmissionRequirements())
                                .build()
                );
            }
            
            // qualificationRequirements - từ text field
            java.util.List<LocalizedString> qualificationRequirements = null;
            if (lfProg.getQualificationRequirements() != null && !lfProg.getQualificationRequirements().isEmpty()) {
                qualificationRequirements = Collections.singletonList(
                        LocalizedString.builder()
                                .language("vi-VN")
                                .value(lfProg.getQualificationRequirements())
                                .build()
                );
            }
            
            // link - từ text field
            String link = lfProg.getLink();
            
            // parent và children - từ ERC fields
            String parent = lfProg.getParentProgramERC();
            java.util.List<String> children = null;
            if (lfProg.getChildrenProgramERC() != null && !lfProg.getChildrenProgramERC().isEmpty()) {
                children = Collections.singletonList(lfProg.getChildrenProgramERC());
            }

            return vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIProgram.builder()
                    .programId(lfProg.getExternalReferenceCode())
                    .primaryCode(primaryCode)
                    .programType(progType)
                    .name(names)
                    .abbreviation(lfProg.getProgramID())
                    .description(descriptions)
                    .teachingLanguage(lfProg.getTeachingLanguage())
                    .studyLoad(studyLoad)
                    .qualificationAwarded(qualification)
                    .modeOfStudy(modeOfStudy)
                    .modeOfDelivery(modeOfDelivery)
                    .duration(lfProg.getDuration())
                    .firstStartDate(firstStartDate)
                    .levelOfQualification(levelOfQualification)
                    .level(level)
                    .sector(sector)
                    .fieldsOfStudy(fieldsOfStudy)
                    .enrollment(enrollment)
                    .resources(resources)
                    .learningOutcomes(learningOutcomes)
                    .assessment(assessment)
                    .admissionRequirements(admissionRequirements)
                    .qualificationRequirements(qualificationRequirements)
                    .link(link)
                    .educationSpecification(lfProg.getR_programs_c_educationSpecificationERC())
                    .otherCodes(otherCodes)
                    .addresses(addresses)
                    .parent(parent)
                    .children(children)
                    .organization(organizationERC)
                    .consumers(Collections.emptyList())
                    .ext(new HashMap<>())
                    .validFrom(lfProg.getValidFrom())
                    .validTo(lfProg.getValidTo())
                    .build();
        });
    }

    /**
     * XÃ¢y dá»±ng program response OOAPI hoÃ n chá»‰nh
     */
    private vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIProgramResponse buildProgramResponse(
            vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayProgramResponse lf, 
            List<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIProgram> items) {
        int currentPage = (lf.getPage() != null) ? lf.getPage() : 1;
        int lastPage = (lf.getLastPage() != null) ? lf.getLastPage() : 1;

        return vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIProgramResponse.builder()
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
     * XÃ¢y dá»±ng program response OOAPI rá»—ng
     */
    private vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIProgramResponse buildEmptyProgramResponse() {
        return vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIProgramResponse.builder()
                .pageSize(0)
                .pageNumber(1)
                .totalPages(1)
                .hasNextPage(false)
                .hasPreviousPage(false)
                .items(Collections.emptyList())
                .ext(new HashMap<>())
                .build();
    }

    // ==================== COURSES TRANSFORMATION ====================

    /**
     * Transform Courses tá»« Liferay sang OOAPI format
     */
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPICourseResponse> transformCoursesToOOAPI(
            String organizationERC,
            Integer pageSize,
            Integer pageNumber,
            String consumer,
            String q,
            String teachingLanguage,
            String modeOfDelivery,
            String level,
            String sort) {
        log.info("ðŸš€ Starting Courses transformation to OOAPI for org: {} with filters", organizationERC);
        
        return liferayService.getCoursesForOrganization(
                organizationERC, pageSize, pageNumber, consumer, q, 
                teachingLanguage, modeOfDelivery, level, sort)
                .flatMap(liferayResp -> {
                    if (liferayResp == null || liferayResp.getItems() == null || liferayResp.getItems().isEmpty()) {
                        log.warn("âš ï¸ No courses received from Liferay for org: {}", organizationERC);
                        return Mono.just(buildEmptyCourseResponse());
                    }

                    log.info("ðŸ“¦ Received {} course items from Liferay. Processing...", liferayResp.getItems().size());

                    // DÃ¹ng Flux Ä‘á»ƒ xá»­ lÃ½ báº¥t Ä‘á»“ng bá»™ tá»«ng item
                    return Flux.fromIterable(liferayResp.getItems())
                            .flatMap(lfCourse -> transformSingleCourse(lfCourse, organizationERC))
                            .collectList()
                            .map(ooapiCourses -> {
                                log.info("âœ… Successfully transformed {} course items.", ooapiCourses.size());
                                return buildCourseResponse(liferayResp, ooapiCourses);
                            });
                })
                .onErrorResume(e -> {
                    log.error("âŒ Error during courses transformation for org {}", organizationERC, e);
                    return Mono.just(buildEmptyCourseResponse());
                });
    }

    /**
     * Chuyá»ƒn Ä‘á»•i má»™t LiferayCourse thÃ nh OOAPICourse
     */
    private Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPICourse> transformSingleCourse(
            vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayCourse lfCourse, 
            String organizationERC) {
        log.debug("Transforming course: '{}' (ID: {})", lfCourse.getCourseID(), lfCourse.getId());

        Long courseId = lfCourse.getId();
        Long orgId = lfCourse.getR_courses_c_organizationId();

        // Láº¥y Ä‘á»‹a chá»‰ cá»§a organization Ä‘á»ƒ gáº¯n vÃ o course
        Mono<List<OOAPIAddress>> addressesMono;
        if (orgId != null && orgId > 0) {
            addressesMono = liferayService.getAddressesForOrganization(orgId)
                    .flatMap(addressResponse -> {
                        if (addressResponse.getItems() == null || addressResponse.getItems().isEmpty()) {
                            return Mono.just(Collections.<OOAPIAddress>emptyList());
                        }
                        return Flux.fromIterable(addressResponse.getItems())
                                .flatMap(this::transformSingleAddress)
                                .collectList();
                    });
        } else {
            addressesMono = Mono.just(Collections.emptyList());
        }

        // Láº¥y programs cá»§a course
        Mono<List<String>> programsMono;
        if (courseId != null && courseId > 0) {
            programsMono = liferayService.getProgramsForCourse(courseId)
                    .map(programResponse -> {
                        if (programResponse.getItems() == null || programResponse.getItems().isEmpty()) {
                            return Collections.<String>emptyList();
                        }
                        return programResponse.getItems().stream()
                                .map(vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayProgram::getExternalReferenceCode)
                                .filter(erc -> erc != null && !erc.isEmpty())
                                .toList();
                    });
        } else {
            programsMono = Mono.just(Collections.emptyList());
        }

        // Láº¥y coordinators cá»§a course
        Mono<List<String>> coordinatorsMono;
        if (courseId != null && courseId > 0) {
            coordinatorsMono = liferayService.getCoordinatorsForCourse(courseId)
                    .map(personResponse -> {
                        if (personResponse.getItems() == null || personResponse.getItems().isEmpty()) {
                            return Collections.<String>emptyList();
                        }
                        return personResponse.getItems().stream()
                                .map(vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayPerson::getExternalReferenceCode)
                                .filter(erc -> erc != null && !erc.isEmpty())
                                .toList();
                    });
        } else {
            coordinatorsMono = Mono.just(Collections.emptyList());
        }

        // Káº¿t há»£p táº¥t cáº£ cÃ¡c Mono
        return Mono.zip(addressesMono, programsMono, coordinatorsMono)
                .map(tuple -> {
                    List<OOAPIAddress> addresses = tuple.getT1();
                    List<String> programs = tuple.getT2();
                    List<String> coordinators = tuple.getT3();
            // Táº¡o primaryCode
            PrimaryCode primaryCode = PrimaryCode.builder()
                    .codeType("identifier")
                    .code(lfCourse.getCourseID())
                    .build();

            // Táº¡o tÃªn course
            List<LocalizedString> names = Collections.singletonList(
                    LocalizedString.builder()
                            .language("vi-VN")
                            .value(lfCourse.getName())
                            .build()
            );

            // Táº¡o mÃ´ táº£
            List<LocalizedString> descriptions = lfCourse.getDescription() != null && !lfCourse.getDescription().isEmpty()
                    ? Collections.singletonList(
                            LocalizedString.builder()
                                    .language("vi-VN")
                                    .value(lfCourse.getDescription())
                                    .build()
                    )
                    : Collections.emptyList();

            // Xá»­ lÃ½ studyLoad
            vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.StudyLoad studyLoad = null;
            if (lfCourse.getStudyLoad() != null && lfCourse.getStudyLoad().containsKey("key")) {
                try {
                    studyLoad = vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.StudyLoad.builder()
                            .studyLoadUnit("ects")
                            .value(Integer.parseInt(lfCourse.getStudyLoad().get("key")))
                            .build();
                } catch (NumberFormatException e) {
                    log.warn("Cannot parse studyLoad value: {}", lfCourse.getStudyLoad().get("key"));
                }
            }

            // Xá»­ lÃ½ modeOfDelivery
            List<String> modesOfDelivery = Collections.emptyList();
            if (lfCourse.getModesOfDelivery() != null && !lfCourse.getModesOfDelivery().isEmpty()) {
                modesOfDelivery = lfCourse.getModesOfDelivery().stream()
                        .map(mode -> mode.getOrDefault("key", ""))
                        .filter(key -> !key.isEmpty())
                        .toList();
            }

            // Xá»­ lÃ½ level
            String level = "bachelor";  // default
            if (lfCourse.getLevel() != null && lfCourse.getLevel().containsKey("key")) {
                level = lfCourse.getLevel().get("key");
            }

            // Xá»­ lÃ½ learningOutcomes
            List<List<LocalizedString>> learningOutcomes = null;
            if (lfCourse.getLearningOutcomes() != null && !lfCourse.getLearningOutcomes().isEmpty()) {
                learningOutcomes = Collections.singletonList(
                        Collections.singletonList(
                                LocalizedString.builder()
                                        .language("vi-VN")
                                        .value(lfCourse.getLearningOutcomes())
                                        .build()
                        )
                );
            }

            // Xá»­ lÃ½ admissionRequirements
            List<LocalizedString> admissionRequirements = null;
            if (lfCourse.getAdmissionRequiments() != null && !lfCourse.getAdmissionRequiments().isEmpty()) {
                admissionRequirements = Collections.singletonList(
                        LocalizedString.builder()
                                .language("vi-VN")
                                .value(lfCourse.getAdmissionRequiments())
                                .build()
                );
            }

            // Xá»­ lÃ½ qualificationRequirements
            List<LocalizedString> qualificationRequirements = null;
            if (lfCourse.getQualificationRequirements() != null && !lfCourse.getQualificationRequirements().isEmpty()) {
                qualificationRequirements = Collections.singletonList(
                        LocalizedString.builder()
                                .language("vi-VN")
                                .value(lfCourse.getQualificationRequirements())
                                .build()
                );
            }

            // Xá»­ lÃ½ enrollment
            List<LocalizedString> enrollment = null;
            if (lfCourse.getEnrollment() != null && !lfCourse.getEnrollment().isEmpty()) {
                enrollment = Collections.singletonList(
                        LocalizedString.builder()
                                .language("vi-VN")
                                .value(lfCourse.getEnrollment())
                                .build()
                );
            }

            // Xá»­ lÃ½ resources
            List<String> resources = null;
            if (lfCourse.getResources() != null && !lfCourse.getResources().isEmpty()) {
                resources = Collections.singletonList(lfCourse.getResources());
            }

            // Xá»­ lÃ½ assessment
            List<LocalizedString> assessment = null;
            if (lfCourse.getAssessment() != null && !lfCourse.getAssessment().isEmpty()) {
                assessment = Collections.singletonList(
                        LocalizedString.builder()
                                .language("vi-VN")
                                .value(lfCourse.getAssessment())
                                .build()
                );
            }

            // Táº¡o otherCodes
            List<Code> otherCodes = new java.util.ArrayList<>();
            otherCodes.add(Code.builder().codeType("liferayId").code(String.valueOf(lfCourse.getId())).build());
            if (lfCourse.getOtherCodes() != null && !lfCourse.getOtherCodes().isEmpty()) {
                otherCodes.add(Code.builder().codeType("other").code(lfCourse.getOtherCodes()).build());
            }

            return vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPICourse.builder()
                    .courseId(lfCourse.getExternalReferenceCode())
                    .primaryCode(primaryCode)
                    .name(names)
                    .abbreviation(lfCourse.getAbbreviation())
                    .studyLoad(studyLoad)
                    .modeOfDelivery(modesOfDelivery)
                    .duration(lfCourse.getDuration())
                    .firstStartDate(lfCourse.getFirstStartDate())
                    .description(descriptions)
                    .teachingLanguage(lfCourse.getTeachingLanguage())
                    .fieldsOfStudy(lfCourse.getFieldsOfStudy())
                    .learningOutcomes(learningOutcomes)
                    .admissionRequirements(admissionRequirements)
                    .qualificationRequirements(qualificationRequirements)
                    .level(level)
                    .enrollment(enrollment)
                    .resources(resources)
                    .assessment(assessment)
                    .link(lfCourse.getLink())
                    .educationSpecification(lfCourse.getR_course_c_educationSpecificationERC())
                    .addresses(addresses)
                    .otherCodes(otherCodes)
                    .consumers(Collections.emptyList())
                    .ext(new HashMap<>())
                    .programs(programs)
                    .coordinators(coordinators)
                    .organization(organizationERC)
                    .validFrom(lfCourse.getValidFrom())
                    .validTo(lfCourse.getValidTo())
                    .build();
                });
    }

    /**
     * XÃ¢y dá»±ng course response OOAPI hoÃ n chá»‰nh
     */
    private vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPICourseResponse buildCourseResponse(
            vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayCourseResponse lf, 
            List<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPICourse> items) {
        int currentPage = (lf.getPage() != null) ? lf.getPage() : 1;
        int lastPage = (lf.getLastPage() != null) ? lf.getLastPage() : 1;

        return vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPICourseResponse.builder()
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
     * XÃ¢y dá»±ng course response OOAPI rá»—ng
     */
    private vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPICourseResponse buildEmptyCourseResponse() {
        return vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPICourseResponse.builder()
                .pageSize(0)
                .pageNumber(1)
                .totalPages(1)
                .hasNextPage(false)
                .hasPreviousPage(false)
                .items(Collections.emptyList())
                .ext(new HashMap<>())
                .build();
    }

    // ==================== COMPONENTS TRANSFORMATION ====================

    /**
     * Transform Components tá»« Liferay sang OOAPI format
     */
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIComponentResponse> transformComponentsToOOAPI(
            String organizationERC,
            Integer pageSize,
            Integer pageNumber,
            String consumer,
            String q,
            String teachingLanguage,
            String componentType,
            String sort) {
        log.info("ðŸš€ Starting Components transformation to OOAPI for org: {} with filters", organizationERC);
        
        return liferayService.getComponentsForOrganization(
                organizationERC, pageSize, pageNumber, consumer, q, 
                teachingLanguage, componentType, sort)
                .flatMap(liferayResp -> {
                    if (liferayResp == null || liferayResp.getItems() == null || liferayResp.getItems().isEmpty()) {
                        log.warn("âš ï¸ No components received from Liferay for org: {}", organizationERC);
                        return Mono.just(buildEmptyComponentResponse());
                    }

                    log.info("ðŸ“¦ Received {} component items from Liferay. Processing...", liferayResp.getItems().size());

                    // DÃ¹ng Flux Ä‘á»ƒ xá»­ lÃ½ báº¥t Ä‘á»“ng bá»™ tá»«ng item
                    return Flux.fromIterable(liferayResp.getItems())
                            .flatMap(lfComponent -> transformSingleComponent(lfComponent, organizationERC))
                            .collectList()
                            .map(ooapiComponents -> {
                                log.info("âœ… Successfully transformed {} component items.", ooapiComponents.size());
                                return buildComponentResponse(liferayResp, ooapiComponents);
                            });
                })
                .onErrorResume(e -> {
                    log.error("âŒ Error during components transformation for org {}", organizationERC, e);
                    return Mono.just(buildEmptyComponentResponse());
                });
    }

    /**
     * Chuyá»ƒn Ä‘á»•i má»™t LiferayComponent thÃ nh OOAPIComponent
     */
    private Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIComponent> transformSingleComponent(
            vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayComponent lfComponent, 
            String organizationERC) {
        log.debug("Transforming component: '{}' (ID: {})", lfComponent.getComponentID(), lfComponent.getId());

        // Láº¥y Ä‘á»‹a chá»‰ cá»§a organization Ä‘á»ƒ gáº¯n vÃ o component
        Long orgId = lfComponent.getR_components_c_organizationId();
        Mono<List<OOAPIAddress>> addressesMono;
        
        if (orgId != null && orgId > 0) {
            addressesMono = liferayService.getAddressesForOrganization(orgId)
                    .flatMap(addressResponse -> {
                        if (addressResponse.getItems() == null || addressResponse.getItems().isEmpty()) {
                            return Mono.just(Collections.<OOAPIAddress>emptyList());
                        }
                        return Flux.fromIterable(addressResponse.getItems())
                                .flatMap(this::transformSingleAddress)
                                .collectList();
                    });
        } else {
            addressesMono = Mono.just(Collections.emptyList());
        }

        return addressesMono.map(addresses -> {
            // Táº¡o primaryCode vá»›i codeType lÃ  "componentCode"
            PrimaryCode primaryCode = PrimaryCode.builder()
                    .codeType("componentCode")
                    .code(lfComponent.getPrimaryCode() != null ? lfComponent.getPrimaryCode() : lfComponent.getComponentID())
                    .build();

            // Táº¡o tÃªn component
            List<LocalizedString> names = Collections.singletonList(
                    LocalizedString.builder()
                            .language("vi-VN")
                            .value(lfComponent.getName())
                            .build()
            );

            // Táº¡o mÃ´ táº£
            List<LocalizedString> descriptions = lfComponent.getDescription() != null && !lfComponent.getDescription().isEmpty()
                    ? Collections.singletonList(
                            LocalizedString.builder()
                                    .language("vi-VN")
                                    .value(lfComponent.getDescription())
                                    .build()
                    )
                    : Collections.emptyList();

            // Xá»­ lÃ½ componentType
            String compType = "lecture"; // default
            if (lfComponent.getComponentType() != null && lfComponent.getComponentType().containsKey("key")) {
                compType = lfComponent.getComponentType().get("key");
            }

            // Xá»­ lÃ½ modeOfDelivery
            List<String> modesOfDelivery = Collections.emptyList();
            if (lfComponent.getModesOfDelivery() != null && !lfComponent.getModesOfDelivery().isEmpty()) {
                modesOfDelivery = lfComponent.getModesOfDelivery().stream()
                        .map(mode -> mode.getOrDefault("key", ""))
                        .filter(key -> !key.isEmpty())
                        .toList();
            }

            // Xá»­ lÃ½ learningOutcomes
            List<List<LocalizedString>> learningOutcomes = null;
            if (lfComponent.getLearningOutcomes() != null && !lfComponent.getLearningOutcomes().isEmpty()) {
                learningOutcomes = Collections.singletonList(
                        Collections.singletonList(
                                LocalizedString.builder()
                                        .language("vi-VN")
                                        .value(lfComponent.getLearningOutcomes())
                                        .build()
                        )
                );
            }

            // Xá»­ lÃ½ enrollment
            List<LocalizedString> enrollment = null;
            if (lfComponent.getEnrollment() != null && !lfComponent.getEnrollment().isEmpty()) {
                enrollment = Collections.singletonList(
                        LocalizedString.builder()
                                .language("vi-VN")
                                .value(lfComponent.getEnrollment())
                                .build()
                );
            }

            // Xá»­ lÃ½ resources
            List<String> resources = null;
            if (lfComponent.getResources() != null && !lfComponent.getResources().isEmpty()) {
                resources = Collections.singletonList(lfComponent.getResources());
            }

            // Xá»­ lÃ½ assessment
            List<LocalizedString> assessment = null;
            if (lfComponent.getAssessment() != null && !lfComponent.getAssessment().isEmpty()) {
                assessment = Collections.singletonList(
                        LocalizedString.builder()
                                .language("vi-VN")
                                .value(lfComponent.getAssessment())
                                .build()
                );
            }

            // Táº¡o otherCodes vá»›i codeType lÃ  "componentCode"
            List<Code> otherCodes = new java.util.ArrayList<>();
            otherCodes.add(Code.builder().codeType("liferayId").code(String.valueOf(lfComponent.getId())).build());
            if (lfComponent.getOtherCodes() != null && !lfComponent.getOtherCodes().isEmpty()) {
                otherCodes.add(Code.builder()
                        .codeType("componentCode")
                        .code(lfComponent.getOtherCodes())
                        .build());
            }

            return vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIComponent.builder()
                    .componentId(lfComponent.getExternalReferenceCode())
                    .primaryCode(primaryCode)
                    .componentType(compType)
                    .name(names)
                    .abbreviation(lfComponent.getAbbreviation())
                    .modeOfDelivery(modesOfDelivery)
                    .duration(lfComponent.getDuration())
                    .description(descriptions)
                    .teachingLanguage(lfComponent.getTeachingLanguage())
                    .learningOutcomes(learningOutcomes)
                    .enrollment(enrollment)
                    .resources(resources)
                    .assessment(assessment)
                    .addresses(addresses)
                    .otherCodes(otherCodes)
                    .course(lfComponent.getR_componentes_c_courseERC())
                    .organization(organizationERC)
                    .consumers(Collections.emptyList())
                    .ext(new HashMap<>())
                    .build();
        });
    }

    /**
     * XÃ¢y dá»±ng component response OOAPI hoÃ n chá»‰nh
     */
    private vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIComponentResponse buildComponentResponse(
            vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayComponentResponse lf, 
            List<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIComponent> items) {
        int currentPage = (lf.getPage() != null) ? lf.getPage() : 1;
        int lastPage = (lf.getLastPage() != null) ? lf.getLastPage() : 1;

        return vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIComponentResponse.builder()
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
     * XÃ¢y dá»±ng component response OOAPI rá»—ng
     */
    private vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIComponentResponse buildEmptyComponentResponse() {
        return vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIComponentResponse.builder()
                .pageSize(0)
                .pageNumber(1)
                .totalPages(1)
                .hasNextPage(false)
                .hasPreviousPage(false)
                .items(Collections.emptyList())
                .ext(new HashMap<>())
                .build();
    }

    /**
     * Chuyá»ƒn Ä‘á»•i offerings tá»« Liferay sang OOAPI
     */
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIOfferingResponse> transformOfferingsToOOAPI(
            String organizationId,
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
        log.info("ðŸš€ Starting Offerings transformation to OOAPI for organization: {}", organizationId);

        return liferayService.getOfferingsForOrganization(organizationId, pageSize, pageNumber, 
                        consumer, q, teachingLanguage, offeringType, resultExpected, since, until, sort)
                .flatMap(liferayResp -> {
                    if (liferayResp == null || liferayResp.getItems() == null || liferayResp.getItems().isEmpty()) {
                        log.warn("âš ï¸ No offerings received from Liferay for organization: {}", organizationId);
                        return Mono.just(buildEmptyOfferingResponse());
                    }

                    log.info("ðŸ“¦ Received {} offering items from Liferay. Processing...", liferayResp.getItems().size());

                    // Filter client-side náº¿u Liferay API khÃ´ng filter Ä‘Æ°á»£c
                    Flux<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayOffering> offeringsFlux = Flux.fromIterable(liferayResp.getItems());
                    
                    // Log cÃ¡c offering types nháº­n Ä‘Æ°á»£c
                    liferayResp.getItems().forEach(offering -> {
                        String type = offering.getOfferingType() != null && offering.getOfferingType().containsKey("key") 
                                ? offering.getOfferingType().get("key") : "null";
                        log.info("ðŸ“‹ Offering {} has type: {}", offering.getOfferingID(), type);
                    });
                    
                    // Apply offeringType filter if specified
                    if (offeringType != null && !offeringType.trim().isEmpty()) {
                        final String filterType = offeringType.trim();
                        log.info("ðŸ” Applying client-side filter for offeringType: {}", filterType);
                        offeringsFlux = offeringsFlux.filter(offering -> {
                            if (offering.getOfferingType() != null && offering.getOfferingType().containsKey("key")) {
                                String type = offering.getOfferingType().get("key");
                                boolean matches = filterType.equalsIgnoreCase(type);
                                if (!matches) {
                                    log.debug("Filtering out offering {} with type {} (looking for {})", 
                                            offering.getOfferingID(), type, filterType);
                                } else {
                                    log.debug("Keeping offering {} with type {}", offering.getOfferingID(), type);
                                }
                                return matches;
                            }
                            log.debug("Filtering out offering {} - no offeringType key found", offering.getOfferingID());
                            return false;
                        });
                    }

                    // Xá»­ lÃ½ báº¥t Ä‘á»“ng bá»™ tá»«ng offering
                    return offeringsFlux
                            .flatMap(offering -> transformSingleOffering(offering, organizationId))
                            .collectList()
                            .map(ooapiItems -> {
                                log.info("âœ… Successfully transformed {} offering items (after filtering).", ooapiItems.size());
                                return buildOfferingResponse(liferayResp, ooapiItems);
                            });
                });
    }

    /**
     * Chuyá»ƒn Ä‘á»•i má»™t LiferayOffering thÃ nh OOAPIOffering
     * Sá»­ dá»¥ng trá»±c tiáº¿p dá»¯ liá»‡u tá»« danh sÃ¡ch offerings (Ä‘Ã£ Ä‘áº§y Ä‘á»§)
     */
    private Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIOffering> transformSingleOffering(
            vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayOffering lfOffering, String organizationId) {
        log.debug("Transforming offering: '{}' (ID: {})", lfOffering.getName(), lfOffering.getOfferingID());

        // Transform offeringType tá»« map sang string
        String offeringTypeStr = null;
        if (lfOffering.getOfferingType() != null && lfOffering.getOfferingType().containsKey("key")) {
            offeringTypeStr = lfOffering.getOfferingType().get("key");
        }

        // Fetch cÃ¡c dá»¯ liá»‡u bá»• sung
        Mono<List<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIAddress>> addressesMono = 
                fetchAddressesForOrganization(lfOffering.getR_offerings_c_organizationId());
                        
        Mono<List<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPICost>> priceInfoMono = 
                fetchPriceInformationForOffering(lfOffering.getId());

        // Room cho component offering - sá»­ dá»¥ng Optional Ä‘á»ƒ handle null
        Mono<Optional<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIRoom>> roomMono;
        if ("component".equals(offeringTypeStr) && lfOffering.getR_componentOffering_c_componentOfferingId() != null) {
            roomMono = fetchRoomForComponentOffering(lfOffering.getR_componentOffering_c_componentOfferingId())
                    .map(Optional::of)
                    .defaultIfEmpty(Optional.empty());
        } else {
            roomMono = Mono.just(Optional.empty());
        }

        final String finalOfferingType = offeringTypeStr;
        
        return Mono.zip(addressesMono, priceInfoMono, roomMono)
                .map(tuple -> {
                    List<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIAddress> addresses = tuple.getT1();
                    List<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPICost> priceInformation = tuple.getT2();
                    vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIRoom room = tuple.getT3().orElse(null);

                                // Transform modeOfDelivery tá»« map sang array of strings
                                List<String> modeOfDeliveryList = Collections.emptyList();
                                if (lfOffering.getModeOfDelivery() != null && lfOffering.getModeOfDelivery().containsKey("key")) {
                                    modeOfDeliveryList = List.of(lfOffering.getModeOfDelivery().get("key"));
                                }

                                // Transform resultValueType tá»« array of maps sang string
                                String resultValueTypeStr = null;
                                if (lfOffering.getResultValueType() != null && !lfOffering.getResultValueType().isEmpty()) {
                                    resultValueTypeStr = lfOffering.getResultValueType().stream()
                                            .filter(map -> map.containsKey("key"))
                                            .map(map -> map.get("key"))
                                            .findFirst()
                                            .orElse(null);
                                }

                                // primaryCode
                                vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.PrimaryCode primaryCode = 
                                        vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.PrimaryCode.builder()
                                                .codeType("offeringCode")
                                                .code(lfOffering.getPrimaryCode() != null ? lfOffering.getPrimaryCode() : lfOffering.getOfferingID())
                                                .build();

                                // LocalizedString arrays
                                List<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.LocalizedString> names = 
                                        lfOffering.getName() != null ? 
                                        List.of(vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.LocalizedString.builder()
                                                .language("vi-VN")
                                                .value(lfOffering.getName())
                                                .build()) : Collections.emptyList();

                                List<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.LocalizedString> descriptions = 
                                        lfOffering.getDescription() != null ? 
                                        List.of(vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.LocalizedString.builder()
                                                .language("vi-VN")
                                                .value(lfOffering.getDescription())
                                                .build()) : Collections.emptyList();

                                // Enrollment values
                                Integer maxStudents = lfOffering.getMaxNumberStudents();
                                Integer minStudents = lfOffering.getMinNumberStudents();
                                Integer enrolledStudents = lfOffering.getEnrolledNumberStudents();
                                Integer pendingStudents = lfOffering.getPendingNumberStudents();

                                // resultExpected
                                Boolean resultExpected = lfOffering.getResultExpected() != null && lfOffering.getResultExpected();

                                // Build OOAPIOffering vá»›i cÃ¡c trÆ°á»ng phá»¥ thuá»™c vÃ o offeringType
                                vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIOffering.OOAPIOfferingBuilder builder = 
                                        vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIOffering.builder()
                                        .offeringId(lfOffering.getOfferingID())
                                        .primaryCode(primaryCode)
                                        .offeringType(finalOfferingType)
                                        .academicSession(lfOffering.getR_academicSessionOffering_c_academicSessionERC())
                                        .name(names)
                                        .abbreviation(lfOffering.getAbbreviation())
                                        .description(descriptions)
                                        .teachingLanguage(lfOffering.getTeachingLanguage())
                                        .modeOfDelivery(modeOfDeliveryList)
                                        .maxNumberStudents(maxStudents)
                                        .minNumberStudents(minStudents)
                                        .enrolledNumberStudents(enrolledStudents)
                                        .pendingNumberStudents(pendingStudents)
                                        .resultExpected(resultExpected)
                                        .resultValueType(resultValueTypeStr)
                                        .startDate(lfOffering.getStartDate())
                                        .endDate(lfOffering.getEndDate())
                                        .enrollStartDate(lfOffering.getEnrollStartDate())
                                        .enrollEndDate(lfOffering.getEnrollEndDate())
                                        .flexibleEntryPeriodStart(lfOffering.getFlexibleEntryPeriodStart())
                                        .flexibleEntryPeriodEnd(lfOffering.getFlexibleEntryPeriodEnd())
                                        .addresses(addresses)
                                        .priceInformation(priceInformation)
                                        .organization(lfOffering.getR_offerings_c_organizationERC())
                                        .consumers(Collections.emptyList())
                                        .ext(new HashMap<>());

                                // ThÃªm cÃ¡c trÆ°á»ng dá»±a vÃ o offeringType
                                if ("program".equals(finalOfferingType)) {
                                    // offeringType=program: chá»‰ cÃ³ program vÃ  organization (tá»« priceInformation trá»Ÿ xuá»‘ng)
                                    builder.program(lfOffering.getR_programOff_c_programOfferingERC());
                                } else if ("course".equals(finalOfferingType)) {
                                    // offeringType=course: chá»‰ cÃ³ course, programOffering vÃ  organization (tá»« priceInformation trá»Ÿ xuá»‘ng)
                                    builder.course(lfOffering.getR_offering_c_courseOfferingERC())
                                           .programOffering(lfOffering.getR_programOff_c_programOfferingERC());
                                } else if ("component".equals(finalOfferingType)) {
                                    // offeringType=component: cÃ³ room, component, courseOffering vÃ  organization (tá»« priceInformation trá»Ÿ xuá»‘ng)
                                    builder.room(room)
                                           .component(lfOffering.getR_componentOffering_c_componentOfferingERC())
                                           .courseOffering(lfOffering.getR_offering_c_courseOfferingERC());
                                }

                                return builder.build();
                            });
    }

    /**
     * Fetch addresses cho organization
     */
    private Mono<List<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIAddress>> fetchAddressesForOrganization(Long organizationId) {
        if (organizationId == null || organizationId <= 0) {
            log.warn("âš ï¸ Invalid organizationId provided: {}. Skipping address fetch.", organizationId);
            return Mono.just(Collections.emptyList());
        }
        
        log.debug("Fetching addresses for organization ID: {}", organizationId);
        return liferayService.getAddressesForOrganization(organizationId)
                .flatMap(addressResponse -> {
                    if (addressResponse.getItems() == null || addressResponse.getItems().isEmpty()) {
                        log.debug("No addresses found for organization ID {}", organizationId);
                        return Mono.just(Collections.<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIAddress>emptyList());
                    }
                    return Flux.fromIterable(addressResponse.getItems())
                            .flatMap(this::transformSingleAddress)
                            .collectList();
                })
                .onErrorResume(e -> {
                    log.warn("Failed to fetch addresses for organization {}: {}", organizationId, e.getMessage());
                    return Mono.just(Collections.emptyList());
                });
    }

    /**
     * Fetch price information cho offering
     */
    private Mono<List<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPICost>> fetchPriceInformationForOffering(Long offeringId) {
        if (offeringId == null || offeringId <= 0) {
            return Mono.just(Collections.emptyList());
        }

        return liferayService.getPriceInformationForOffering(offeringId)
                .map(costResponse -> {
                    if (costResponse.getItems() == null || costResponse.getItems().isEmpty()) {
                        return Collections.<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPICost>emptyList();
                    }

                    return costResponse.getItems().stream()
                            .map(this::transformSingleCost)
                            .toList();
                })
                .onErrorResume(e -> {
                    log.warn("Failed to fetch price information for offering {}: {}", offeringId, e.getMessage());
                    return Mono.just(Collections.emptyList());
                });
    }

    /**
     * Fetch room cho component offering
     */
    private Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIRoom> fetchRoomForComponentOffering(Long componentOfferingId) {
        if (componentOfferingId == null || componentOfferingId <= 0) {
            return Mono.empty();
        }

        return liferayService.getRoomsForComponentOffering(componentOfferingId)
                .flatMap(roomResponse -> {
                    if (roomResponse.getItems() == null || roomResponse.getItems().isEmpty()) {
                        return Mono.empty();
                    }
                    
                    // Láº¥y room Ä‘áº§u tiÃªn
                    vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayRoom lfRoom = roomResponse.getItems().get(0);
                    
                    // Fetch geolocation náº¿u cÃ³
                    if (lfRoom.getGeolocationId() != null && lfRoom.getGeolocationId() > 0) {
                        return liferayService.getGeolocationById(lfRoom.getGeolocationId())
                                .map(lfGeo -> transformRoom(lfRoom, lfGeo))
                                .switchIfEmpty(Mono.fromSupplier(() -> transformRoom(lfRoom, null)));
                    } else {
                        return Mono.fromSupplier(() -> transformRoom(lfRoom, null));
                    }
                })
                .onErrorResume(e -> {
                    log.warn("Failed to fetch room for component offering {}: {}", componentOfferingId, e.getMessage());
                    return Mono.empty();
                });
    }

    /**
     * Transform LiferayRoom sang OOAPIRoom
     */
    private vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIRoom transformRoom(
            vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayRoom lfRoom, 
            vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayGeolocation lfGeo) {
        
        if (lfRoom == null) {
            return null;
        }

        // Transform roomType
        String roomTypeStr = null;
        if (lfRoom.getRoomType() != null && lfRoom.getRoomType().containsKey("key")) {
            roomTypeStr = lfRoom.getRoomType().get("key");
        }

        // primaryCode
        vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.PrimaryCode primaryCode = 
                vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.PrimaryCode.builder()
                        .codeType("roomCode")
                        .code(lfRoom.getPrimaryCode() != null ? lfRoom.getPrimaryCode() : lfRoom.getRoomID())
                        .build();

        // name
        List<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.LocalizedString> names = 
                lfRoom.getName() != null ? 
                List.of(vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.LocalizedString.builder()
                        .language("vi-VN")
                        .value(lfRoom.getName())
                        .build()) : Collections.emptyList();

        // description
        List<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.LocalizedString> descriptions = 
                lfRoom.getDescription() != null && !lfRoom.getDescription().isEmpty() ? 
                List.of(vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.LocalizedString.builder()
                        .language("vi-VN")
                        .value(lfRoom.getDescription())
                        .build()) : Collections.emptyList();

        // geolocation
        vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.Geolocation geolocation = null;
        if (lfGeo != null && lfGeo.getLatitude() != null && lfGeo.getLongitude() != null) {
            geolocation = vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.Geolocation.builder()
                    .latitude(lfGeo.getLatitude())
                    .longitude(lfGeo.getLongitude())
                    .build();
        }

        // otherCodes
        List<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.Code> otherCodes = Collections.emptyList();
        if (lfRoom.getOtherCodes() != null && !lfRoom.getOtherCodes().isEmpty()) {
            otherCodes = List.of(vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.Code.builder()
                    .codeType("roomCode")
                    .code(lfRoom.getOtherCodes())
                    .build());
        }

        return vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIRoom.builder()
                .roomId(lfRoom.getRoomID())
                .primaryCode(primaryCode)
                .roomType(roomTypeStr)
                .name(names)
                .abbreviation(lfRoom.getAbbreviation())
                .description(descriptions)
                .totalSeats(lfRoom.getTotalSeats())
                .availableSeats(lfRoom.getAvailableSeats())
                .floor(lfRoom.getFloor())
                .wing(lfRoom.getWing())
                .geolocation(geolocation)
                .otherCodes(otherCodes)
                .building(lfRoom.getBuildingERC())
                .consumers(Collections.emptyList())
                .ext(new HashMap<>())
                .build();
    }

    /**
     * Transform má»™t LiferayCost sang OOAPICost
     */
    private vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPICost transformSingleCost(
            vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayCost lfCost) {
        
        // costType tá»« map sang string
        String costTypeStr = null;
        if (lfCost.getCostType() != null && lfCost.getCostType().containsKey("key")) {
            costTypeStr = lfCost.getCostType().get("key");
        }

        // displayAmount tá»« string sang LocalizedString array
        List<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.LocalizedString> displayAmount = 
                lfCost.getDisplayAmount() != null ?
                List.of(vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.LocalizedString.builder()
                        .language("vi-VN")
                        .value(lfCost.getDisplayAmount())
                        .build()) : Collections.emptyList();

        return vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPICost.builder()
                .costType(costTypeStr)
                .amount(lfCost.getAmounts())
                .vatAmount(lfCost.getVatAmount())
                .amountWithoutVat(lfCost.getAmountWithoutVat())
                .currency(lfCost.getCurrency())
                .displayAmount(displayAmount)
                .ext(new HashMap<>())
                .build();
    }

    /**
     * XÃ¢y dá»±ng offering response OOAPI hoÃ n chá»‰nh
     */
    private vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIOfferingResponse buildOfferingResponse(
            vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayOfferingResponse lf,
            List<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIOffering> items) {
        int currentPage = (lf.getPage() != null) ? lf.getPage() : 1;
        int lastPage = (lf.getLastPage() != null) ? lf.getLastPage() : 1;

        return vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIOfferingResponse.builder()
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
     * XÃ¢y dá»±ng offering response OOAPI rá»—ng
     */
    private vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIOfferingResponse buildEmptyOfferingResponse() {
        return vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIOfferingResponse.builder()
                .pageSize(0)
                .pageNumber(1)
                .totalPages(1)
                .hasNextPage(false)
                .hasPreviousPage(false)
                .items(Collections.emptyList())
                .ext(new HashMap<>())
                .build();
    }

    /**
     * Chuyá»ƒn Ä‘á»•i groups tá»« Liferay sang OOAPI
     */
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIGroupResponse> transformGroupsToOOAPI(
            String organizationId,
            Integer pageSize,
            Integer pageNumber,
            String consumer,
            String q,
            String groupType,
            String sort) {
        log.info("ðŸš€ Starting Groups transformation to OOAPI for organization: {}", organizationId);

        return liferayService.getGroupsForOrganization(organizationId, pageSize, pageNumber, 
                        consumer, q, groupType, sort)
                .flatMap(liferayResp -> {
                    if (liferayResp == null || liferayResp.getItems() == null || liferayResp.getItems().isEmpty()) {
                        log.warn("âš ï¸ No groups received from Liferay for organization: {}", organizationId);
                        return Mono.just(buildEmptyGroupResponse());
                    }

                    log.info("ðŸ“¦ Received {} group items from Liferay. Processing...", liferayResp.getItems().size());

                    // Xá»­ lÃ½ báº¥t Ä‘á»“ng bá»™ tá»«ng group
                    return Flux.fromIterable(liferayResp.getItems())
                            .map(this::transformSingleGroup)
                            .collectList()
                            .map(ooapiItems -> {
                                log.info("âœ… Successfully transformed {} group items.", ooapiItems.size());
                                return buildGroupResponse(liferayResp, ooapiItems);
                            });
                });
    }

    /**
     * Chuyá»ƒn Ä‘á»•i má»™t LiferayGroup thÃ nh OOAPIGroup
     */
    private vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIGroup transformSingleGroup(
            vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayGroup lfGroup) {
        log.debug("Transforming group: '{}' (ID: {})", lfGroup.getName(), lfGroup.getGroupsID());

        // Transform groupType tá»« map sang string
        String groupTypeStr = null;
        if (lfGroup.getGroupType() != null && lfGroup.getGroupType().containsKey("key")) {
            groupTypeStr = lfGroup.getGroupType().get("key");
        }

        // primaryCode
        vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.PrimaryCode primaryCode = 
                vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.PrimaryCode.builder()
                        .codeType("groupCode")
                        .code(lfGroup.getPrimaryCode() != null ? lfGroup.getPrimaryCode() : lfGroup.getGroupsID())
                        .build();

        // LocalizedString arrays
        List<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.LocalizedString> names = 
                lfGroup.getName() != null ? 
                List.of(vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.LocalizedString.builder()
                        .language("vi-VN")
                        .value(lfGroup.getName())
                        .build()) : Collections.emptyList();

        List<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.LocalizedString> descriptions = 
                lfGroup.getDescription() != null ? 
                List.of(vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.LocalizedString.builder()
                        .language("vi-VN")
                        .value(lfGroup.getDescription())
                        .build()) : Collections.emptyList();

        // otherCodes
        List<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.Code> otherCodes = Collections.emptyList();
        if (lfGroup.getOtherCodes() != null && !lfGroup.getOtherCodes().trim().isEmpty()) {
            otherCodes = List.of(vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.Code.builder()
                    .codeType("groupCode")
                    .code(lfGroup.getOtherCodes())
                    .build());
        }

        // Build OOAPIGroup
        return vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIGroup.builder()
                .groupId(lfGroup.getGroupsID())
                .primaryCode(primaryCode)
                .groupType(groupTypeStr)
                .name(names)
                .description(descriptions)
                .startDate(lfGroup.getStartDate())
                .endDate(lfGroup.getEndDate())
                .personCount(lfGroup.getPersonCount())
                .otherCodes(otherCodes)
                .organization(lfGroup.getR_organizationHasGroup_c_organizationERC())
                .consumers(Collections.emptyList())
                .ext(new HashMap<>())
                .build();
    }

    /**
     * XÃ¢y dá»±ng group response OOAPI hoÃ n chá»‰nh
     */
    private vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIGroupResponse buildGroupResponse(
            vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayGroupResponse lf,
            List<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIGroup> items) {
        int currentPage = (lf.getPage() != null) ? lf.getPage() : 1;
        int lastPage = (lf.getLastPage() != null) ? lf.getLastPage() : 1;

        return vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIGroupResponse.builder()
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
     * XÃ¢y dá»±ng group response OOAPI rá»—ng
     */
    private vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIGroupResponse buildEmptyGroupResponse() {
        return vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIGroupResponse.builder()
                .pageSize(0)
                .pageNumber(1)
                .totalPages(1)
                .hasNextPage(false)
                .hasPreviousPage(false)
                .items(Collections.emptyList())
                .ext(new HashMap<>())
                .build();
    }

    /**
     * Chuyá»ƒn Ä‘á»•i education specifications tá»« Liferay sang OOAPI
     */
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIEducationSpecificationResponse> transformEducationSpecificationsToOOAPI(
            String organizationId,
            Integer pageSize,
            Integer pageNumber,
            String consumer,
            String q,
            String educationSpecificationType,
            String sort) {
        log.info("ðŸš€ Starting EducationSpecifications transformation to OOAPI for organization: {}", organizationId);

        return liferayService.getEducationSpecificationsForOrganization(organizationId, pageSize, pageNumber, 
                        consumer, q, educationSpecificationType, sort)
                .flatMap(liferayResp -> {
                    if (liferayResp == null || liferayResp.getItems() == null || liferayResp.getItems().isEmpty()) {
                        log.warn("âš ï¸ No education specifications received from Liferay for organization: {}", organizationId);
                        return Mono.just(buildEmptyEducationSpecificationResponse());
                    }

                    log.info("ðŸ“¦ Received {} education specification items from Liferay. Processing...", liferayResp.getItems().size());

                    // Xá»­ lÃ½ báº¥t Ä‘á»“ng bá»™ tá»«ng education specification
                    return Flux.fromIterable(liferayResp.getItems())
                            .map(this::transformSingleEducationSpecification)
                            .collectList()
                            .map(ooapiItems -> {
                                log.info("âœ… Successfully transformed {} education specification items.", ooapiItems.size());
                                return buildEducationSpecificationResponse(liferayResp, ooapiItems);
                            });
                });
    }

    /**
     * Chuyá»ƒn Ä‘á»•i má»™t LiferayEducationSpecification thÃ nh OOAPIEducationSpecification
     */
    private vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIEducationSpecification transformSingleEducationSpecification(
            vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayEducationSpecification lfEduc) {
        log.debug("Transforming education specification: '{}' (ID: {})", lfEduc.getName(), lfEduc.getEducationSpecificationID());

        // Transform educationSpecificationType tá»« map sang string
        String educationTypeStr = null;
        if (lfEduc.getEducationSpecificationType() != null && lfEduc.getEducationSpecificationType().containsKey("key")) {
            educationTypeStr = lfEduc.getEducationSpecificationType().get("key");
        }

        // Transform level tá»« map sang string
        String levelStr = null;
        if (lfEduc.getLevel() != null && lfEduc.getLevel().containsKey("key")) {
            levelStr = lfEduc.getLevel().get("key");
        }

        // Transform sector tá»« map sang string
        String sectorStr = null;
        if (lfEduc.getSector() != null && lfEduc.getSector().containsKey("key")) {
            sectorStr = lfEduc.getSector().get("key");
        }

        // Transform formalDocument tá»« map sang string
        String formalDocStr = null;
        if (lfEduc.getFormalDocument() != null && lfEduc.getFormalDocument().containsKey("key")) {
            formalDocStr = lfEduc.getFormalDocument().get("key");
        }

        // Transform levelOfQualification tá»« map sang string
        String levelOfQualificationStr = null;
        if (lfEduc.getLevelOfQualification() != null && lfEduc.getLevelOfQualification().containsKey("key")) {
            levelOfQualificationStr = lfEduc.getLevelOfQualification().get("key");
        }

        // primaryCode - codeType from map
        String codeTypeStr = "educationSpecificationCode";
        if (lfEduc.getPrimaryCode() != null && lfEduc.getPrimaryCode().containsKey("key")) {
            codeTypeStr = lfEduc.getPrimaryCode().get("key");
        }
        
        vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.PrimaryCode primaryCode = 
                vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.PrimaryCode.builder()
                        .codeType(codeTypeStr)
                        .code(lfEduc.getEducationSpecificationID() != null ? 
                                lfEduc.getEducationSpecificationID().toString() : 
                                lfEduc.getExternalReferenceCode())
                        .build();

        // LocalizedString arrays
        List<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.LocalizedString> names = 
                lfEduc.getName() != null ? 
                List.of(vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.LocalizedString.builder()
                        .language("vi-VN")
                        .value(lfEduc.getName())
                        .build()) : Collections.emptyList();

        List<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.LocalizedString> descriptions = 
                lfEduc.getDescription() != null ? 
                List.of(vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.LocalizedString.builder()
                        .language("vi-VN")
                        .value(lfEduc.getDescription())
                        .build()) : Collections.emptyList();

        // learningOutcomes as nested array
        List<List<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.LocalizedString>> learningOutcomes = Collections.emptyList();
        if (lfEduc.getLearningOutcomes() != null && !lfEduc.getLearningOutcomes().trim().isEmpty()) {
            learningOutcomes = List.of(
                List.of(vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.LocalizedString.builder()
                        .language("vi-VN")
                        .value(lfEduc.getLearningOutcomes())
                        .build())
            );
        }

        // studyLoad transformation
        vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.StudyLoad studyLoad = null;
        if (lfEduc.getStudyLoad() != null && lfEduc.getStudyLoad().containsKey("key")) {
            studyLoad = vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.StudyLoad.builder()
                    .studyLoadUnit("year")
                    .value(parseStudyLoadValue(lfEduc.getStudyLoad().get("key")))
                    .build();
        }

        // children as array
        List<String> children = Collections.emptyList();
        if (lfEduc.getChildrenERC() != null && !lfEduc.getChildrenERC().trim().isEmpty()) {
            children = List.of(lfEduc.getChildrenERC());
        }

        // Build OOAPIEducationSpecification
        return vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIEducationSpecification.builder()
                .educationSpecificationId(lfEduc.getExternalReferenceCode())
                .primaryCode(primaryCode)
                .otherCodes(Collections.emptyList())
                .educationSpecificationType(educationTypeStr)
                .name(names)
                .abbreviation(lfEduc.getAbbreviation())
                .description(descriptions)
                .formalDocument(formalDocStr)
                .level(levelStr)
                .sector(sectorStr)
                .levelOfQualification(levelOfQualificationStr)
                .fieldsOfStudy(lfEduc.getFieldsOfStudy())
                .studyLoad(studyLoad)
                .learningOutcomes(learningOutcomes)
                .link(lfEduc.getLink())
                .parent(lfEduc.getR_children_c_educationSpecificationERC())
                .children(children)
                .organization(lfEduc.getR_educationSpecifications_c_organizationERC())
                .consumers(Collections.emptyList())
                .ext(new HashMap<>())
                .validFrom(lfEduc.getValidFrom())
                .validTo(lfEduc.getValidTo())
                .build();
    }

    /**
     * Parse studyLoad value from key (e.g., "4y6mth" -> 4)
     */
    private Integer parseStudyLoadValue(String studyLoadKey) {
        if (studyLoadKey == null || studyLoadKey.isEmpty()) {
            return null;
        }
        // Extract number from patterns like "4y6mth", "3y", etc.
        try {
            return Integer.parseInt(studyLoadKey.replaceAll("[^0-9].*", ""));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * XÃ¢y dá»±ng education specification response OOAPI hoÃ n chá»‰nh
     */
    private vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIEducationSpecificationResponse buildEducationSpecificationResponse(
            vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayEducationSpecificationResponse lf,
            List<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIEducationSpecification> items) {
        int currentPage = (lf.getPage() != null) ? lf.getPage() : 1;
        int lastPage = (lf.getLastPage() != null) ? lf.getLastPage() : 1;

        return vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIEducationSpecificationResponse.builder()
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
     * XÃ¢y dá»±ng education specification response OOAPI rá»—ng
     */
    private vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIEducationSpecificationResponse buildEmptyEducationSpecificationResponse() {
        return vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIEducationSpecificationResponse.builder()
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