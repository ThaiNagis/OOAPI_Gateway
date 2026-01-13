package vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi;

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
    private List<OOAPIAddress> addresses; // Danh sÃ¡ch Ä‘á»‹a chá»‰ Ä‘Ã£ Ä‘Æ°á»£c gá»™p
    private String link; // Cáº§n thÃªm thá»§ cÃ´ng náº¿u cÃ³
    private String logo; // Cáº§n thÃªm thá»§ cÃ´ng náº¿u cÃ³
    private List<Code> otherCodes;
    private String parent; // Liferay parentOrganizationERC
    private List<String> children; // Sáº½ Ä‘á»ƒ rá»—ng vÃ¬ Liferay khÃ´ng cung cáº¥p trá»±c tiáº¿p
    private List<Consumer> consumers;
    private Map<String, Object> ext;
}