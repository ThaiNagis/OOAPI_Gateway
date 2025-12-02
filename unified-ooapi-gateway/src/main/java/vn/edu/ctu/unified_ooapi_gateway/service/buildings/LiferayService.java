package vn.edu.ctu.unified_ooapi_gateway.service.buildings;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.buildings.liferay.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Slf4j
@Service("buildingsLiferayService")
public class LiferayService {

    private final WebClient webClient;
    private final String authHeader;

    public LiferayService(WebClient.Builder builder,
                         @Value("${liferay.base-url}") String baseUrl,
                         @Value("${liferay.auth.username}") String username,
                         @Value("${liferay.auth.password}") String password) {
        this.webClient = builder.baseUrl(baseUrl).build();
        String auth = username + ":" + password;
        this.authHeader = "Basic " + Base64.getEncoder()
            .encodeToString(auth.getBytes(StandardCharsets.UTF_8));
    }

    public Mono<LiferayBuildingResponse> getBuildings(
            Integer pageSize, Integer pageNumber, String search, String sort) {
        return webClient.get()
            .uri(uriBuilder -> {
                var builder = uriBuilder.path("/o/c/buildings");
                
                // Page size (default 100 for better performance)
                builder.queryParam("pageSize", pageSize != null ? pageSize : 100);
                
                // Page number (Liferay uses 'page' parameter)
                if (pageNumber != null && pageNumber > 1) {
                    builder.queryParam("page", pageNumber);
                }
                
                // Search parameter (if Liferay supports it)
                if (search != null && !search.isEmpty()) {
                    builder.queryParam("search", search);
                }
                
                // Sort parameter (convert OOAPI format to Liferay format)
                if (sort != null && !sort.isEmpty()) {
                    String liferaySort = convertSortToLiferayFormat(sort);
                    builder.queryParam("sort", liferaySort);
                }
                
                builder.queryParam("flatten", true);
                
                return builder.build();
            })
            .header("Authorization", authHeader)
            .retrieve()
            .bodyToMono(String.class)
            .doOnNext(json -> {
                log.info("=== RAW LIFERAY RESPONSE ===");
                log.info(json);
                log.info("============================");
            })
            .flatMap(json -> {
                try {
                    ObjectMapper mapper = new ObjectMapper();
                    LiferayBuildingResponse response = mapper.readValue(json, LiferayBuildingResponse.class);
                    log.info("Parsed {} buildings", response.getItems().size());
                    return Mono.just(response);
                } catch (Exception e) {
                    log.error("Parse error: {}", e.getMessage());
                    return Mono.error(e);
                }
            });
    }
    
    /**
     * Convert OOAPI sort format to Liferay format
     * OOAPI: "name" or "-name" (minus for descending)
     * Liferay: "name:asc" or "name:desc"
     */
    private String convertSortToLiferayFormat(String ooapiSort) {
        if (ooapiSort == null || ooapiSort.isEmpty()) {
            return "name:asc";
        }
        
        boolean descending = ooapiSort.startsWith("-");
        String field = descending ? ooapiSort.substring(1) : ooapiSort;
        
        // Map OOAPI field names to Liferay field names if needed
        String liferayField = field;
        switch (field) {
            case "buildingId":
                liferayField = "buildingID";
                break;
            // Add more mappings as needed
        }
        
        return liferayField + ":" + (descending ? "desc" : "asc");
    }

    public Mono<LiferayAddress> getAddress(Long id) {
        log.info("Ã°Å¸â€œÂ Fetching address ID: {}", id);
        return webClient.get()
            .uri("/o/c/addresses/{id}", id)
            .header("Authorization", authHeader)
            .retrieve()
            .bodyToMono(String.class)
            .doOnNext(json -> {
                log.info("=== RAW ADDRESS {} ===", id);
                log.info(json);
                log.info("=====================");
            })
            .flatMap(json -> {
                try {
                    ObjectMapper mapper = new ObjectMapper();
                    LiferayAddress address = mapper.readValue(json, LiferayAddress.class);
                    log.info("Ã¢Å“â€¦ Address parsed: street={}, city={}, type={}",
                        address.getStreet(),
                        address.getCity(),
                        address.getType() != null ? address.getType().get("name") : "N/A");
                    return Mono.just(address);
                } catch (Exception e) {
                    log.error("Ã¢ÂÅ’ Address parse error: {}", e.getMessage(), e);
                    return Mono.just(new LiferayAddress());
                }
            })
            .onErrorResume(e -> {
                log.error("Ã¢ÂÅ’ Error fetching address {}: {}", id, e.getMessage());
                return Mono.just(new LiferayAddress());
            });
    }

