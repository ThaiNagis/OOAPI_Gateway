package vn.edu.ctu.unified_ooapi_gateway.dto.association.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

/**
 * Generic DTO for Liferay Result List Response (Program/Course/Component)
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayResultResponse<T> {
    private List<T> items;
    private int page;
    private int pageSize;
    private int totalCount;
}
