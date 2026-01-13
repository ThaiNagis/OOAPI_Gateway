package vn.edu.ctu.group_gateway.dto.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL) // Không hiển thị các trường null trong JSON
public class OOAPIGroup {
    private String groupId;
    private PrimaryCode primaryCode;
    private String groupType;
    private List<LocalizedString> name;
    private List<LocalizedString> description;
    private String startDate; // "yyyy-MM-dd"
    private String endDate; // "yyyy-MM-dd"
    private Integer personCount;
    private List<Code> otherCodes;
    private List<Consumer> consumers;
    private String organization; // ERC của Organization
    private Map<String, Object> ext;
}