    public Mono<LiferayGeolocationResponse> getGeolocationsByAddressId(Long addressId) {
        return webClient.get()
            .uri("/o/c/addresses/{id}/geolocations", addressId)
            .header("Authorization", authHeader)
            .retrieve()
            .bodyToMono(String.class)
            .doOnNext(json -> {
                log.info("=== RAW GEOLOCATION RESPONSE FOR ADDRESS {} ===", addressId);
                log.info(json);
                log.info("===============================================");
            })
            .flatMap(json -> {
                try {
                    ObjectMapper mapper = new ObjectMapper();
                    LiferayGeolocationResponse response = mapper.readValue(json, LiferayGeolocationResponse.class);
                    log.info("Parsed {} geolocations", response.getItems() != null ? response.getItems().size() : 0);
                    return Mono.just(response);
                } catch (Exception e) {
                    log.error("Geolocation parse error: {}", e.getMessage());
                    return Mono.just(new LiferayGeolocationResponse());
                }
            })
            .onErrorResume(e -> {
                log.error("Error fetching geolocations for address {}: {}", addressId, e.getMessage());
                return Mono.just(new LiferayGeolocationResponse());

            });

    }

    /**

     * LÃ¡ÂºÂ¥y Code object theo ID

     */

    public Mono<LiferayCode> getCode(Long id) {
        if (id == null || id <= 0) {
            log.warn("Ã¢Å¡Â Ã¯Â¸Â Invalid code ID: {}", id);
            return Mono.just(new LiferayCode());
        }

        log.info("Ã°Å¸â€œâ€¹ Fetching code ID: {}", id);
        return webClient.get()
            .uri("/o/c/codes/{id}", id)
            .header("Authorization", authHeader)
            .retrieve()
            .bodyToMono(String.class)
            .doOnNext(json -> {
                log.info("=== RAW CODE {} ===", id);
                log.info(json);
                log.info("===================");
            })

            .flatMap(json -> {
                try {
                    ObjectMapper mapper = new ObjectMapper();
                    LiferayCode code = mapper.readValue(json, LiferayCode.class);
                    log.info("Ã¢Å“â€¦ Code parsed: code={}, codeType={}",
                        code.getCode(),
                        code.getCodeType() != null ? code.getCodeType().get("key") : "N/A");
                    return Mono.just(code);
                } catch (Exception e) {
                    log.error("Ã¢ÂÅ’ Code parse error: {}", e.getMessage(), e);
                    return Mono.just(new LiferayCode());

                }
            })

            .onErrorResume(e -> {
                log.error("Ã¢ÂÅ’ Error fetching code {}: {}", id, e.getMessage());
                return Mono.just(new LiferayCode());
            });

    }

    /**

     * LÃ¡ÂºÂ¥y Geolocation object theo ID (cho room)

     */

    public Mono<LiferayGeolocation> getGeolocation(Long id) {
        if (id == null || id <= 0) {
            log.warn("Ã¢Å¡Â Ã¯Â¸Â Invalid geolocation ID: {}", id);
            return Mono.just(new LiferayGeolocation());
        }

        log.info("Ã°Å¸Å’Â Fetching geolocation ID: {}", id);
        return webClient.get()
            .uri("/o/c/geolocations/{id}", id)
            .header("Authorization", authHeader)
            .retrieve()
            .bodyToMono(String.class)
            .doOnNext(json -> {
                log.info("=== RAW GEOLOCATION {} ===", id);
                log.info(json);
                log.info("===========================");
            })

            .flatMap(json -> {
                try {
                    ObjectMapper mapper = new ObjectMapper();
                    LiferayGeolocation geo = mapper.readValue(json, LiferayGeolocation.class);
                    log.info("Ã¢Å“â€¦ Geolocation parsed: lat={}, lng={}",
                        geo.getLatitude(), geo.getLongtituede());
                    return Mono.just(geo);

                } catch (Exception e) {
                    log.error("Ã¢ÂÅ’ Geolocation parse error: {}", e.getMessage(), e);
                    return Mono.just(new LiferayGeolocation());

                }

            })

            .onErrorResume(e -> {
                log.error("Ã¢ÂÅ’ Error fetching geolocation {}: {}", id, e.getMessage());
                return Mono.just(new LiferayGeolocation());

            });

    }

    /**

     * LÃ¡ÂºÂ¥y mÃ¡Â»â„¢t building tÃ¡Â»Â« Liferay theo buildingId (externalReferenceCode)

     */

