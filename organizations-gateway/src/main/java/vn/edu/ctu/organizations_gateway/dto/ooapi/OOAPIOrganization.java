package vn.edu.ctu.organizations_gateway.dto.ooapi;

import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class OOAPIOrganization {
    private String organizationId; // Liferay externalReferenceCode
    private PrimaryCode primaryCode; // Liferay primaryCode
    private String organizationType; // Liferay organizationType.key
    private List<LocalizedString> name;
    private String shortName;
    private List<LocalizedString> description;
    private List<OOAPIAddress> addresses; // Danh sách địa chỉ đã được gộp
    private String link; // Cần thêm thủ công nếu có
    private String logo; // Cần thêm thủ công nếu có
    private List<Code> otherCodes;
    private String parent; // Liferay parentOrganizationERC
    private List<String> children; // Sẽ để rỗng vì Liferay không cung cấp trực tiếp
    private List<Consumer> consumers;
    private Map<String, Object> ext;
}