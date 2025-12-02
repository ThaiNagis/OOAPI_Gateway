package vn.edu.ctu.unified_ooapi_gateway.dto.courses.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CourseTimelineOverride {
    private LocalDate validFrom;
    private LocalDate validTo;
    private OOAPICourse course;
}
