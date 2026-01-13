package vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LocalizedString {
    private String language;
    private String value;
}
