package vn.edu.ctu.offering_gateway.dto.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL) // Không hiển thị các trường null trong JSON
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
    private List<Room> room; // Danh sách room (chỉ cho offeringType = "component")
    private String program; // ERC của Program (chỉ cho offeringType = "program")
    private String programOffering; // ERC của ProgramOffering (chỉ cho offeringType = "course")
    private String course; // ERC của Course (chỉ cho offeringType = "course" hoặc "component")
    private String courseOffering; // ERC của CourseOffering (chỉ cho offeringType = "component")
    private String organization; // ERC của Organization
    private String component; // ERC của Component (chỉ cho offeringType = "component")
}