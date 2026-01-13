package vn.edu.ctu.offering_gateway.dto.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StudyLoad {
    private String studyLoadUnit;
    private Integer value;
}
