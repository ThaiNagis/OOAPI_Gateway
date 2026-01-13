package vn.edu.ctu.unified_ooapi_gateway.dto.program.ooapi;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OOAPIStudyLoad {
    private String studyLoadUnit; // VÃ­ dá»¥: "TÃ­n chá»‰"
    private String value; // VÃ­ dá»¥: "156"
}