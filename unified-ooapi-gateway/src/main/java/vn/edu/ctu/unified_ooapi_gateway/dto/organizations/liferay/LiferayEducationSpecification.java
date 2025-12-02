package vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayEducationSpecification {
    private Long id;
    
    @JsonProperty("externalReferenceCode")
    private String externalReferenceCode;
    
    @JsonProperty("educationSpecificationID")
    private Long educationSpecificationID;
    
    @JsonProperty("name")
    private String name;
    
    @JsonProperty("abbreviation")
    private String abbreviation;
    
    @JsonProperty("description")
    private String description;
    
    @JsonProperty("primaryCode")
    private Map<String, String> primaryCode;
    
    @JsonProperty("educationSpecificationType")
    private Map<String, String> educationSpecificationType;
    
    @JsonProperty("studyLoad")
    private Map<String, String> studyLoad;
    
    @JsonProperty("levelOfQualification")
    private Map<String, String> levelOfQualification;
    
    @JsonProperty("level")
    private Map<String, String> level;
    
    @JsonProperty("sector")
    private Map<String, String> sector;
    
    @JsonProperty("formalDocument")
    private Map<String, String> formalDocument;
    
    @JsonProperty("fieldsOfStudy")
    private String fieldsOfStudy;
    
    @JsonProperty("learningOutcomes")
    private String learningOutcomes;
    
    @JsonProperty("link")
    private String link;
    
    @JsonProperty("validFrom")
    private String validFrom;
    
    @JsonProperty("validTo")
    private String validTo;
    
    @JsonProperty("childrenERC")
    private String childrenERC;
    
    @JsonProperty("r_children_c_educationSpecificationERC")
    private String r_children_c_educationSpecificationERC;
    
    @JsonProperty("r_educationSpecifications_c_organizationId")
    private Long r_educationSpecifications_c_organizationId;
    
    @JsonProperty("r_educationSpecifications_c_organizationERC")
    private String r_educationSpecifications_c_organizationERC;
}
