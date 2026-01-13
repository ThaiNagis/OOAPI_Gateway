package vn.edu.ctu.unified_ooapi_gateway.dto.program.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

/**
 * TimelineOverride theo chuáº©n OOAPI
 * Chá»©a thÃ´ng tin program override cho má»™t khoáº£ng thá»i gian cá»¥ thá»ƒ
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TimelineOverride {
    private String validFrom;
    private String validTo;
    private OOAPIProgram program;
}
