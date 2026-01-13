package vn.edu.ctu.unified_ooapi_gateway.dto.news.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder // DÃ¹ng Builder Pattern Ä‘á»ƒ dá»… táº¡o Ä‘á»‘i tÆ°á»£ng
@JsonInclude(JsonInclude.Include.ALWAYS) // LuÃ´n include táº¥t cáº£ fields, ká»ƒ cáº£ null/empty
public class OOAPINewsFeed {
    private String newsFeedId; // Ãnh xáº¡ tá»« externalReferenceCode hoáº·c id
    private String newsFeedType; // Ãnh xáº¡ tá»« newsFeedType.key
    private List<LocalizedString> name; // Danh sÃ¡ch tÃªn Ä‘a ngÃ´n ngá»¯
    private List<LocalizedString> description; // Danh sÃ¡ch mÃ´ táº£ Ä‘a ngÃ´n ngá»¯
    private List<Consumer> consumers; // CÃ³ thá»ƒ Ä‘á»ƒ rá»—ng
    private Map<String, Object> ext; // TrÆ°á»ng má»Ÿ rá»™ng, Ä‘á»ƒ rá»—ng
}
