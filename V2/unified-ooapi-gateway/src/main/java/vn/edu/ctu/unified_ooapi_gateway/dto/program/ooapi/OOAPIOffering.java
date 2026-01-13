package vn.edu.ctu.unified_ooapi_gateway.dto.program.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * OOAPI DTO cho Offering (Program Offering)
 * Theo chuẩn OOAPI v5 specification
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OOAPIOffering {
    
    /**
     * Unique identifier (UUID) for this offering
     */
    private String offeringId;
    
    /**
     * Primary identifier code
     */
    private PrimaryCode primaryCode;
    
    /**
     * Type of offering: "program", "course", "component"
     */
    private String offeringType;
    
    /**
     * Reference to academic session (UUID)
     */
    private String academicSession;
    
    /**
     * Name of the offering in multiple languages
     */
    private List<LocalizedString> name;
    
    /**
     * Abbreviation of the offering
     */
    private String abbreviation;
    
    /**
     * Description in multiple languages
     */
    private List<LocalizedString> description;
    
    /**
     * Teaching language (ISO 639-1 code)
     */
    private String teachingLanguage;
    
    /**
     * Mode(s) of delivery: "distance-learning", "on campus", "online", "hybrid", "situated"
     */
    private List<String> modeOfDelivery;
    
    /**
     * Maximum number of students
     */
    private Integer maxNumberStudents;
    
    /**
     * Currently enrolled number of students
     */
    private Integer enrolledNumberStudents;
    
    /**
     * Number of students with pending enrollment
     */
    private Integer pendingNumberStudents;
    
    /**
     * Minimum number of students
     */
    private Integer minNumberStudents;
    
    /**
     * Whether a result is expected
     */
    private Boolean resultExpected;
    
    /**
     * Type of result value (e.g., "1-10", "pass/fail")
     */
    private String resultValueType;
    
    /**
     * Link to more information
     */
    private String link;
    
    /**
     * Other code identifiers
     */
    private List<Code> otherCodes;
    
    /**
     * Consumer-specific information
     */
    private List<Consumer> consumers;
    
    /**
     * Extension object for additional properties
     */
    private Object ext;
    
    /**
     * Start date (ISO 8601 format)
     */
    private String startDate;
    
    /**
     * End date (ISO 8601 format)
     */
    private String endDate;
    
    /**
     * Enrollment start date
     */
    private String enrollStartDate;
    
    /**
     * Enrollment end date
     */
    private String enrollEndDate;
    
    /**
     * Flexible entry period start
     */
    private String flexibleEntryPeriodStart;
    
    /**
     * Flexible entry period end
     */
    private String flexibleEntryPeriodEnd;
    
    /**
     * Addresses where the offering takes place
     */
    private List<OOAPIAddress> addresses;
    
    /**
     * Price information
     */
    private List<OOAPIPriceInformation> priceInformation;
    
    /**
     * Reference to the program (UUID)
     */
    private String program;
    
    /**
     * Reference to the organization (UUID)
     */
    private String organization;
}
