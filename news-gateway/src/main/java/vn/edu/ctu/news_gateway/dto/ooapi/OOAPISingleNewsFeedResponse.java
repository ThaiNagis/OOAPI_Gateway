package vn.edu.ctu.news_gateway.dto.ooapi;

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
    // Không dùng @JsonUnwrapped - giữ structure nested
    private OOAPINewsFeed newsFeed;
    
    private Map<String, Object> ext; // ext ngoài cùng của response
}
