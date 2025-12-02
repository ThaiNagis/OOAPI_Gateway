package vn.edu.ctu.unified_ooapi_gateway.dto.courses.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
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
    
    // Student numbers
    private Integer maxNumberStudents;
    private Integer minNumberStudents;
    private Integer enrolledNumberStudents;
    private Integer pendingNumberStudents;
    
    // Result
    private Boolean resultExpected;
    private String resultValueType;
    
    // URLs and codes
    private String link;
    private List<Code> otherCodes;
    private List<Consumer> consumers;
    
    // Dates
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate enrollStartDate;
    private LocalDate enrollEndDate;
    private LocalDate flexibleEntryPeriodStart;
    private LocalDate flexibleEntryPeriodEnd;
    
    // Related entities
    private List<OOAPIAddress> addresses;
    private List<PriceInformation> priceInformation;
    private String course;
    private String programOffering;
    private String organization;
    
    private Map<String, Object> ext;
    
    @Data
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class PriceInformation {
        private String costType;
        private String amount;
        private String vatAmount;
        private String amountWithoutVat;
        private String currency;
        private List<LocalizedString> displayAmount;
        private Map<String, Object> ext;
    }
}
