package vn.edu.ctu.education_specification_gateway.dto.ooapi;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OOAPIStudyLoad {
    private String studyLoadUnit;
    private String value;
}
