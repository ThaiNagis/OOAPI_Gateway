package vn.edu.ctu.unified_ooapi_gateway.dto.buildings.ooapi;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrimaryCode {
    private String codeType;
    private String code;
}