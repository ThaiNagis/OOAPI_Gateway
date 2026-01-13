package vn.edu.ctu.unified_ooapi_gateway.dto.news.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.ALWAYS)
public class OOAPINewsItem {
    private String newsItemId;
    private String newsItemType;
    private List<LocalizedString> name;
    private List<String> authors;
    private String image;
    private String link;
    private List<LocalizedString> content;
    private List<String> newsFeeds; // List of newsFeed IDs
    private String validFrom;
    private String validUntil;
    private String lastModified;
    private List<Consumer> consumers;
    private Map<String, Object> ext;
}
