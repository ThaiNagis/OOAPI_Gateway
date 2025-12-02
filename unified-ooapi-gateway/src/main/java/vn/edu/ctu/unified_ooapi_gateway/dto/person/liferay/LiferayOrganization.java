package vn.edu.ctu.unified_ooapi_gateway.dto.person.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayOrganization {
    private Long id;
    private String externalReferenceCode;
    private String name;
    private String description;
}
