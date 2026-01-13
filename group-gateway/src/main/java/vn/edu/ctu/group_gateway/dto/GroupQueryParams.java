package vn.edu.ctu.group_gateway.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;

/**
 * Query parameters for GET /groups and GET /groups/{groupId}/persons
 * Theo chuẩn OOAPI
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupQueryParams {
    
    /**
     * Primary code để filter groups
     * The primaryCode of the requested item
     */
    private String primaryCode;
    
    /**
     * Page size (số lượng items mỗi trang)
     * Default: 10 (for groups), 20 (for persons)
     * Enum: 10, 20, 50, 100, 250
     */
    private Integer pageSize;
    
    /**
     * Page number (bắt đầu từ 1)
     * Default: 1
     */
    private Integer pageNumber;
    
    /**
     * Consumer key để filter
     * VD: "x-test-consumer"
     */
    private String consumer;
    
    /**
     * Search query - tìm kiếm trong các trường:
     * - For groups: name, abbreviation, description
     * - For persons: givenName, surname, displayName, mail
     */
    private String q;
    
    /**
     * Filter theo group type
     * Enum: "learning group", "class", "team"
     * VD: groupType=learning group
     */
    private String groupType;
    
    /**
     * Filter theo affiliations (student, employee, guest, etc.)
     * VD: "student", "employee"
     */
    private List<String> affiliations;
    
    /**
     * Sort field và direction
     * Format: "field" hoặc "-field" (prefix - for descending)
     * - For groups: groupId, name, startDate, -groupId, -name, -startDate
     * - For persons: surname, givenName, dateOfBirth, -surname, -givenName
     * VD: ["name"], ["-startDate"], ["surname", "-dateOfBirth"]
     * Default: ["name"] for groups, ascending
     */
    private List<String> sort;
}
