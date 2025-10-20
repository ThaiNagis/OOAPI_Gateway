package vn.edu.ctu.education_specification_gateway.dto.ooapi;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PrimaryCode {
    private String codeType;
    private String code;
}
