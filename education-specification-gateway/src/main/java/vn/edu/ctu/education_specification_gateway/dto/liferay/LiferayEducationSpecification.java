package vn.edu.ctu.education_specification_gateway.dto.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayEducationSpecification {
    private Long id;
    private String externalReferenceCode;
    private String name;

    @JsonProperty("educationSpecificationID")
    private Long educationSpecificationID;

    private Map<String, String> educationSpecificationType;
    private Map<String, String> levelOfQualification;
    private Map<String, String> formalDocument;
    private Map<String, String> sector;
    private Map<String, String> studyLoad;

    @JsonProperty("r_educationSpecifications_c_organizationId")
    private Long organizationId;

    @JsonProperty("r_educationSpecifications_c_organizationERC")
    private String organizationERC;
}
