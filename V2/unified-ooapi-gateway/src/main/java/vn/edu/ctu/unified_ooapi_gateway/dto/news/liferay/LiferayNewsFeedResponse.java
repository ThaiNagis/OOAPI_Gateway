package vn.edu.ctu.unified_ooapi_gateway.dto.news.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayNewsFeedResponse {
    private List<LiferayNewsFeed> items;
    private Integer page;
    private Integer pageSize;
    private Integer lastPage;
    private Integer totalCount;
    // Bá» qua facets vÃ  actions náº¿u khÃ´ng cáº§n
}
