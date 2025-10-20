package vn.edu.ctu.education_specification_gateway.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.edu.ctu.education_specification_gateway.dto.liferay.LiferayEducationSpecification;
import vn.edu.ctu.education_specification_gateway.dto.liferay.LiferayEducationSpecificationResponse;
import vn.edu.ctu.education_specification_gateway.dto.liferay.LiferayOrganization;
import vn.edu.ctu.education_specification_gateway.dto.ooapi.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransformService {

    private final LiferayService liferayService;

    public Mono<OOAPIEducationSpecificationResponse> transformToOOAPI() {
        return liferayService.getEducationSpecifications()
                .flatMap(liferayResp -> Flux.fromIterable(liferayResp.getItems())
                        .flatMap(this::transformEducationSpecification)
                        .collectList()
                        .map(items -> buildResponse(liferayResp, items))
                );
    }

        public Mono<OOAPIEducationSpecification> transformEducationSpecificationById(Long id) {
                return liferayService.getEducationSpecification(id)
                                .flatMap(this::transformEducationSpecification);
        }

    private Mono<OOAPIEducationSpecification> transformEducationSpecification(LiferayEducationSpecification lfSpec) {
        // Gọi API để lấy thông tin Organization
        Mono<LiferayOrganization> organizationMono = liferayService.getOrganization(lfSpec.getOrganizationId());

                return organizationMono.map(org -> {
                        Map<String, Object> ext = new HashMap<>();
                        if (lfSpec.getFormalDocument() != null) {
                                // keep original picklist object (key/name) in ext so callers can use name or key
                                ext.put("formalDocument", new HashMap<>(lfSpec.getFormalDocument()));
                        }

                        return OOAPIEducationSpecification.builder()
                    .educationSpecificationId(lfSpec.getExternalReferenceCode())
                    .primaryCode(PrimaryCode.builder()
                            .codeType("identifier")
                            .code(String.valueOf(lfSpec.getEducationSpecificationID()))
                            .build())
                    .name(Collections.singletonList(
                            LocalizedString.builder().language("vi-VN").value(lfSpec.getName()).build()
                    ))
                    .abbreviation(org.getShortName()) // Lấy tên viết tắt từ Organization
                    // Use picklist key for type-like fields to match OOAPI sample (e.g. "program")
                    .educationSpecificationType(getPickListValue(lfSpec.getEducationSpecificationType(), "key"))
                    .formalDocument(getPickListValue(lfSpec.getFormalDocument(), "key"))
                    // Level of qualification often represented by name (e.g. "6")
                    .levelOfQualification(getPickListValue(lfSpec.getLevelOfQualification(), "name"))
                    .sector(getPickListValue(lfSpec.getSector(), "key"))
                    .studyLoad(OOAPIStudyLoad.builder()
                            .studyLoadUnit("duration")
                            .value(getPickListValue(lfSpec.getStudyLoad(), "name"))
                            .build())
                    .organization(org.getExternalReferenceCode()) // Lấy ERC từ Organization
                    .otherCodes(Collections.singletonList(
                            Code.builder().codeType("liferayId").code(String.valueOf(lfSpec.getId())).build()
                    ))
                    .consumers(Collections.emptyList())
                    .ext(ext)
                    .build();
        });
    }
    

        /**
         * Return a field from a Liferay picklist map. Preferred can be "key" or "name".
         */
        private String getPickListValue(Map<String, String> picklist, String preferred) {
                if (picklist == null) return null;
                if (preferred != null && picklist.containsKey(preferred)) {
                        return picklist.get(preferred);
                }
                // fallback to name then key
                if (picklist.containsKey("name")) return picklist.get("name");
                if (picklist.containsKey("key")) return picklist.get("key");
                return null;
        }

    private OOAPIEducationSpecificationResponse buildResponse(LiferayEducationSpecificationResponse lf, List<OOAPIEducationSpecification> items) {
        return OOAPIEducationSpecificationResponse.builder()
                .pageSize(lf.getPageSize())
                .pageNumber(lf.getPage())
                .totalPages(lf.getLastPage())
                .hasNextPage(lf.getPage() < lf.getLastPage())
                .hasPreviousPage(lf.getPage() > 1)
                .items(items)
                .ext(new HashMap<>())
                .build();
    }
}