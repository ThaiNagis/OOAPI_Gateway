package vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OOAPIStudyLoad {
    private String studyLoadUnit;
    private String value;
}
