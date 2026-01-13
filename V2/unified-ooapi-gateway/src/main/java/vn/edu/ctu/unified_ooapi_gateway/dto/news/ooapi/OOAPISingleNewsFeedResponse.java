package vn.edu.ctu.unified_ooapi_gateway.dto.news.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.ALWAYS)
public class OOAPISingleNewsFeedResponse {
    // KhÃ´ng dÃ¹ng @JsonUnwrapped - giá»¯ structure nested
    private OOAPINewsFeed newsFeed;
    
    private Map<String, Object> ext; // ext ngoÃ i cÃ¹ng cá»§a response
}