    public Mono<LiferayBuilding> getBuildingById(String buildingId) {
        log.info("Ã°Å¸â€œÂ¥ Fetching building by ID: {}", buildingId);
        return webClient.get()
            .uri("/o/c/buildings/by-external-reference-code/{buildingId}", buildingId)
            .header("Authorization", authHeader)
            .retrieve()
            .bodyToMono(String.class)
            .doOnNext(json -> {
                log.info("=== RAW BUILDING {} ===", buildingId);
                log.info(json);
                log.info("=======================");
            })

            .flatMap(json -> {
                try {
                    ObjectMapper mapper = new ObjectMapper();
                    LiferayBuilding building = mapper.readValue(json, LiferayBuilding.class);
                    log.info("Ã¢Å“â€¦ Building parsed: name={}, id={}",
                        building.getName(), building.getId());
                    return Mono.just(building);

                } catch (Exception e) {
                    log.error("Ã¢ÂÅ’ Building parse error: {}", e.getMessage(), e);
                    return Mono.error(e);
                }

            })

            .onErrorResume(e -> {
                log.error("Ã¢ÂÅ’ Error fetching building {}: {}", buildingId, e.getMessage());
                return Mono.error(e);
            });

    }

    /**

     * LÃ¡ÂºÂ¥y danh sÃƒÂ¡ch rooms cho mÃ¡Â»â„¢t building (theo building ID)

     * SÃ¡Â»Â­ dÃ¡Â»Â¥ng building ID sÃ¡Â»â€˜ Ã„â€˜Ã¡Â»Æ’ filter rooms tÃ¡Â»Â« Liferay

     */

    public Mono<LiferayRoomResponse> getRoomsForBuilding(
            String buildingExternalReferenceCode,
            Integer pageSize, Integer pageNumber, String search, String sort) {
        log.info("Ã°Å¸â€œÂ¥ Fetching rooms for building ERC: {} (pageSize={}, pageNumber={}, search={}, sort={})",
                buildingExternalReferenceCode, pageSize, pageNumber, search, sort);
        
        // BÃ†Â°Ã¡Â»â€ºc 1: LÃ¡ÂºÂ¥y building Ã„â€˜Ã¡Â»Æ’ cÃƒÂ³ Ã„â€˜Ã†Â°Ã¡Â»Â£c ID sÃ¡Â»â€˜
        return getBuildingById(buildingExternalReferenceCode)
            .flatMap(building -> {
                Long buildingId = building.getId();
                log.info("  Building ID: {}, Name: {}", buildingId, building.getName());
                // BÃ†Â°Ã¡Â»â€ºc 2: Query rooms cho building theo numeric ID

                // NhiÃ¡Â»Âu deployment Liferay expose endpoint: /o/c/buildings/{id}/rooms
                return webClient.get()
                    .uri(uriBuilder -> {
                        var builder = uriBuilder.path("/o/c/buildings/{id}/rooms");
                        
                        // Page size
                        builder.queryParam("pageSize", pageSize != null ? pageSize : 100);
                        
                        // Page number
                        if (pageNumber != null && pageNumber > 1) {
                            builder.queryParam("page", pageNumber);
                        }
                        
                        // Search parameter
                        if (search != null && !search.isEmpty()) {
                            builder.queryParam("search", search);
                        }
                        
                        // Sort parameter
                        if (sort != null && !sort.isEmpty()) {
                            String liferaySort = convertSortToLiferayFormat(sort);
                            builder.queryParam("sort", liferaySort);
                        }
                        
                        return builder.build(buildingId);
                    })
                    .header("Authorization", authHeader)
                    .retrieve()
                    .bodyToMono(String.class)
                    .doOnNext(json -> {
                        log.info("=== RAW ROOMS FOR BUILDING ID {} ===", buildingId);
                        log.info(json);
                        log.info("=======================================");
                    })

                    .flatMap(json -> {
                        try {
                            ObjectMapper mapper = new ObjectMapper();
                            LiferayRoomResponse response = mapper.readValue(json, LiferayRoomResponse.class);
                            log.info("Ã¢Å“â€¦ Parsed {} rooms for building {} (ID: {})",
                                response.getItems() != null ? response.getItems().size() : 0,
                                building.getName(),
                                buildingId);
                            return Mono.just(response);
                        } catch (Exception e) {
                            log.error("Ã¢ÂÅ’ Room parse error: {}", e.getMessage());
                            return Mono.just(new LiferayRoomResponse());
                        }
                    });
            })

            .onErrorResume(e -> {
                log.error("Ã¢ÂÅ’ Error fetching rooms for building {}: {}", buildingExternalReferenceCode, e.getMessage());
                return Mono.just(new LiferayRoomResponse());

            });
    }
}
