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
public class OOAPISingleNewsItemResponse {
    // Không dùng @JsonUnwrapped - giữ structure nested để có 2 ext riêng biệt
    private OOAPINewsItem newsItem;
    
    private Map<String, Object> ext; // ext ngoài cùng của response
}
