package vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * OOAPI EducationSpecification DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OOAPIEducationSpecification {
    @JsonProperty("educationSpecificationId")
    private String educationSpecificationId;
    
    @JsonProperty("primaryCode")
    private PrimaryCode primaryCode;
    
    @JsonProperty("otherCodes")
    private List<Code> otherCodes;
    
    @JsonProperty("educationSpecificationType")
    private String educationSpecificationType;
    
    @JsonProperty("name")
    private List<LocalizedString> name;
    
    @JsonProperty("abbreviation")
    private String abbreviation;
    
    @JsonProperty("description")
    private List<LocalizedString> description;
    
    @JsonProperty("formalDocument")
    private String formalDocument;
    
    @JsonProperty("level")
    private String level;
    
    @JsonProperty("sector")
    private String sector;
    
    @JsonProperty("levelOfQualification")
    private String levelOfQualification;
    
    @JsonProperty("fieldsOfStudy")
    private String fieldsOfStudy;
    
    @JsonProperty("studyLoad")
    private StudyLoad studyLoad;
    
    @JsonProperty("learningOutcomes")
    private List<List<LocalizedString>> learningOutcomes;
    
    @JsonProperty("link")
    private String link;
    
    @JsonProperty("parent")
    private String parent;
    
    @JsonProperty("children")
    private List<String> children;
    
    @JsonProperty("organization")
    private String organization;
    
    @JsonProperty("consumers")
    private List<Consumer> consumers;
    
    @JsonProperty("ext")
    private Map<String, Object> ext;
    
    @JsonProperty("validFrom")
    private String validFrom;
    
    @JsonProperty("validTo")
    private String validTo;
}
