package main_gateway.main_gateway.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Gateway Information Controller
 * Cung cấp thông tin về các routes và services của gateway
 */
@RestController
@RequestMapping("/gateway")
public class GatewayInfoController {

    @Autowired
    private RouteLocator routeLocator;

    /**
     * GET /gateway/info
     * Lấy thông tin tổng quan về gateway
     */
    @GetMapping(value = "/info", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<Map<String, Object>> getGatewayInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("name", "Main OOAPI Gateway");
        info.put("version", "1.0.0");
        info.put("description", "Central gateway for OOAPI services - aggregates 12 microservices: component, courses, program, academic sessions, buildings, education specification, group, news, offering, organization, person, and room gateways");
        info.put("port", 8888);
        
        Map<String, Object> services = new HashMap<>();
        
        Map<String, Object> componentService = new HashMap<>();
        componentService.put("name", "component-gateway");
        componentService.put("url", "http://localhost:9097");
        componentService.put("description", "Gateway for OOAPI Components");
        componentService.put("endpoints", Arrays.asList(
            "/api/ooapi/components/{componentId}",
            "/api/ooapi/components/{componentId}/offerings"
        ));
        services.put("component-gateway", componentService);
        
        Map<String, Object> coursesService = new HashMap<>();
        coursesService.put("name", "courses-gateway");
        coursesService.put("url", "http://localhost:9096");
        coursesService.put("description", "Gateway for OOAPI Courses");
        coursesService.put("endpoints", Arrays.asList(
            "/api/ooapi/courses",
            "/api/ooapi/courses/{courseId}",
            "/api/ooapi/courses/{courseId}/components",
            "/api/ooapi/courses/{courseId}/offerings"
        ));
        services.put("courses-gateway", coursesService);
        
        Map<String, Object> programService = new HashMap<>();
        programService.put("name", "program-gateway");
        programService.put("url", "http://localhost:9102");
        programService.put("description", "Gateway for OOAPI Programs");
        programService.put("endpoints", Arrays.asList(
            "/api/ooapi/programs",
            "/api/ooapi/programs/{programId}",
            "/api/ooapi/programs/{programId}/programs",
            "/api/ooapi/programs/{programId}/courses",
            "/api/ooapi/programs/{programId}/offerings"
        ));
        services.put("program-gateway", programService);
        
        Map<String, Object> academicSessionsService = new HashMap<>();
        academicSessionsService.put("name", "academic-sessions-gateway");
        academicSessionsService.put("url", "http://localhost:9010");
        academicSessionsService.put("description", "Gateway for OOAPI Academic Sessions");
        academicSessionsService.put("endpoints", Arrays.asList(
            "/api/ooapi/academic-sessions",
            "/api/ooapi/academic-sessions/{academicSessionId}",
            "/api/ooapi/academic-sessions/{academicSessionId}/offerings"
        ));
        services.put("academic-sessions-gateway", academicSessionsService);
        
        Map<String, Object> buildingsService = new HashMap<>();
        buildingsService.put("name", "buildings-gateway");
        buildingsService.put("url", "http://localhost:9090");
        buildingsService.put("description", "Gateway for OOAPI Buildings");
        buildingsService.put("endpoints", Arrays.asList(
            "/api/ooapi/buildings",
            "/api/ooapi/buildings/{buildingId}",
            "/api/ooapi/buildings/{buildingId}/rooms"
        ));
        services.put("buildings-gateway", buildingsService);
        
        Map<String, Object> eduSpecService = new HashMap<>();
        eduSpecService.put("name", "education-specification-gateway");
        eduSpecService.put("url", "http://localhost:9092");
        eduSpecService.put("description", "Gateway for OOAPI Education Specifications");
        eduSpecService.put("endpoints", Arrays.asList(
            "/api/ooapi/educationspecifications",
            "/api/ooapi/educationspecifications/{id}",
            "/api/ooapi/education-specifications/{educationSpecificationId}",
            "/api/ooapi/education-specifications/{educationSpecificationId}/education-specifications",
            "/api/ooapi/education-specifications/{educationSpecificationId}/courses",
            "/api/ooapi/education-specifications/{educationSpecificationId}/programs"
        ));
        services.put("education-specification-gateway", eduSpecService);
        
        Map<String, Object> groupService = new HashMap<>();
        groupService.put("name", "group-gateway");
        groupService.put("url", "http://localhost:9098");
        groupService.put("description", "Gateway for OOAPI Groups");
        groupService.put("endpoints", Arrays.asList(
            "/api/ooapi/groups",
            "/api/ooapi/groups/{groupId}",
            "/api/ooapi/groups/{groupId}/persons"
        ));
        services.put("group-gateway", groupService);
        
        Map<String, Object> newsService = new HashMap<>();
        newsService.put("name", "news-gateway");
        newsService.put("url", "http://localhost:9093");
        newsService.put("description", "Gateway for OOAPI News Feeds and News Items");
        newsService.put("endpoints", Arrays.asList(
            "/api/ooapi/news-feeds",
            "/api/ooapi/news-feeds/{newsFeedId}",
            "/api/ooapi/news-feeds/{newsFeedId}/news-items",
            "/api/ooapi/news-items/{newsItemId}"
        ));
        services.put("news-gateway", newsService);
        
        Map<String, Object> offeringService = new HashMap<>();
        offeringService.put("name", "offering-gateway");
        offeringService.put("url", "http://localhost:9099");
        offeringService.put("description", "Gateway for OOAPI Offerings");
        offeringService.put("endpoints", Arrays.asList(
            "/api/ooapi/offerings/{offeringId}",
            "/api/ooapi/offerings/{offeringId}/groups",
            "/api/ooapi/offerings/{offeringId}/associations"
        ));
        services.put("offering-gateway", offeringService);
        
        Map<String, Object> organizationService = new HashMap<>();
        organizationService.put("name", "organization-gateway");
        organizationService.put("url", "http://localhost:9100");
        organizationService.put("description", "Gateway for OOAPI Organizations");
        organizationService.put("endpoints", Arrays.asList(
            "/api/ooapi/organizations",
            "/api/ooapi/organizations/{organizationId}",
            "/api/ooapi/organizations/{organizationId}/programs",
            "/api/ooapi/organizations/{organizationId}/courses",
            "/api/ooapi/organizations/{organizationId}/components",
            "/api/ooapi/organizations/{organizationId}/offerings",
            "/api/ooapi/organizations/{organizationId}/groups",
            "/api/ooapi/organizations/{organizationId}/education-specifications"
        ));
        services.put("organization-gateway", organizationService);
        
        Map<String, Object> personService = new HashMap<>();
        personService.put("name", "person-gateway");
        personService.put("url", "http://localhost:9103");
        personService.put("description", "Gateway for OOAPI Persons");
        personService.put("endpoints", Arrays.asList(
            "/api/ooapi/persons",
            "/api/ooapi/persons/{personId}",
            "/api/ooapi/persons/{personId}/associations",
            "/api/ooapi/persons/{personId}/groups"
        ));
        services.put("person-gateway", personService);
        
        Map<String, Object> roomService = new HashMap<>();
        roomService.put("name", "room-gateway");
        roomService.put("url", "http://localhost:9091");
        roomService.put("description", "Gateway for OOAPI Rooms");
        roomService.put("endpoints", Arrays.asList(
            "/api/ooapi/rooms",
            "/api/ooapi/rooms/{roomId}"
        ));
        services.put("room-gateway", roomService);
        
        info.put("services", services);
        
        return Mono.just(info);
    }

