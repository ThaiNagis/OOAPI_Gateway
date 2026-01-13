package vn.edu.ctu.offering_gateway.dto.ooapi;


import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import java.util.List;

/**
 * Consumer theo chuẩn OOAPI
 * Chứa thông tin bổ sung cho RIO (Register of Institutions and Programs)
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Consumer {
    private String consumerKey;
    private String educationOffererCode;
    private String educationLocationCode;
    private List<String> jointPartnerCodes;
    private List<String> foreignPartners;
    private String deficiency;
    private String requirementsActivities;
    private String propaedeuticPhase;
    private String studyChoiceCheck;
    private String acceleratedRoute;
    private String lastStartDate;
    private List<String> teachingLanguages;
}
