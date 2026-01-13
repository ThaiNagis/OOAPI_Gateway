package vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayEducationSpecification {
    private Long id;
    private String externalReferenceCode;
    private String name;
    private String abbreviation;
    private String link;
    private String fieldsOfStudy;
    private String learningOutcomes;
    
    private LocalDate validFrom;
    private LocalDate validTo;

    @JsonProperty("educationSpecificationID")
    private Long educationSpecificationID;

    private Map<String, String> educationSpecificationType;
    private Map<String, String> levelOfQualification;
    private Map<String, String> formalDocument;
    private Map<String, String> sector;
    private Map<String, String> studyLoad;
    private Map<String, String> level;

    @JsonProperty("r_educationSpecifications_c_organizationId")
    private Long organizationId;

    @JsonProperty("r_educationSpecifications_c_organizationERC")
    private String organizationERC;
    
    // Parent-child relationship
    @JsonProperty("r_children_c_educationSpecificationId")
    private Long parentId;
    
    @JsonProperty("r_children_c_educationSpecificationERC")
    private String parentERC;
    
    private List<String> children;
}
