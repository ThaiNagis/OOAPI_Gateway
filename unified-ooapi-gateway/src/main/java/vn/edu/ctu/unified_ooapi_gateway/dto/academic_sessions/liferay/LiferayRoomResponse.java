package vn.edu.ctu.unified_ooapi_gateway.dto.academic_sessions.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayRoomResponse {
    @JsonProperty("items")
    private List<LiferayRoom> items;

    @JsonProperty("page")
    private Integer page;

    @JsonProperty("pageSize")
    private Integer pageSize;

    @JsonProperty("totalCount")
    private Integer totalCount;

    @JsonProperty("lastPage")
    private Integer lastPage;
}
