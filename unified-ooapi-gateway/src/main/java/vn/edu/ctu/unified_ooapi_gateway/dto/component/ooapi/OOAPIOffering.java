package vn.edu.ctu.unified_ooapi_gateway.dto.component.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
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
    private String startDateTime;
    private String endDateTime;
    private String enrollStartDate;
    private String enrollEndDate;
    private Integer resultWeight;
    private List<OOAPIAddress> addresses;
    private List<OOAPIPriceInformation> priceInformation;
    private OOAPIRoom room;
    private String component;
    private String courseOffering;
    private String organization;
}
