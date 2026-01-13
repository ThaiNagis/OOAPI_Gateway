package vn.edu.ctu.unified_ooapi_gateway.dto.person.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayAcademicSession {
    private Long id;
    private String externalReferenceCode;
    private String academicSessionID;
    private String name;
    private String year;
    private String startDate;
    private String endDate;
    
    private Map<String, String> academicSessionType;
    private Map<String, String> semester;
    
    private Long r_academicChildren_c_academicSessionId;
    private String r_academicChildren_c_academicSessionERC;
}
