package vn.edu.ctu.unified_ooapi_gateway.dto.person.ooapi;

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
public class OOAPIOfferingExpanded {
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
    private String program;
    private String organization;
}