    /**
     * GET /gateway/routes
     * Lấy danh sách tất cả các routes đã được cấu hình
     */
    @GetMapping(value = "/routes", produces = MediaType.APPLICATION_JSON_VALUE)
    public Flux<Map<String, Object>> getRoutes() {
        return routeLocator.getRoutes()
                .map(route -> {
                    Map<String, Object> routeInfo = new HashMap<>();
                    routeInfo.put("id", route.getId());
                    routeInfo.put("uri", route.getUri().toString());
                    routeInfo.put("order", route.getOrder());
                    routeInfo.put("predicates", route.getPredicate().toString());
                    routeInfo.put("filters", route.getFilters().stream()
                            .map(Object::toString)
                            .collect(Collectors.toList()));
                    routeInfo.put("metadata", route.getMetadata());
                    return routeInfo;
                })
                .sort(Comparator.comparing(m -> (Integer) m.get("order")));
    }

    /**
     * GET /gateway/health
     * Health check endpoint cho gateway
     */
    @GetMapping(value = "/health", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<Map<String, Object>> getHealth() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", new Date());
        health.put("gateway", "Main OOAPI Gateway");
        
        Map<String, String> services = new HashMap<>();
        services.put("component-gateway", "http://localhost:9097");
        services.put("courses-gateway", "http://localhost:9096");
        services.put("program-gateway", "http://localhost:9102");
        services.put("academic-sessions-gateway", "http://localhost:9010");
        services.put("buildings-gateway", "http://localhost:9090");
        services.put("education-specification-gateway", "http://localhost:9092");
        services.put("group-gateway", "http://localhost:9098");
        services.put("news-gateway", "http://localhost:9093");
        services.put("offering-gateway", "http://localhost:9099");
        services.put("organization-gateway", "http://localhost:9100");
        services.put("person-gateway", "http://localhost:9103");
        services.put("room-gateway", "http://localhost:9091");
        
        health.put("upstream-services", services);
        
        return Mono.just(health);
    }

