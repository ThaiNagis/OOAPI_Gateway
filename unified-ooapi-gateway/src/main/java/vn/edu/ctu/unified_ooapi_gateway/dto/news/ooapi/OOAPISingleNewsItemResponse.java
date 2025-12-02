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
public class OOAPISingleNewsItemResponse {
    // KhÃ´ng dÃ¹ng @JsonUnwrapped - giá»¯ structure nested Ä‘á»ƒ cÃ³ 2 ext riÃªng biá»‡t
    private OOAPINewsItem newsItem;
    
    private Map<String, Object> ext; // ext ngoÃ i cÃ¹ng cá»§a response
}
