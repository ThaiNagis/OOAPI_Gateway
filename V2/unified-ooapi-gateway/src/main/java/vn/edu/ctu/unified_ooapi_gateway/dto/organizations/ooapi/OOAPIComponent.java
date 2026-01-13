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
 * OOAPI Component DTO
 * Represents a component (test, lecture, etc.) in OOAPI format
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OOAPIComponent {
    @JsonProperty("componentId")
    private String componentId;
    
    @JsonProperty("primaryCode")
    private PrimaryCode primaryCode;
    
    @JsonProperty("componentType")
    private String componentType;
    
    @JsonProperty("name")
    private List<LocalizedString> name;
    
    @JsonProperty("abbreviation")
    private String abbreviation;
    
    @JsonProperty("modeOfDelivery")
    private List<String> modeOfDelivery;
    
    @JsonProperty("duration")
    private String duration;
    
    @JsonProperty("description")
    private List<LocalizedString> description;
    
    @JsonProperty("teachingLanguage")
    private String teachingLanguage;
    
    @JsonProperty("learningOutcomes")
    private List<List<LocalizedString>> learningOutcomes;
    
    @JsonProperty("enrollment")
    private List<LocalizedString> enrollment;
    
    @JsonProperty("resources")
    private List<String> resources;
    
    @JsonProperty("assessment")
    private List<LocalizedString> assessment;
    
    @JsonProperty("addresses")
    private List<OOAPIAddress> addresses;
    
    @JsonProperty("otherCodes")
    private List<Code> otherCodes;
    
    @JsonProperty("course")
    private String course;
    
    @JsonProperty("organization")
    private String organization;
    
    @JsonProperty("consumers")
    private List<Consumer> consumers;
    
    @JsonProperty("ext")
    private Map<String, Object> ext;
}
