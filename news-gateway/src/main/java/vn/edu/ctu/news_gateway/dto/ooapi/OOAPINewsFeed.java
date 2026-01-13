package vn.edu.ctu.news_gateway.dto.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder // Dùng Builder Pattern để dễ tạo đối tượng
@JsonInclude(JsonInclude.Include.ALWAYS) // Luôn include tất cả fields, kể cả null/empty
public class OOAPINewsFeed {
    private String newsFeedId; // Ánh xạ từ externalReferenceCode hoặc id
    private String newsFeedType; // Ánh xạ từ newsFeedType.key
    private List<LocalizedString> name; // Danh sách tên đa ngôn ngữ
    private List<LocalizedString> description; // Danh sách mô tả đa ngôn ngữ
    private List<Consumer> consumers; // Có thể để rỗng
    private Map<String, Object> ext; // Trường mở rộng, để rỗng
}
