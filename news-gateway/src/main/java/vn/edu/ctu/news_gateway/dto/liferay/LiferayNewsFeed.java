package vn.edu.ctu.news_gateway.dto.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true) // Bỏ qua các trường không cần thiết trong JSON
public class LiferayNewsFeed {
    private Long id;
    private String externalReferenceCode;
    private String name;
    private String description;
    private String newsFeedID; // Trường mã tin tức tùy chỉnh
    private Map<String, String> newsFeedType; // Picklist dạng Map (key, name)
    private String dateCreated;
    private String dateModified;
    private Map<String, Object> status;
    private Map<String, Object> creator;
}
