package vn.edu.ctu.education_specification_gateway.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import vn.edu.ctu.education_specification_gateway.dto.liferay.LiferayEducationSpecification;
import vn.edu.ctu.education_specification_gateway.dto.liferay.LiferayEducationSpecificationResponse;
import vn.edu.ctu.education_specification_gateway.dto.liferay.LiferayOrganization;
import vn.edu.ctu.education_specification_gateway.dto.ooapi.OOAPIEducationSpecification;
import vn.edu.ctu.education_specification_gateway.dto.ooapi.OOAPIEducationSpecificationResponse;

import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransformServiceTest {

    @Mock
    private LiferayService liferayService;

    @InjectMocks
    private TransformService transformService;

    private LiferayEducationSpecification liferayEducationSpec;
    private LiferayOrganization liferayOrganization;
    private LiferayEducationSpecificationResponse liferayResponse;

    @BeforeEach
    void setUp() {
        // Setup Liferay EducationSpecification
        liferayEducationSpec = new LiferayEducationSpecification();
        liferayEducationSpec.setId(12345L);
        liferayEducationSpec.setExternalReferenceCode("123e4567-e89b-12d3-a456-426614174000");
        liferayEducationSpec.setEducationSpecificationID(1001L);
        liferayEducationSpec.setName("Công nghệ Hóa học");
        liferayEducationSpec.setAbbreviation("CNHH");
        liferayEducationSpec.setLink("https://example.com");
        liferayEducationSpec.setFieldsOfStudy("0732");
        liferayEducationSpec.setLearningOutcomes("Kiến thức chuyên sâu về công nghệ hóa học");
        liferayEducationSpec.setValidFrom(LocalDate.of(2024, 1, 1));
        liferayEducationSpec.setValidTo(LocalDate.of(2028, 12, 31));
        liferayEducationSpec.setOrganizationId(100L);
        liferayEducationSpec.setOrganizationERC("org-456");

        // Setup picklists
        Map<String, String> educationType = new HashMap<>();
        educationType.put("key", "program");
        educationType.put("name", "Program");
        liferayEducationSpec.setEducationSpecificationType(educationType);

        Map<String, String> formalDoc = new HashMap<>();
        formalDoc.put("key", "diploma");
        formalDoc.put("name", "Diploma");
        liferayEducationSpec.setFormalDocument(formalDoc);

        Map<String, String> level = new HashMap<>();
        level.put("key", "bachelor");
        level.put("name", "Bachelor");
        liferayEducationSpec.setLevel(level);

        Map<String, String> sector = new HashMap<>();
        sector.put("key", "university_education");
        sector.put("name", "University Education");
        liferayEducationSpec.setSector(sector);

        Map<String, String> levelOfQualification = new HashMap<>();
        levelOfQualification.put("key", "level_6");
        levelOfQualification.put("name", "6");
        liferayEducationSpec.setLevelOfQualification(levelOfQualification);

        Map<String, String> studyLoad = new HashMap<>();
        studyLoad.put("key", "ects_180");
        studyLoad.put("name", "180");
        liferayEducationSpec.setStudyLoad(studyLoad);

        // Setup Organization
        liferayOrganization = new LiferayOrganization();
        liferayOrganization.setId(100L);
        liferayOrganization.setExternalReferenceCode("org-456");
        liferayOrganization.setName("Đại học Cần Thơ");
        liferayOrganization.setShortName("CTU");

        // Setup Response
        liferayResponse = new LiferayEducationSpecificationResponse();
        liferayResponse.setPage(1);
        liferayResponse.setPageSize(10);
        liferayResponse.setLastPage(5);
        liferayResponse.setItems(Collections.singletonList(liferayEducationSpec));
    }

    @Test
    void testTransformToOOAPI_Success() {
        // Given
        when(liferayService.getEducationSpecifications()).thenReturn(Mono.just(liferayResponse));
        when(liferayService.getOrganization(anyLong())).thenReturn(Mono.just(liferayOrganization));

        // When
        Mono<OOAPIEducationSpecificationResponse> result = transformService.transformToOOAPI();

        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response).isNotNull();
                    assertThat(response.getPageNumber()).isEqualTo(1);
                    assertThat(response.getPageSize()).isEqualTo(10);
                    assertThat(response.getTotalPages()).isEqualTo(5);
                    assertThat(response.getHasNextPage()).isTrue();
                    assertThat(response.getHasPreviousPage()).isFalse();
                    assertThat(response.getItems()).hasSize(1);

                    OOAPIEducationSpecification spec = response.getItems().get(0);
                    assertThat(spec.getEducationSpecificationId()).isEqualTo("123e4567-e89b-12d3-a456-426614174000");
                    assertThat(spec.getPrimaryCode().getCodeType()).isEqualTo("identifier");
                    assertThat(spec.getPrimaryCode().getCode()).isEqualTo("1001");
                    assertThat(spec.getEducationSpecificationType()).isEqualTo("program");
                    assertThat(spec.getName()).hasSize(1);
                    assertThat(spec.getName().get(0).getLanguage()).isEqualTo("vi-VN");
                    assertThat(spec.getName().get(0).getValue()).isEqualTo("Công nghệ Hóa học");
                    assertThat(spec.getAbbreviation()).isEqualTo("CNHH");
                    assertThat(spec.getFormalDocument()).isEqualTo("diploma");
                    assertThat(spec.getLevel()).isEqualTo("bachelor");
                    assertThat(spec.getSector()).isEqualTo("university_education");
                    assertThat(spec.getLevelOfQualification()).isEqualTo("6");
                    assertThat(spec.getFieldsOfStudy()).isEqualTo("0732");
                    assertThat(spec.getStudyLoad()).isNotNull();
                    assertThat(spec.getStudyLoad().getStudyLoadUnit()).isEqualTo("ects");
                    assertThat(spec.getStudyLoad().getValue()).isEqualTo(180);
                    assertThat(spec.getLearningOutcomes()).hasSize(1);
                    assertThat(spec.getLearningOutcomes().get(0).get(0).getValue())
                            .isEqualTo("Kiến thức chuyên sâu về công nghệ hóa học");
                    assertThat(spec.getLink()).isEqualTo("https://example.com");
                    assertThat(spec.getOrganization()).isEqualTo("org-456");
                    assertThat(spec.getValidFrom()).isEqualTo(LocalDate.of(2024, 1, 1));
                    assertThat(spec.getValidTo()).isEqualTo(LocalDate.of(2028, 12, 31));
                    assertThat(spec.getExt()).isNotEmpty();
                })
                .verifyComplete();
    }

    @Test
    void testTransformEducationSpecificationById_Success() {
        // Given
        when(liferayService.getEducationSpecification(anyLong())).thenReturn(Mono.just(liferayEducationSpec));
        when(liferayService.getOrganization(anyLong())).thenReturn(Mono.just(liferayOrganization));

        // When
        Mono<OOAPIEducationSpecification> result = transformService.transformEducationSpecificationById(12345L);

        // Then
        StepVerifier.create(result)
                .assertNext(spec -> {
                    assertThat(spec).isNotNull();
                    assertThat(spec.getEducationSpecificationId()).isEqualTo("123e4567-e89b-12d3-a456-426614174000");
                    assertThat(spec.getName().get(0).getValue()).isEqualTo("Công nghệ Hóa học");
                })
                .verifyComplete();
    }

    @Test
    void testTransformEducationSpecification_WithNullFields() {
        // Given
        LiferayEducationSpecification minimalSpec = new LiferayEducationSpecification();
        minimalSpec.setId(999L);
        minimalSpec.setExternalReferenceCode("minimal-spec");
        minimalSpec.setName("Minimal Education Spec");

        when(liferayService.getEducationSpecification(anyLong())).thenReturn(Mono.just(minimalSpec));

        // When
        Mono<OOAPIEducationSpecification> result = transformService.transformEducationSpecificationById(999L);

        // Then
        StepVerifier.create(result)
                .assertNext(spec -> {
                    assertThat(spec).isNotNull();
                    assertThat(spec.getEducationSpecificationId()).isEqualTo("minimal-spec");
                    assertThat(spec.getName().get(0).getValue()).isEqualTo("Minimal Education Spec");
                    assertThat(spec.getFormalDocument()).isNull();
                    assertThat(spec.getLevel()).isNull();
                    assertThat(spec.getSector()).isNull();
                    assertThat(spec.getStudyLoad()).isNull();
                    assertThat(spec.getLearningOutcomes()).isNull();
                })
                .verifyComplete();
    }

    @Test
    void testTransformEducationSpecification_WithInvalidStudyLoad() {
        // Given
        Map<String, String> invalidStudyLoad = new HashMap<>();
        invalidStudyLoad.put("key", "invalid");
        invalidStudyLoad.put("name", "not_a_number");
        liferayEducationSpec.setStudyLoad(invalidStudyLoad);

        when(liferayService.getEducationSpecification(anyLong())).thenReturn(Mono.just(liferayEducationSpec));
        when(liferayService.getOrganization(anyLong())).thenReturn(Mono.just(liferayOrganization));

        // When
        Mono<OOAPIEducationSpecification> result = transformService.transformEducationSpecificationById(12345L);

        // Then
        StepVerifier.create(result)
                .assertNext(spec -> {
                    assertThat(spec).isNotNull();
                    assertThat(spec.getStudyLoad()).isNotNull();
                    assertThat(spec.getStudyLoad().getValue()).isNull(); // Cannot parse, so null
                    assertThat(spec.getStudyLoad().getStudyLoadUnit()).isEqualTo("ects");
                })
                .verifyComplete();
    }
}
