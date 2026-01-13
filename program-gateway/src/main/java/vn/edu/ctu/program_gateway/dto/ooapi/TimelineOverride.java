package vn.edu.ctu.program_gateway.dto.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

/**
 * TimelineOverride theo chuẩn OOAPI
 * Chứa thông tin program override cho một khoảng thời gian cụ thể
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TimelineOverride {
    private String validFrom;
    private String validTo;
    private OOAPIProgram program;
}
