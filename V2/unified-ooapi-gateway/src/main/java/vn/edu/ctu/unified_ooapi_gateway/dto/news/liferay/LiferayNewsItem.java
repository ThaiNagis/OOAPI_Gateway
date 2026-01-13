package vn.edu.ctu.unified_ooapi_gateway.dto.news.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayNewsItem {
    private Long id;
    private String externalReferenceCode;
    private String name;
    private String content;
    private String newsItemID;
    private Map<String, String> newsItemType; // Picklist (key, name)
    private String image;
    private String link;
    private String authors;
    private String validFrom;
    private String validUntil;
    private String lastModified;
    private String dateCreated;
    private String dateModified;
    private Map<String, Object> status;
    private Map<String, Object> creator;
    
    // Relation fields
    private String newsItemsERC;
    private Long r_newsItems_c_newsFeedId;
    private String r_newsItems_c_newsFeedERC;
}
