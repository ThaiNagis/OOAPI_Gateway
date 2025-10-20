package vn.edu.ctu.rooms_gateway.dto.ooapi;

import lombok.Builder;
import lombok.Data;
import java.util.Map;

@Data
@Builder
public class Consumer {
    private String consumerKey;
    private Map<String, Object> additionalAttributes;
}