    /**
     * GET /gateway/endpoints
     * Lấy danh sách tất cả OOAPI endpoints được hỗ trợ
     */
    @GetMapping(value = "/endpoints", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<Map<String, List<String>>> getEndpoints() {
        Map<String, List<String>> endpoints = new HashMap<>();
        
        endpoints.put("Components", Arrays.asList(
            "GET /api/ooapi/components/{componentId}",
            "GET /api/ooapi/components/{componentId}/offerings"
        ));
        
        endpoints.put("Courses", Arrays.asList(
            "GET /api/ooapi/courses",
            "GET /api/ooapi/courses/{courseId}",
            "GET /api/ooapi/courses/{courseId}/components",
            "GET /api/ooapi/courses/{courseId}/offerings"
        ));
        
        endpoints.put("Programs", Arrays.asList(
            "GET /api/ooapi/programs",
            "GET /api/ooapi/programs/{programId}",
            "GET /api/ooapi/programs/{programId}/programs",
            "GET /api/ooapi/programs/{programId}/courses",
            "GET /api/ooapi/programs/{programId}/offerings"
        ));
        
        endpoints.put("Academic Sessions", Arrays.asList(
            "GET /api/ooapi/academic-sessions",
            "GET /api/ooapi/academic-sessions/{academicSessionId}",
            "GET /api/ooapi/academic-sessions/{academicSessionId}/offerings"
        ));
        
        endpoints.put("Buildings", Arrays.asList(
            "GET /api/ooapi/buildings",
            "GET /api/ooapi/buildings/{buildingId}",
            "GET /api/ooapi/buildings/{buildingId}/rooms"
        ));
        
        endpoints.put("Education Specifications", Arrays.asList(
            "GET /api/ooapi/educationspecifications",
            "GET /api/ooapi/educationspecifications/{id}",
            "GET /api/ooapi/education-specifications/{educationSpecificationId}",
            "GET /api/ooapi/education-specifications/{educationSpecificationId}/education-specifications",
            "GET /api/ooapi/education-specifications/{educationSpecificationId}/courses",
            "GET /api/ooapi/education-specifications/{educationSpecificationId}/programs"
        ));
        
        endpoints.put("Groups", Arrays.asList(
            "GET /api/ooapi/groups",
            "GET /api/ooapi/groups/{groupId}",
            "GET /api/ooapi/groups/{groupId}/persons"
        ));
        
        endpoints.put("News Feeds", Arrays.asList(
            "GET /api/ooapi/news-feeds",
            "GET /api/ooapi/news-feeds/{newsFeedId}",
            "GET /api/ooapi/news-feeds/{newsFeedId}/news-items",
            "GET /api/ooapi/news-items/{newsItemId}"
        ));
        
        endpoints.put("Offerings", Arrays.asList(
            "GET /api/ooapi/offerings/{offeringId}",
            "GET /api/ooapi/offerings/{offeringId}/groups",
            "GET /api/ooapi/offerings/{offeringId}/associations"
        ));
        
        endpoints.put("Organizations", Arrays.asList(
            "GET /api/ooapi/organizations",
            "GET /api/ooapi/organizations/{organizationId}",
            "GET /api/ooapi/organizations/{organizationId}/programs",
            "GET /api/ooapi/organizations/{organizationId}/courses",
            "GET /api/ooapi/organizations/{organizationId}/components",
            "GET /api/ooapi/organizations/{organizationId}/offerings",
            "GET /api/ooapi/organizations/{organizationId}/groups",
            "GET /api/ooapi/organizations/{organizationId}/education-specifications"
        ));
        
        endpoints.put("Persons", Arrays.asList(
            "GET /api/ooapi/persons",
            "POST /api/ooapi/persons",
            "GET /api/ooapi/persons/{personId}",
            "GET /api/ooapi/persons/{personId}/associations",
            "GET /api/ooapi/persons/{personId}/groups"
        ));
        
        endpoints.put("Rooms", Arrays.asList(
            "GET /api/ooapi/rooms",
            "GET /api/ooapi/rooms/{roomId}"
        ));
        
        return Mono.just(endpoints);
    }
}
