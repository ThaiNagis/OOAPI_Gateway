package vn.edu.ctu.unified_ooapi_gateway.dto.offering.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL) // KhÃ´ng hiá»ƒn thá»‹ cÃ¡c trÆ°á»ng null trong JSON
public class OOAPIOffering {
    private String offeringId;
    private PrimaryCode primaryCode;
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
    private List<Code> otherCodes;
    private List<Consumer> consumers;
    private Map<String, Object> ext;
    private String startDate;
    private String endDate;
    private String enrollStartDate;
    private String enrollEndDate;
    private String flexibleEntryPeriodStart;
    private String flexibleEntryPeriodEnd;
    private List<OOAPIAddress> addresses;
    private List<PriceInformation> priceInformation;
    private List<Room> room; // Danh sÃ¡ch room (chá»‰ cho offeringType = "component")
    private String program; // ERC cá»§a Program (chá»‰ cho offeringType = "program")
    private String programOffering; // ERC cá»§a ProgramOffering (chá»‰ cho offeringType = "course")
    private String course; // ERC cá»§a Course (chá»‰ cho offeringType = "course" hoáº·c "component")
    private String courseOffering; // ERC cá»§a CourseOffering (chá»‰ cho offeringType = "component")
    private String organization; // ERC cá»§a Organization
    private String component; // ERC cá»§a Component (chá»‰ cho offeringType = "component")
}