package vn.edu.ctu.unified_ooapi_gateway.controller.person;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.person.ooapi.*;
import vn.edu.ctu.unified_ooapi_gateway.service.person.LiferayService;
import vn.edu.ctu.unified_ooapi_gateway.service.person.TransformService;

@Slf4j
@RestController
@RequestMapping("/api/ooapi")
@RequiredArgsConstructor
public class PersonController {

    private final TransformService transformService;
    private final LiferayService liferayService;

    /**
     * GET http://localhost:9101/api/ooapi/persons
     * 
     * Query Parameters:
     * - primaryCode: Filter by person's primary code (personId)
     * - pageSize: Number of items per page (default: 10)
     * - pageNumber: Page number (starts from 1)
     * - consumer: Consumer key for filtering
     * - q: Search query (searches across name fields)
     * - affiliations: Filter by affiliation type (e.g., "student", "employee", "guest")
     * - sort: Sort order (e.g., "surname", "-givenName")
     * 
     * Example: GET /api/ooapi/persons?pageSize=20&pageNumber=1&affiliations=student&sort=surname
     */
    @GetMapping(value = "/persons", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<OOAPIPersonResponse> getPersons(
            @org.springframework.web.bind.annotation.RequestParam(required = false) String primaryCode,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Integer pageSize,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Integer pageNumber,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String consumer,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String q,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String affiliations,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String sort) {
        
        log.info("=== Received GET request for /api/ooapi/persons ===");
        log.info("Query params - primaryCode: {}, pageSize: {}, pageNumber: {}, consumer: {}, q: {}, affiliations: {}, sort: {}", 
                 primaryCode, pageSize, pageNumber, consumer, q, affiliations, sort);
        
        return transformService.transformToOOAPI(primaryCode, pageSize, pageNumber, consumer, q, affiliations, sort)
                .doOnSuccess(resp -> log.info("âœ… Returned {} persons.", resp.getItems().size()))
                .doOnError(e -> log.error("âŒ Error getting persons", e));
    }
    
    /**
     * GET http://localhost:9101/api/ooapi/persons/{personId}
     * 
     * Path Parameter:
     * - personId: Person ID (cÃ³ thá»ƒ lÃ  sá»‘ nhÆ° "44265" hoáº·c string nhÆ° "B2014603")
     * 
     * Responses:
     * - 200 OK: Person found
     * - 404 Not Found: Person not found
     * 
     * Example: GET /api/ooapi/persons/B2014603
     */
    @GetMapping(value = "/persons/{personId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<Object>> getPersonById(@PathVariable String personId) {
        log.info("=== Received GET request for /api/ooapi/persons/{} ===", personId);
        
        return transformService.getPersonByIdFromOOAPI(personId)
            .map(person -> {
                log.info("âœ… Person found: {}", personId);
                return ResponseEntity.ok((Object) person);
            })
            .onErrorResume(e -> {
                log.error("âŒ Error getting person {}: {}", personId, e.getMessage());
                ErrorResponse errorResponse = ErrorResponse.builder()
                    .status("404")
                    .title("Not Found")
                    .detail("Person not found: " + personId)
                    .build();
                return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .contentType(MediaType.valueOf("application/problem+json"))
                    .body((Object) errorResponse));
            });
    }
    
    /**
     * GET http://localhost:9101/api/ooapi/persons/{personId}/associations
     * 
     * Path Parameter:
     * - personId: Person ID (externalReferenceCode)
     * 
     * Query Parameters:
     * - pageSize: Number of items per page (default: 10, enum: 10, 20, 50, 100, 250)
     * - pageNumber: Page number (starts from 1)
     * - consumer: Consumer key for filtering
     * - associationType: Filter by association type (programOffering, courseOffering, componentOffering)
     * - role: Filter by role (student, lecturer, teachingAssistant, coordinator, guest)
     * - state: Filter by state (pending, canceled, denied, associated, queued)
     * - resultState: Filter by result state (inProgress, postponed, completed, queued)
     * - sort: Sort order (default: associationId, can use -associationId for descending)
     * 
     * Example: GET /api/ooapi/persons/650801df-f4dd-43da-4efa-c954050b8c07/associations?role=student&state=associated
     */
    @GetMapping(value = "/persons/{personId}/associations", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<Object>> getPersonAssociations(
            @PathVariable String personId,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(required = false, defaultValue = "1") Integer pageNumber,
            @RequestParam(required = false) String consumer,
            @RequestParam(required = false) String associationType,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String state,
            @RequestParam(name = "result-state", required = false) String resultState,
            @RequestParam(required = false) String sort) {
        
        log.info("=== Received GET request for /api/ooapi/persons/{}/associations ===", personId);
        log.info("Query params - pageSize: {}, pageNumber: {}, consumer: {}, associationType: {}, role: {}, state: {}, resultState: {}, sort: {}", 
                 pageSize, pageNumber, consumer, associationType, role, state, resultState, sort);
        
        return transformService.getPersonAssociations(personId, pageSize, pageNumber, consumer, 
                                                      associationType, role, state, resultState, sort)
            .map(response -> {
                log.info("âœ… Returned {} associations", response.getItems().size());
                return ResponseEntity.ok((Object) response);
            })
            .onErrorResume(e -> {
                log.error("âŒ Error getting associations for person {}: {}", personId, e.getMessage());
                ErrorResponse errorResponse = ErrorResponse.builder()
                    .status("404")
                    .title("Not Found")
                    .detail("Associations not found for person: " + personId)
                    .build();
                return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .contentType(MediaType.valueOf("application/problem+json"))
                    .body((Object) errorResponse));
            });
    }
    
