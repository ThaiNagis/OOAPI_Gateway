package vn.edu.ctu.unified_ooapi_gateway.service.group;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.group.liferay.LiferayGroupResponse;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Slf4j
@Service("groupLiferayService")
public class LiferayService {

    private final WebClient webClient;
    private final String authHeader;
    private final ObjectMapper objectMapper = new ObjectMapper(); // DÃ¹ng Ä‘á»ƒ parse JSON

    public LiferayService(WebClient.Builder builder,
                          @Value("${liferay.base-url}") String baseUrl,
                          @Value("${liferay.auth.username}") String username,
                          @Value("${liferay.auth.password}") String password) {
        this.webClient = builder.baseUrl(baseUrl).build();
        String auth = username + ":" + password;
        this.authHeader = "Basic " + Base64.getEncoder()
                .encodeToString(auth.getBytes(StandardCharsets.UTF_8));
        log.info("LiferayService initialized for Groups with base URL: {}", baseUrl);
    }

    /**
     * Láº¥y danh sÃ¡ch Groups tá»« Liferay
     * @return Mono chá»©a LiferayGroupResponse
     */
    public Mono<LiferayGroupResponse> getGroups() {
        log.debug("Fetching groups from Liferay...");
        return webClient.get()
                // CHÃš Ã: DÃ¹ng "groupses" Ä‘Ãºng nhÆ° API cá»§a Liferay
                .uri("/o/c/groupses?pageSize=200") 
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class) // Láº¥y JSON thÃ´ trÆ°á»›c
                .doOnNext(json -> log.debug("=== RAW Liferay Groups Response ===\n{}", json))
                .flatMap(json -> parseResponse(json, LiferayGroupResponse.class))
                .doOnError(e -> log.error("âŒ Error fetching groups from Liferay", e))
                // Tráº£ vá» response rá»—ng náº¿u cÃ³ lá»—i xáº£y ra
                .onErrorResume(e -> Mono.just(new LiferayGroupResponse()));
    }

    /**
     * Láº¥y má»™t Group theo ID hoáº·c ERC
     */
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.group.liferay.LiferayGroup> getGroupById(String groupId) {
        boolean isNumeric = groupId.matches("\\d+");
        String uri = isNumeric 
            ? "/o/c/groupses/" + groupId 
            : "/o/c/groupses/by-external-reference-code/" + groupId;
        
        log.debug("Fetching group by ID from Liferay: {}", uri);
        
        return webClient.get()
                .uri(uri)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .flatMap(json -> parseResponse(json, vn.edu.ctu.unified_ooapi_gateway.dto.group.liferay.LiferayGroup.class))
                .doOnError(e -> log.error("âŒ Error fetching group {} from Liferay", groupId, e))
                .onErrorResume(e -> Mono.empty());
    }

    /**
     * Láº¥y danh sÃ¡ch Persons trong má»™t Group
     * API: /o/c/groupses/{groupId}/groups (returns persons)
     * NOTE: Há»— trá»£ cáº£ numeric ID vÃ  ERC (sáº½ convert ERC sang numeric ID)
     */
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.group.liferay.LiferayPersonResponse> getPersonsByGroupId(
            String groupId, Integer pageSize, Integer pageNumber) {
        
        // Kiá»ƒm tra náº¿u lÃ  ERC thÃ¬ cáº§n convert sang numeric ID
        boolean isNumeric = groupId.matches("\\d+");
        
        if (!isNumeric) {
            log.info("âš ï¸ GroupId {} is ERC, converting to numeric ID first", groupId);
            return getGroupById(groupId)
                    .flatMap(group -> {
                        if (group == null || group.getId() == null) {
                            log.warn("âŒ Group not found: {}", groupId);
                            return Mono.just(new vn.edu.ctu.unified_ooapi_gateway.dto.group.liferay.LiferayPersonResponse());
                        }
                        String numericId = String.valueOf(group.getId());
                        log.info("âœ… Converted ERC {} â†’ numeric ID {}", groupId, numericId);
                        return fetchPersonsByNumericId(numericId, pageSize, pageNumber);
                    });
        }
        
        return fetchPersonsByNumericId(groupId, pageSize, pageNumber);
    }

    /**
     * Helper method Ä‘á»ƒ fetch persons vá»›i numeric ID
     */
    private Mono<vn.edu.ctu.unified_ooapi_gateway.dto.group.liferay.LiferayPersonResponse> fetchPersonsByNumericId(
            String numericGroupId, Integer pageSize, Integer pageNumber) {
        
        StringBuilder uri = new StringBuilder("/o/c/groupses/")
                .append(numericGroupId)
                .append("/groups?pageSize=")
                .append(pageSize != null ? pageSize : 20);
        
        if (pageNumber != null && pageNumber > 0) {
            uri.append("&page=").append(pageNumber);
        }
        
        String finalUri = uri.toString();
        log.info("ðŸ“¡ Fetching persons from Liferay: {}", finalUri);
        
        return webClient.get()
                .uri(finalUri)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Persons Response ===\n{}", json.substring(0, Math.min(500, json.length()))))
                .flatMap(json -> parseResponse(json, vn.edu.ctu.unified_ooapi_gateway.dto.group.liferay.LiferayPersonResponse.class))
                .doOnError(e -> log.error("âŒ Error fetching persons for group {}", numericGroupId, e))
                .onErrorResume(e -> Mono.just(new vn.edu.ctu.unified_ooapi_gateway.dto.group.liferay.LiferayPersonResponse()));
    }

    /**
     * Láº¥y addresses cá»§a má»™t Person
     * API: /o/c/personses/{personId}/addresses
     */
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.group.liferay.LiferayAddressResponse> getAddressesByPersonId(String personId) {
        String uri = "/o/c/personses/" + personId + "/addresses";
        log.debug("Fetching addresses for person {}", personId);
        
        return webClient.get()
                .uri(uri)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .flatMap(json -> parseResponse(json, vn.edu.ctu.unified_ooapi_gateway.dto.group.liferay.LiferayAddressResponse.class))
                .doOnError(e -> log.warn("âš ï¸ Error fetching addresses for person {}: {}", personId, e.getMessage()))
                .onErrorResume(e -> Mono.just(new vn.edu.ctu.unified_ooapi_gateway.dto.group.liferay.LiferayAddressResponse()));
    }

    /**
     * Láº¥y geolocations cá»§a má»™t Address
     * API: /o/c/addresses/{addressId}/geolocations
     */
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.group.liferay.LiferayGeolocationResponse> getGeolocationsByAddressId(String addressId) {
        String uri = "/o/c/addresses/" + addressId + "/geolocations";
        log.info("ðŸ“ Fetching geolocations for address {} from: {}", addressId, uri);
        
        return webClient.get()
                .uri(uri)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.info("ðŸ“ Geolocation response for address {}: {}", addressId, json.substring(0, Math.min(200, json.length()))))
                .flatMap(json -> parseResponse(json, vn.edu.ctu.unified_ooapi_gateway.dto.group.liferay.LiferayGeolocationResponse.class))
                .doOnNext(resp -> log.info("ðŸ“ Parsed geolocations: {} items", resp.getItems() != null ? resp.getItems().size() : 0))
                .doOnError(e -> log.error("âŒ Error fetching geolocations for address {}", addressId, e))
                .onErrorResume(e -> Mono.just(new vn.edu.ctu.unified_ooapi_gateway.dto.group.liferay.LiferayGeolocationResponse()));
    }

    /**
     * HÃ m tiá»‡n Ã­ch Ä‘á»ƒ parse JSON vÃ  xá»­ lÃ½ lá»—i
     */
    private <T> Mono<T> parseResponse(String json, Class<T> clazz) {
        try {
            return Mono.just(objectMapper.readValue(json, clazz));
        } catch (Exception e) {
            log.error("âŒ Error parsing Liferay JSON for {}", clazz.getSimpleName(), e);
            return Mono.error(new RuntimeException("Failed to parse Liferay response for " + clazz.getSimpleName(), e));
        }
    }
}