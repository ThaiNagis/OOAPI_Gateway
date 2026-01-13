package vn.edu.ctu.unified_ooapi_gateway.dto.person.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/**
 * Consumer theo chuáº©n OOAPI
 * Chá»©a thÃ´ng tin bá»• sung cho RIO (Register of Institutions and Programs)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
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
