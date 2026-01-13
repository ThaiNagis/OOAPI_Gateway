package vn.edu.ctu.organizations_gateway.dto.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayOrganizationResponse {
    private List<LiferayOrganization> items;
    private Integer page;
    private Integer pageSize;
    private Integer lastPage;
    private Integer totalCount;
}