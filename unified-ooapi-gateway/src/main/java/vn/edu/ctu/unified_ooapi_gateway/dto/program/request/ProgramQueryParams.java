package vn.edu.ctu.unified_ooapi_gateway.dto.program.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Query parameters cho endpoint GET /programs theo chuẩn OOAPI
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProgramQueryParams {
    
    /**
     * The primaryCode of the requested item.
     * This is often the source identifier as defined by the institution.
     */
    private String primaryCode;
    
    /**
     * The number of items per page (default: 10)
     * Enum: 10, 20, 50, 100, 250
     */
    @Builder.Default
    private Integer pageSize = 10;
    
    /**
     * The page number to get. Page numbers start at 1 (default: 1)
     */
    @Builder.Default
    private Integer pageNumber = 1;
    
    /**
     * Request entities meant for a specific consumer.
     * This query parameter is independent from the consumers attribute.
     */
    private String consumer;
    
    /**
     * Filter by items having a name, abbreviation or description 
     * containing the given search term (exact partial match, case insensitive)
     */
    private String q;
    
    /**
     * Filter by teachingLanguage, which is a string describing the main teaching language.
     * Should be a three-letter language code as specified by ISO 639-2.
     * Example: teachingLanguage=nld
     */
    private String teachingLanguage;
    
    /**
     * Filter by program type
     * Enum: "program", "minor", "honours", "specialisation", "track"
     */
    private String programType;
    
    /**
     * Filter by qualificationAwarded
     * Enum: "AD", "BA", "BSc", "LLB", "MA", "MSc", "LLM", "PhD", "None"
     */
    private String qualificationAwarded;
    
    /**
     * Filter by levelOfQualification
     * Enum: "1", "2", "3", "4", "4+", "5", "6", "7", "8"
     */
    private String levelOfQualification;
    
    /**
     * Filter by sector
     * Enum: "secondary vocational education", "higher professional education", "university education"
     */
    private String sector;
    
    /**
     * Filter by fieldsOfStudy
     */
    private String fieldsOfStudy;
    
    /**
     * Sort by one or more attributes, the default is ascending.
     * Prefixing the attribute with a minus sign - allows for descending sort.
     * Examples: [ATTR] | -ATTR | ATTR1,-ATTR2]
     * Items Enum: "programId", "name", "-programId", "-name"
     */
    private String[] sort;
}
