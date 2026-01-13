package vn.edu.ctu.unified_ooapi_gateway.service.association;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.association.liferay.*;
import vn.edu.ctu.unified_ooapi_gateway.dto.association.ooapi.*;

/**
 * Main service for Association operations - coordinates between Liferay and Transform services
 */
@Slf4j
@Service("associationAssociationService")
@RequiredArgsConstructor
public class AssociationService {

    private final LiferayService liferayService;
    private final TransformService transformService;

    /**
     * Get association by ID and convert to OOAPI format
     * 
     * @param associationId The Liferay association ID (can be numeric ID, ERC UUID, or associationID)
     * @param requestedType Optional association type filter
     */
    public Mono<AssociationResponse> getAssociationById(String associationId, String requestedType) {
        log.info("Processing request for association ID: {} with type filter: {}", associationId, requestedType);
        
        // Determine if it's a numeric ID, ERC (UUID), or associationID
        Mono<LiferayAssociationDTO> associationMono;
        if (isNumeric(associationId)) {
            // It's a numeric ID
            associationMono = liferayService.getAssociation(Long.parseLong(associationId));
        } else if (isUUID(associationId)) {
            // It's an ERC (UUID)
            associationMono = liferayService.getAssociationByERC(associationId);
        } else {
            // It's an associationID (custom string like "LK_course")
            associationMono = liferayService.getAssociationByAssociationID(associationId);
        }
        
        return associationMono
                .flatMap(association -> {
                    String associationType = extractAssociationType(association);
                    log.debug("Association type from Liferay: {}", associationType);
                    
                    // Log warning if requested type doesn't match, but continue processing
                    if (requestedType != null && !requestedType.isEmpty()) {
                        if (!requestedType.equalsIgnoreCase(associationType)) {
                            log.warn("Requested type '{}' does not match actual type '{}' - ignoring filter and returning data", requestedType, associationType);
                        }
                    }
                    
                    return fetchResultByType(association.getId(), associationType)
                            .map(result -> transformService.transformAssociation(association, result))
                            .defaultIfEmpty(transformService.transformAssociation(association, null));
                })
                .doOnSuccess(result -> {
                    if (result != null) {
                        log.info("Successfully processed association: {}", associationId);
                    }
                })
                .doOnError(error -> log.error("Error processing association {}: {}", associationId, error.getMessage()));
    }
    
    /**
     * Check if string is numeric
     */
    private boolean isNumeric(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        try {
            Long.parseLong(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Check if string is UUID format
     */
    private boolean isUUID(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        // UUID format: xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx
        return str.matches("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$");
    }

    /**
     * Fetch result based on association type
     */
    private Mono<Result> fetchResultByType(Long associationId, String associationType) {
        return switch (associationType) {
            case "programOfferingAssociation" -> 
                liferayService.getProgramResult(associationId)
                    .map(transformService::transformProgramResult);
                    
            case "courseOfferingAssociation", "CourseOfferingAssociation" -> 
                liferayService.getCourseResult(associationId)
                    .map(transformService::transformCourseResult);
                    
            case "componentOfferingAssociation" -> 
                liferayService.getComponentResult(associationId)
                    .map(transformService::transformComponentResult);
                    
            default -> {
                log.warn("Unknown association type: {}", associationType);
                yield Mono.empty();
            }
        };
    }

    /**
     * Extract association type key from Liferay DTO
     */
    private String extractAssociationType(LiferayAssociationDTO association) {
        if (association.getAssociationType() != null) {
            return association.getAssociationType().get("key");
        }
        return null;
    }

    /**
     * Create association via OOAPI
     * 
     * @param request The OOAPI association creation request
     * @return OOAPI formatted association response
     */
    public Mono<AssociationResponse> createAssociation(AssociationRequest request) {
        log.info("Creating association: {}", request.getAssociationId());
        
        // Transform OOAPI request to Liferay create request
        LiferayAssociationCreateRequest liferayRequest = transformService.transformAssociationCreateRequest(request);
        
        // Create association in Liferay
        return liferayService.createAssociation(liferayRequest)
                .flatMap(createdAssociation -> {
                    // If result is present, create the corresponding result
                    if (request.getResult() != null) {
                        return createResultForAssociation(createdAssociation, request.getResult())
                                .map(result -> transformService.transformAssociation(createdAssociation, result))
                                .defaultIfEmpty(transformService.transformAssociation(createdAssociation, null));
                    } else {
                        return Mono.just(transformService.transformAssociation(createdAssociation, null));
                    }
                })
                .doOnSuccess(result -> log.info("Successfully created association: {}", request.getAssociationId()))
                .doOnError(error -> log.error("Error creating association {}: {}", request.getAssociationId(), error.getMessage()));
    }
    
    /**
     * Create result based on association type
     */
    private Mono<Result> createResultForAssociation(LiferayAssociationDTO association, Result ooapiResult) {
        String associationType = extractAssociationType(association);
        
        return switch (associationType) {
            case "programOfferingAssociation" -> 
                liferayService.createProgramResult(transformService.transformProgramResultCreateRequest(association, ooapiResult))
                    .map(transformService::transformProgramResult);
                    
            case "courseOfferingAssociation", "CourseOfferingAssociation" -> 
                liferayService.createCourseResult(transformService.transformCourseResultCreateRequest(association, ooapiResult))
                    .map(transformService::transformCourseResult);
                    
            case "componentOfferingAssociation" -> 
                liferayService.createComponentResult(transformService.transformComponentResultCreateRequest(association, ooapiResult))
                    .map(transformService::transformComponentResult);
                    
            default -> {
                log.warn("Unknown association type for result creation: {}", associationType);
                yield Mono.empty();
            }
        };
    }
}
