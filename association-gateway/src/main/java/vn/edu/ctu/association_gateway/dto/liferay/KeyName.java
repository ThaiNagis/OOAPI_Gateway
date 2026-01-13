package vn.edu.ctu.association_gateway.dto.liferay;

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