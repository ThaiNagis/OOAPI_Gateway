package vn.edu.ctu.person_gateway.dto.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayGeolocation {
    private Double latitude;
    private Double longtituede; // Giữ nguyên lỗi chính tả của Liferay
}