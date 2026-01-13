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
public class OOAPIAcademicSessionSimple {
    private String academicSessionId;
    private String academicSessionType;
    private PrimaryCode primaryCode;
    private List<LocalizedString> name;
    private String startDate;
    private String endDate;
    private String parent;
    private List<String> children;
    private String year;
    private List<Code> otherCodes;
    private List<Consumer> consumers;
    private Map<String, Object> ext;
}
