package vn.edu.ctu.unified_ooapi_gateway.dto.group.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL) // KhÃ´ng hiá»ƒn thá»‹ cÃ¡c trÆ°á»ng null trong JSON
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
    private String organization; // ERC cá»§a Organization
    private Map<String, Object> ext;
}