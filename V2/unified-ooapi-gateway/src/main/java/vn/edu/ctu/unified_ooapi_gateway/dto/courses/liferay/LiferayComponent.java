package vn.edu.ctu.unified_ooapi_gateway.dto.courses.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayComponent {
    private Long id;
    private String externalReferenceCode;
    private String dateCreated;
    private String dateModified;
    
    // Component fields
    private String componentID;
    private String componentsERC;
    private String componentesERC; // Field má»›i tá»« server má»›i (relationship ERC)
    private String name;
    private String abbreviation;
    private ComponentType componentType;
    private String description;
    private String learningOutcomes;
    private String teachingLanguage;
    private String duration;
    private List<ModeOfDelivery> modesOfDelivery;
    private String enrollment;
    private String resources;
    private String assessment;
    private String validFrom;
    private String validTo;
    
    // Relationships
    private String r_componentes_c_courseERC;
    private Long r_componentes_c_courseId;
    private String r_components_c_organizationERC;
    private Long r_components_c_organizationId;
    
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ComponentType {
        private String key;
        private String name;
    }
    
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ModeOfDelivery {
        private String key;
        private String name;
    }
}
