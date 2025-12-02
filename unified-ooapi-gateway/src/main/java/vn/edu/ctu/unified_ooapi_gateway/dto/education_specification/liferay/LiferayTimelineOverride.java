package vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayTimelineOverride {
    private Long id;
    private String externalReferenceCode;
    private String timelineOverrideERC;
    private String learningOutcomes;
    private String validFrom; // keep as ISO string, parse later
    private String validTo;   // keep as ISO string, parse later
}
