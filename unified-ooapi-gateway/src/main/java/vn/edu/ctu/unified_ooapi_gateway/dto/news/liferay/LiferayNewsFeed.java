package vn.edu.ctu.unified_ooapi_gateway.dto.news.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true) // Bá» qua cÃ¡c trÆ°á»ng khÃ´ng cáº§n thiáº¿t trong JSON
public class LiferayNewsFeed {
    private Long id;
    private String externalReferenceCode;
    private String name;
    private String description;
    private String newsFeedID; // TrÆ°á»ng mÃ£ tin tá»©c tÃ¹y chá»‰nh
    private Map<String, String> newsFeedType; // Picklist dáº¡ng Map (key, name)
    private String dateCreated;
    private String dateModified;
    private Map<String, Object> status;
    private Map<String, Object> creator;
}
