package vn.edu.ctu.unified_ooapi_gateway.controller.association;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import vn.edu.ctu.unified_ooapi_gateway.dto.association.ooapi.AssociationRequest;
import vn.edu.ctu.unified_ooapi_gateway.dto.association.ooapi.AssociationResponse;
import vn.edu.ctu.unified_ooapi_gateway.service.association.AssociationService;

import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller for OOAPI Association endpoints
 * Supports both /association and /associations paths
 */
@Slf4j
@RestController
@RequestMapping({"/api/ooapi/association", "/api/ooapi/associations"})
@RequiredArgsConstructor
public class AssociationController {

    private final AssociationService associationService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * GET /association
     * List all associations or get association info
     * 
     * @param associationType Optional query parameter to filter by association type
     * @return OOAPI formatted response
     */
    @GetMapping
    public ResponseEntity<String> listAssociations(
            @RequestParam(required = false) String associationType) {
        
        log.info("GET /association - Request received with type: {}", associationType);
        
        return ResponseEntity.ok("{\"message\": \"Association endpoint is available. Use POST to create association or GET /{id} to retrieve.\"}");
    }

    /**
     * GET /association/{associationId}
     * Retrieve association by ID in OOAPI format
     * 
     * @param associationId The association ID (can be numeric ID or ERC UUID)
     * @param associationType Optional query parameter to filter by association type
     * @return OOAPI formatted association response
     */
    @GetMapping("/{associationId}")
    public ResponseEntity<AssociationResponse> getAssociationById(
            @PathVariable String associationId,
            @RequestParam(required = false) String associationType) {
        
        log.info("GET /association/{} - Request received with type: {}", associationId, associationType);
        
        try {
            AssociationResponse response = associationService.getAssociationById(associationId, associationType).block();
            if (response != null) {
                log.info("GET /association/{} - Successfully returned", associationId);
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            log.error("GET /association/{} - Error: {}", associationId, e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * POST /association
     * Create a new association via OOAPI
     * 
     * @param request The association creation request
     * @return OOAPI formatted association response
     */
    @PostMapping
    public ResponseEntity<?> createAssociation(@RequestBody AssociationRequest request) {
        
        log.info("POST /association - Request received: {}", request);
        
        try {
            AssociationResponse response = associationService.createAssociation(request).block();
            log.info("POST /association - Successfully created association: {}", request.getAssociationId());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("POST /association - Error creating association: {}", e.getMessage(), e);
            
            // Extract error details from WebClientResponseException
            if (e.getCause() instanceof WebClientResponseException webClientEx) {
                String errorBody = webClientEx.getResponseBodyAsString();
                log.error("Liferay error response: {}", errorBody);
                
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "Failed to create association");
                errorResponse.put("message", extractErrorMessage(errorBody));
                errorResponse.put("associationId", request.getAssociationId());
                errorResponse.put("details", errorBody);
                
                return ResponseEntity.status(webClientEx.getStatusCode()).body(errorResponse);
            } else if (e instanceof RuntimeException && e.getMessage() != null && e.getMessage().contains("Liferay API error")) {
                // Handle our custom wrapped errors
                String errorMsg = e.getMessage().replace("Liferay API error: ", "");
                log.debug("Raw error message from Liferay: {}", errorMsg);
                
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "Liferay API Error");
                errorResponse.put("message", extractErrorMessage(errorMsg));
                errorResponse.put("associationId", request.getAssociationId());
                errorResponse.put("details", errorMsg);
                
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            }
            
            // Generic error
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Internal server error");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("associationId", request.getAssociationId());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    /**
     * Extract user-friendly error message from Liferay error response
     */
    private String extractErrorMessage(String errorBody) {
        try {
            // Try to parse as JSON and extract "title" field
            JsonNode jsonNode = objectMapper.readTree(errorBody);
            if (jsonNode.has("title")) {
                return jsonNode.get("title").asText();
            }
            
            // Fallback: return status or whole body
            if (jsonNode.has("status")) {
                return "Error: " + jsonNode.get("status").asText();
            }
            
            return errorBody;
        } catch (Exception e) {
            // If not JSON, try manual extraction
            if (errorBody != null && errorBody.contains("\"title\"")) {
                try {
                    int titleKeyIndex = errorBody.indexOf("\"title\"");
                    int colonIndex = errorBody.indexOf(":", titleKeyIndex);
                    int valueStart = errorBody.indexOf("\"", colonIndex) + 1;
                    int valueEnd = errorBody.indexOf("\"", valueStart);
                    
                    if (valueEnd > valueStart) {
                        return errorBody.substring(valueStart, valueEnd);
                    }
                } catch (Exception ex) {
                    log.error("Error extracting title manually", ex);
                }
            }
            
            return errorBody != null && !errorBody.isEmpty() ? errorBody : "Unknown error";
        }
    }
}
