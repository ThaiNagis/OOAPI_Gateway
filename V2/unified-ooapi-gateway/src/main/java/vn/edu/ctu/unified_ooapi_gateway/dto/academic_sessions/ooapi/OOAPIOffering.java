package vn.edu.ctu.unified_ooapi_gateway.dto.academic_sessions.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OOAPIOffering {
    private String offeringId;
    private OOAPICode primaryCode;
    private String offeringType;
    private String academicSession;
    private List<LocalizedString> name;
    private String abbreviation;
    private List<LocalizedString> description;
    private String teachingLanguage;
    private List<String> modeOfDelivery;
    private Integer maxNumberStudents;
    private Integer enrolledNumberStudents;
    private Integer pendingNumberStudents;
    private Integer minNumberStudents;
    private Boolean resultExpected;
    private String resultValueType;
    private String link;
    private List<OOAPICode> otherCodes;
    private List<OOAPIConsumer> consumers;
    private Map<String, Object> ext;
    private String startDate;
    private String endDate;
    private String enrollStartDate;
    private String enrollEndDate;
    private String flexibleEntryPeriodStart;
    private String flexibleEntryPeriodEnd;
    private List<OOAPIAddress> addresses;
    private List<OOAPIPriceInformation> priceInformation;
    // Offering type specific fields
    private String program; // For program offerings
    private String course; // For course offerings
    private String programOffering; // For course offerings
    private String courseOffering; // For component offerings
    private String component; // For component offerings
    private List<OOAPIRoom> room; // For component offerings
    private String organization; // Common for all types
}
