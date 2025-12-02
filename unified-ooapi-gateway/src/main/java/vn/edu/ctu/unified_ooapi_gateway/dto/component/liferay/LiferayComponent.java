package vn.edu.ctu.unified_ooapi_gateway.dto.component.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayComponent {
    private Long id;
    private String externalReferenceCode;
    private String name;
    private String description;
    private String abbreviation;
    private String duration;
    private String learningOutcomes;
    private String enrollment;
    private String resources;
    private String assessment;
    private String teachingLanguage;
    private String validFrom;
    private String validTo;
    
    @JsonProperty("componentID")
    private String componentID;
    private String primaryCode;
    private String otherCodes;
    
    private Map<String, String> componentType;
    private List<Map<String, String>> modesOfDelivery;

    // --- LiÃªn káº¿t ---
    @JsonProperty("r_components_c_organizationId")
    private Long organizationId; // ID (sá»‘) cá»§a Organization
    
    @JsonProperty("r_components_c_organizationERC")
    private String organizationERC; // ERC cá»§a Organization

    @JsonProperty("r_componentes_c_courseId")
    private Long courseId; // ID (sá»‘) cá»§a Course
    
    @JsonProperty("r_componentes_c_courseERC")
    private String courseERC; // ERC cá»§a Course
}