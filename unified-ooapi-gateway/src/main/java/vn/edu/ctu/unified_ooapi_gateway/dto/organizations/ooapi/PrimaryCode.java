package vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PrimaryCode {
    private String codeType;
    private String code;
}