package vn.edu.ctu.program_gateway.dto.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL) // Không hiển thị các trường null trong JSON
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
    private String modeOfStudy; // Lấy từ modeOfStudyType[0].key
    private List<String> modeOfDelivery; // Lấy từ modeOfDelivery[...].key
    private String duration;
    private String firstStartDate;
    private String levelOfQualification;
    private String level;
    private String sector;
    private String fieldsOfStudy;
    private List<LocalizedString> enrollment;
    private List<String> resources; // OOAPI mẫu là List<String>
    private List<List<LocalizedString>> learningOutcomes;
    private List<LocalizedString> assessment;
    private List<LocalizedString> admissionRequirements;
    private List<LocalizedString> qualificationRequirements;
    private String link;
    private String educationSpecification; // Link đến EducationSpecification
    private List<Code> otherCodes;
    private List<OOAPIAddress> addresses; // Gộp từ API con
    private String parent; // Hiện không có dữ liệu
    private List<String> children;
    private List<String> coordinators; // Hiện không có dữ liệu
    private String organization; // Link đến Organization
    private List<Consumer> consumers;
    private Map<String, Object> ext;
    private String validFrom;
    private String validTo;
    private List<TimelineOverride> timelineOverrides; // Danh sách timeline overrides
}