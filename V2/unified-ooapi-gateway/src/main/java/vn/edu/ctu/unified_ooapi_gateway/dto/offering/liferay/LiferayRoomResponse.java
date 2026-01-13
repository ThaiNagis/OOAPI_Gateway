package vn.edu.ctu.unified_ooapi_gateway.dto.offering.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayRoomResponse {
    private List<LiferayRoom> items = new ArrayList<>();
    private Integer page;
    private Integer pageSize;
    private Integer totalCount;
}
