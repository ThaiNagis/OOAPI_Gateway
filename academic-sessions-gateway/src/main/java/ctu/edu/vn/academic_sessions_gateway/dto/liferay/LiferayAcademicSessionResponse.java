package ctu.edu.vn.academic_sessions_gateway.dto.liferay;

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
