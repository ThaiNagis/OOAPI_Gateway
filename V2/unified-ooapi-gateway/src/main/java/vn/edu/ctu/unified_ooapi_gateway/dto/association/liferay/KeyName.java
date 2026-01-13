package vn.edu.ctu.unified_ooapi_gateway.dto.association.liferay;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Key-Name pair for Liferay enums
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class KeyName {
    private String key;
    private String name;
}