package vn.edu.ctu.unified_ooapi_gateway.dto.program.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL) // KhÃ´ng hiá»ƒn thá»‹ cÃ¡c trÆ°á»ng null trong JSON
public class OOAPIProgram {
    private String programId;
    private PrimaryCode primaryCode;
    private String programType;
    private List<LocalizedString> name;
    private String abbreviation;
    private List<LocalizedString> description;
    private String teachingLanguage;
    private OOAPIStudyLoad studyLoad;
    private String qualificationAwarded;
    private String modeOfStudy; // Láº¥y tá»« modeOfStudyType[0].key
    private List<String> modeOfDelivery; // Láº¥y tá»« modeOfDelivery[...].key
    private String duration;
    private String firstStartDate;
    private String levelOfQualification;
    private String level;
    private String sector;
    private String fieldsOfStudy;
    private List<LocalizedString> enrollment;
    private List<String> resources; // OOAPI máº«u lÃ  List<String>
    private List<List<LocalizedString>> learningOutcomes;
    private List<LocalizedString> assessment;
    private List<LocalizedString> admissionRequirements;
    private List<LocalizedString> qualificationRequirements;
    private String link;
    private String educationSpecification; // Link Ä‘áº¿n EducationSpecification
    private List<Code> otherCodes;
    private List<OOAPIAddress> addresses; // Gá»™p tá»« API con
    private String parent; // Hiá»‡n khÃ´ng cÃ³ dá»¯ liá»‡u
    private List<String> children;
    private List<String> coordinators; // Hiá»‡n khÃ´ng cÃ³ dá»¯ liá»‡u
    private String organization; // Link Ä‘áº¿n Organization
    private List<Consumer> consumers;
    private Map<String, Object> ext;
    private String validFrom;
    private String validTo;
    private List<TimelineOverride> timelineOverrides; // Danh sÃ¡ch timeline overrides
}