package vn.edu.ctu.unified_ooapi_gateway.dto.person.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

/**
 * Error response for 400 Bad Request
 * Based on OOAPI v5 specification (application/problem+json)
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {
    private String status; // required - HTTP status code
    private String title; // required - short, human-readable summary
    private String detail; // optional - human-readable explanation
}
