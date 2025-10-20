package vn.edu.ctu.rooms_gateway.dto.ooapi;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Code {
    private String codeType;
    private String code;
}
