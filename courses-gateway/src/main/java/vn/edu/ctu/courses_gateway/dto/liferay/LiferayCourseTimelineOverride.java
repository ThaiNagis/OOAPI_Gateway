package vn.edu.ctu.courses_gateway.dto.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayCourseTimelineOverride {
    private Long id;
    private String externalReferenceCode;
    private String validFrom;
    private String validTo;
    private String learningOutcomes;
    private String description;
    private String assessment;
}