    /**
     * GET http://localhost:9101/api/ooapi/persons/{personId}/groups
     * 
     * Path Parameter:
     * - personId: Person ID (externalReferenceCode or numeric ID)
     * 
     * Query Parameters:
     * - pageSize: Number of items per page (default: 10, enum: 10, 20, 50, 100, 250)
     * - pageNumber: Page number (starts from 1)
     * - consumer: Consumer key for filtering
     * - q: Search query (searches name, abbreviation, description)
     * - groupType: Filter by group type (learning group, class, team)
     * - sort: Sort order (name, groupId, startDate, -name, -groupId, -startDate)
     * 
     * Example: GET /api/ooapi/persons/650801df-f4dd-43da-4efa-c954050b8c07/groups?groupType=learning%20group&sort=name
     */
    @GetMapping(value = "/persons/{personId}/groups", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<Object>> getPersonGroups(
            @PathVariable String personId,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(required = false, defaultValue = "1") Integer pageNumber,
            @RequestParam(required = false) String consumer,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String groupType,
            @RequestParam(required = false) String sort) {
        
        log.info("=== Received GET request for /api/ooapi/persons/{}/groups ===", personId);
        log.info("Query params - pageSize: {}, pageNumber: {}, consumer: {}, q: {}, groupType: {}, sort: {}", 
                 pageSize, pageNumber, consumer, q, groupType, sort);
        
        return transformService.getPersonGroups(personId, pageSize, pageNumber, consumer, q, groupType, sort)
            .map(response -> {
                log.info("âœ… Returned {} groups", response.getItems().size());
                return ResponseEntity.ok((Object) response);
            })
            .onErrorResume(e -> {
                log.error("âŒ Error getting groups for person {}: {}", personId, e.getMessage());
                ErrorResponse errorResponse = ErrorResponse.builder()
                    .status("404")
                    .title("Not Found")
                    .detail("Groups not found for person: " + personId)
                    .build();
                return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .contentType(MediaType.valueOf("application/problem+json"))
                    .body((Object) errorResponse));
            });
    }
    
    /**
     * POST http://localhost:9101/api/ooapi/persons
     * 
     * Request Body: OOAPIPersonRequest (OOAPI format)
     * 
     * Responses:
     * - 201 Created: Person created successfully
     * - 400 Bad Request: Invalid request data
     * 
     * Example request body:
     * {
     *   "primaryCode": {"codeType": "identifier", "code": "B2110999"},
     *   "givenName": "John",
     *   "surname": "Doe",
     *   "displayName": "John Doe",
     *   "activeEnrollment": true,
     *   "affiliations": ["student"],
     *   "mail": "john.doe@example.com"
     * }
     */
    @PostMapping(value = "/persons", 
                 consumes = MediaType.APPLICATION_JSON_VALUE,
                 produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<Object>> createPerson(@RequestBody OOAPIPersonRequest request) {
        log.info("=== Received POST request for /api/ooapi/persons ===");
        log.debug("Request body: {}", request);
        
        // Validate required fields
        String validationError = validatePersonRequest(request);
        if (validationError != null) {
            log.warn("âš ï¸ Validation failed: {}", validationError);
            ErrorResponse errorResponse = ErrorResponse.builder()
                .status("400")
                .title("Bad Request")
                .detail(validationError)
                .build();
            return Mono.just(ResponseEntity.badRequest()
                .contentType(MediaType.valueOf("application/problem+json"))
                .body(errorResponse));
        }
        
        // Create person
        return transformService.createPersonFromOOAPI(request)
            .map(response -> {
                log.info("âœ… Person created successfully: {}", response.getPersonId());
                return ResponseEntity.status(HttpStatus.CREATED).body((Object) response);
            })
            .onErrorResume(e -> {
                log.error("âŒ Error creating person: {}", e.getMessage(), e);
                ErrorResponse errorResponse = ErrorResponse.builder()
                    .status("400")
                    .title("Bad Request")
                    .detail("Failed to create person: " + e.getMessage())
                    .build();
                return Mono.just(ResponseEntity.badRequest()
                    .contentType(MediaType.valueOf("application/problem+json"))
                    .body((Object) errorResponse));
            });
    }

    /**
     * Validate required fields theo OOAPI specification
     */
    private String validatePersonRequest(OOAPIPersonRequest request) {
        if (request.getPrimaryCode() == null || request.getPrimaryCode().getCode() == null) {
            return "primaryCode is required";
        }
        if (request.getGivenName() == null || request.getGivenName().isEmpty()) {
            return "givenName is required";
        }
        if (request.getSurname() == null || request.getSurname().isEmpty()) {
            return "surname is required";
        }
        if (request.getDisplayName() == null || request.getDisplayName().isEmpty()) {
            return "displayName is required";
        }
        if (request.getActiveEnrollment() == null) {
            return "activeEnrollment is required";
        }
        if (request.getAffiliations() == null || request.getAffiliations().isEmpty()) {
            return "affiliations is required and must not be empty";
        }
        if (request.getMail() == null || request.getMail().isEmpty()) {
            return "mail is required";
        }
        
        // Validate affiliations values
        for (String affiliation : request.getAffiliations()) {
            if (!affiliation.equals("student") && 
                !affiliation.equals("employee") && 
                !affiliation.equals("guest")) {
                return "affiliations must contain only: student, employee, guest";
            }
        }
        
        return null; // No errors
    }
    
    // Debug endpoint
    @GetMapping("/debug/liferay-persons")
    public Mono<String> debugLiferay() {
        return liferayService.getPersons().map(Object::toString);
    }
}