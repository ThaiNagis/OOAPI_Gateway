package vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.liferay;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LiferayProgramResponse {
    private List<LiferayProgram> items;
    private Integer page;
    private Integer pageSize;
    private Integer lastPage;
    private Integer totalCount;
}
