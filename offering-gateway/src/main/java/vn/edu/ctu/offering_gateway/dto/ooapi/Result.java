package vn.edu.ctu.offering_gateway.dto.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Result {
    private String state;
    private String pass;
    private String comment;
    private String score;
    private String resultDate;
    private Object ext; // Can be either String or Map depending on source
    private StudyLoad studyLoad;
}
