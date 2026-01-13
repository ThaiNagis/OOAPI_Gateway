package vn.edu.ctu.program_gateway.dto.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayGeolocation {
    private Long id;
    private Double latitude;
    private Double longtituede; // Lỗi chính tả từ Liferay
}