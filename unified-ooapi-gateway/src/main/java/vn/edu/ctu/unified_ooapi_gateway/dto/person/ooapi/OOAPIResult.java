package vn.edu.ctu.unified_ooapi_gateway.dto.person.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OOAPIResult {
    private String state;
    private String pass;
    private String comment;
    private String score;
    private String resultDate;
    private Map<String, Object> ext;
    private StudyLoad studyLoad;
    
    @Data
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class StudyLoad {
        private String studyLoadUnit;
        private Integer value;
    }
}
