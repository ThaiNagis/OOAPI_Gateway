package vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayComponent {
    private Long id;
    
    @JsonProperty("externalReferenceCode")
    private String externalReferenceCode;
    
    @JsonProperty("componentID")
    private String componentID;
    
    @JsonProperty("name")
    private String name;
    
    @JsonProperty("abbreviation")
    private String abbreviation;
    
    @JsonProperty("description")
    private String description;
    
    @JsonProperty("primaryCode")
    private String primaryCode;
    
    @JsonProperty("otherCodes")
    private String otherCodes;
    
    @JsonProperty("componentType")
    private Map<String, String> componentType;
    
    @JsonProperty("modesOfDelivery")
    private List<Map<String, String>> modesOfDelivery;
    
    @JsonProperty("duration")
    private String duration;
    
    @JsonProperty("teachingLanguage")
    private String teachingLanguage;
    
    @JsonProperty("learningOutcomes")
    private String learningOutcomes;
    
    @JsonProperty("enrollment")
    private String enrollment;
    
    @JsonProperty("resources")
    private String resources;
    
    @JsonProperty("assessment")
    private String assessment;
    
    @JsonProperty("validFrom")
    private String validFrom;
    
    @JsonProperty("validTo")
    private String validTo;
    
    @JsonProperty("r_components_c_organizationId")
    private Long r_components_c_organizationId;
    
    @JsonProperty("r_components_c_organizationERC")
    private String r_components_c_organizationERC;
    
    @JsonProperty("r_componentes_c_courseId")
    private Long r_componentes_c_courseId;
    
    @JsonProperty("r_componentes_c_courseERC")
    private String r_componentes_c_courseERC;
    
    @JsonProperty("componentsERC")
    private String componentsERC;
    
    @JsonProperty("componentesERC")
    private String componentesERC;
}
