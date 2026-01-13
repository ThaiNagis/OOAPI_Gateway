package vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TimelineOverride {
    private LocalDate validFrom;
    private LocalDate validTo;
    private OOAPIEducationSpecification educationSpecification;
}
