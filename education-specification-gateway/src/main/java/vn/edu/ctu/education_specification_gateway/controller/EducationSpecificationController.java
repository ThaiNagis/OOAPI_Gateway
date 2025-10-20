package vn.edu.ctu.education_specification_gateway.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import vn.edu.ctu.education_specification_gateway.dto.ooapi.OOAPIEducationSpecificationResponse;
import vn.edu.ctu.education_specification_gateway.dto.ooapi.OOAPIEducationSpecification;
import vn.edu.ctu.education_specification_gateway.service.TransformService;

@Slf4j
@RestController
@RequestMapping("/api/ooapi")
@RequiredArgsConstructor
public class EducationSpecificationController {

    private final TransformService transformService;

    /**
     * GET http://localhost:9092/api/ooapi/educationspecifications
     */
    @GetMapping("/educationspecifications")
    public Mono<OOAPIEducationSpecificationResponse> getEducationSpecifications() {
        log.info("=== Received GET request for /api/ooapi/educationspecifications ===");
        return transformService.transformToOOAPI()
                .doOnSuccess(response -> log.info("✅ Successfully transformed and returned {} items.", response.getItems().size()));
    }

    @GetMapping("/educationspecifications/{id}")
    public Mono<OOAPIEducationSpecification> getEducationSpecificationById(@org.springframework.web.bind.annotation.PathVariable("id") Long id) {
        log.info("=== Received GET request for /api/ooapi/educationspecifications/{} ===", id);
        return transformService.transformEducationSpecificationById(id)
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("Education specification {} not found", id);
                    return Mono.error(new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
                }));
    }
}