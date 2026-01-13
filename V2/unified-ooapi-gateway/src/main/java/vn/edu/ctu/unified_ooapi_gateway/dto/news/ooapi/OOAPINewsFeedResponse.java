package vn.edu.ctu.unified_ooapi_gateway.dto.news.ooapi;

import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class OOAPINewsFeedResponse {
    private Integer pageSize;
    private Integer pageNumber;
    private Boolean hasPreviousPage;
    private Boolean hasNextPage;
    private Integer totalPages;
    private List<OOAPINewsFeed> items;
    private Map<String, Object> ext;
}
