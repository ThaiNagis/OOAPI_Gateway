package vn.edu.ctu.unified_ooapi_gateway.dto.offering.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Group {
    private String groupId;
    private PrimaryCode primaryCode;
    private String groupType;
    private List<LocalizedString> name;
    private List<LocalizedString> description;
    private String startDate;
    private String endDate;
    private Integer personCount;
    private List<Code> otherCodes;
    private List<Consumer> consumers;
    private String organization;
    private Map<String, Object> ext;
}
