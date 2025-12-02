package vn.edu.ctu.unified_ooapi_gateway.dto.association.liferay;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/**
 * Permission for Liferay objects
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Permission {
    private List<String> actionIds;
    private String roleName;
}