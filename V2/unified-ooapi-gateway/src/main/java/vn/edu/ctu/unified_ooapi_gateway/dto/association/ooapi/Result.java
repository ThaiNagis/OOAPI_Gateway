package vn.edu.ctu.unified_ooapi_gateway.dto.association.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Result object for OOAPI - structure varies by association type
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Result {
    private String state;
    private String pass;
    private String comment;
    private String score;
    private String resultDate;
    private Map<String, Object> ext;
    
    // For programOfferingAssociation and CourseOfferingAssociation
    private String studyLoad;
    
    // For componentOfferingAssociation
    private Integer weight;
}
