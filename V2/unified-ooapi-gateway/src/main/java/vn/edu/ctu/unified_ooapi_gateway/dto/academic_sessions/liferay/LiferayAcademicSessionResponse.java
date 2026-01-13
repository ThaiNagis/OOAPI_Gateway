package vn.edu.ctu.unified_ooapi_gateway.dto.academic_sessions.liferay;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties
public class LiferayAcademicSessionResponse {
    private List<LiferayAcademicSession> items;
    private Integer page;
    private Integer pageSize;
    private Integer lastPage;
    private Integer totalCount;
    private List<Object> facets;
    private Map<String, Object> actions;
}
