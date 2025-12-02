package vn.edu.ctu.unified_ooapi_gateway.dto.academic_sessions.liferay;

import java.util.List;
//import java.util.Map;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data  
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
//@Builder
public class LiferayAcademicSession {

    private Long id;
    private String externalReferenceCode;
    private String academicSessionId;

    // Liferay trả object, có key & name
    private LiferayType academicSessionType;

    private String primaryCode;
    private String name;
    private String startDate;
    private String endDate;
    private String year;

    // ✅ ánh xạ tên khác cho parent và children
    @JsonProperty("r_academicChildren_c_academicSessionId")
    private Long rAcademicChildrenCAcademicSessionId;
    private String rAcademicChildrenCAcademicSessionERC;

    @JsonProperty("r_academicChildren_c_academicSessionERC")
    private String parentERC;

    @JsonProperty("academicChildrenERC")
    private String childrenERC;

    private Object semester;
    private Object ext;


    // Các object con
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public class LiferayType {
        private String key;
        private String name;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Semester {
        private String key;
        private String name;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Creator {
        private String additionalName;
        private String contentType;
        private String externalReferenceCode;
        private String familyName;
        private String givenName;
        private Long id;
        private String image;
        private String name;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Status {
        private int code;
        private String label;
        private String label_i18n;
    }
}
