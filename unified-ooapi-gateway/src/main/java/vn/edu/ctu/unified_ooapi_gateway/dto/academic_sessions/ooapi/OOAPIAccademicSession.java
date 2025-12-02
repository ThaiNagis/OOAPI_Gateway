package vn.edu.ctu.unified_ooapi_gateway.dto.academic_sessions.ooapi;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OOAPIAccademicSession {
    private String academicSessionId;
    private String academicSessionType;
    private OOAPICode primaryCode;
    private List<LocalizedString> name;
    private String startDate;
    private String endDate;
    private String parent;
    private List<String> children;
    private String year;
    private List<OOAPICode> otherCodes;
    private List<OOAPIConsumer> consumers;
    private Map<String, Object> ext;
}