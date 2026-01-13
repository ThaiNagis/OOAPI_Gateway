package vn.edu.ctu.unified_ooapi_gateway.service.program;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.program.liferay.LiferayAddressResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.program.liferay.LiferayCostResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.program.liferay.LiferayCourseResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.program.liferay.LiferayGeolocationResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.program.liferay.LiferayOfferingResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.program.liferay.LiferayProgramOfferingResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.program.liferay.LiferayProgramResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.program.liferay.LiferayTimelineOverrideResponse;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Slf4j
@Service("programLiferayService")
public class LiferayService {

    private final WebClient webClient;
    private final String authHeader;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public LiferayService(WebClient.Builder builder,
                          @Value("${liferay.base-url}") String baseUrl,
                          @Value("${liferay.auth.username}") String username,
                          @Value("${liferay.auth.password}") String password) {
        this.webClient = builder.baseUrl(baseUrl).build();
        String auth = username + ":" + password;
        this.authHeader = "Basic " + Base64.getEncoder()
                .encodeToString(auth.getBytes(StandardCharsets.UTF_8));
        log.info("LiferayService initialized for Programs with base URL: {}", baseUrl);
    }

    /**
     * LÃ¡ÂºÂ¥y danh sÃƒÂ¡ch Programs tÃ¡Â»Â« Liferay
     */
    public Mono<LiferayProgramResponse> getPrograms() {
        log.debug("Fetching programs from Liferay...");
        return webClient.get()
                .uri("/o/c/programs?pageSize=200")
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Programs Response ===\n{}", json))
                .flatMap(json -> parseResponse(json, LiferayProgramResponse.class))
                .doOnError(e -> log.error("Ã¢ÂÅ’ Error fetching programs from Liferay", e))
                .onErrorResume(e -> Mono.just(new LiferayProgramResponse()));
    }

    /**
     * LÃ¡ÂºÂ¥y danh sÃƒÂ¡ch Addresses cho mÃ¡Â»â„¢t Organization (dÃ¡Â»Â±a trÃƒÂªn ID sÃ¡Â»â€˜ cÃ¡Â»Â§a Org)
     */
    public Mono<LiferayAddressResponse> getAddressesForOrganization(Long organizationId) {
        if (organizationId == null || organizationId <= 0) {
            log.warn("Ã¢Å¡Â Ã¯Â¸Â Invalid organizationId provided: {}. Skipping address fetch.", organizationId);
            return Mono.just(new LiferayAddressResponse());
        }
        log.debug("Fetching addresses for organization ID: {}", organizationId);
        return webClient.get()
                .uri("/o/c/organizations/{id}/address", organizationId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Address Response for Org {} ===\n{}", organizationId, json))
                .flatMap(json -> parseResponse(json, LiferayAddressResponse.class))
                .doOnError(e -> log.error("Ã¢ÂÅ’ Error fetching addresses for org ID {}", organizationId, e))
                .onErrorResume(e -> Mono.just(new LiferayAddressResponse()));
    }

    /**
     * LÃ¡ÂºÂ¥y danh sÃƒÂ¡ch Geolocation cho mÃ¡Â»â„¢t Address (dÃ¡Â»Â±a trÃƒÂªn ID sÃ¡Â»â€˜ cÃ¡Â»Â§a Address)
     */
    public Mono<LiferayGeolocationResponse> getGeolocationsForAddress(Long addressId) {
        if (addressId == null || addressId <= 0) {
            log.warn("Ã¢Å¡Â Ã¯Â¸Â Invalid addressId provided: {}. Skipping geolocation fetch.", addressId);
            return Mono.just(new LiferayGeolocationResponse());
        }
        log.debug("Fetching geolocations for address ID: {}", addressId);
        return webClient.get()
                .uri("/o/c/addresses/{id}/geolocations", addressId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Geolocation Response for Address {} ===\n{}", addressId, json))
                .flatMap(json -> parseResponse(json, LiferayGeolocationResponse.class))
                .doOnError(e -> log.error("Ã¢ÂÅ’ Error fetching geolocations for address ID {}", addressId, e))
                .onErrorResume(e -> Mono.just(new LiferayGeolocationResponse()));
    }

    /**
     * LÃ¡ÂºÂ¥y danh sÃƒÂ¡ch TimelineOverride cho mÃ¡Â»â„¢t Program (dÃ¡Â»Â±a trÃƒÂªn ID sÃ¡Â»â€˜ cÃ¡Â»Â§a Program)
     */
    public Mono<LiferayTimelineOverrideResponse> getTimelineOverridesForProgram(Long programId) {
        if (programId == null || programId <= 0) {
            log.warn("Ã¢Å¡Â Ã¯Â¸Â Invalid programId provided: {}. Skipping timeline override fetch.", programId);
            return Mono.just(new LiferayTimelineOverrideResponse());
        }
        log.debug("Fetching timeline overrides for program ID: {}", programId);
        return webClient.get()
                .uri("/o/c/programs/{id}/timelineOverride", programId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay TimelineOverride Response for Program {} ===\n{}", programId, json))
                .flatMap(json -> parseResponse(json, LiferayTimelineOverrideResponse.class))
                .doOnError(e -> log.error("Ã¢ÂÅ’ Error fetching timeline overrides for program ID {}", programId, e))
                .onErrorResume(e -> Mono.just(new LiferayTimelineOverrideResponse()));
    }

    /**
     * LÃ¡ÂºÂ¥y danh sÃƒÂ¡ch Courses cho mÃ¡Â»â„¢t Program (dÃ¡Â»Â±a trÃƒÂªn ID sÃ¡Â»â€˜ cÃ¡Â»Â§a Program)
     */
    public Mono<LiferayCourseResponse> getCoursesForProgram(Long programId) {
        if (programId == null || programId <= 0) {
            log.warn("Ã¢Å¡Â Ã¯Â¸Â Invalid programId provided: {}. Skipping courses fetch.", programId);
            return Mono.just(new LiferayCourseResponse());
        }
        log.debug("Fetching courses for program ID: {}", programId);
        return webClient.get()
                .uri("/o/c/programs/{id}/program", programId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Course Response for Program {} ===\n{}", programId, json))
                .flatMap(json -> parseResponse(json, LiferayCourseResponse.class))
                .doOnError(e -> log.error("Ã¢ÂÅ’ Error fetching courses for program ID {}", programId, e))
                .onErrorResume(e -> Mono.just(new LiferayCourseResponse()));
    }

    /**
     * LÃ¡ÂºÂ¥y danh sÃƒÂ¡ch ProgramOfferings cho mÃ¡Â»â„¢t Program (dÃ¡Â»Â±a trÃƒÂªn ID sÃ¡Â»â€˜ cÃ¡Â»Â§a Program)
     */
    public Mono<LiferayProgramOfferingResponse> getProgramOfferingsForProgram(Long programId) {
        if (programId == null || programId <= 0) {
            log.warn("Ã¢Å¡Â Ã¯Â¸Â Invalid programId provided: {}. Skipping program offerings fetch.", programId);
            return Mono.just(new LiferayProgramOfferingResponse());
        }
        log.debug("Fetching program offerings for program ID: {}", programId);
        return webClient.get()
                .uri("/o/c/programs/{id}/offerings", programId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay ProgramOffering Response for Program {} ===\n{}", programId, json))
                .flatMap(json -> parseResponse(json, LiferayProgramOfferingResponse.class))
                .doOnError(e -> log.error("Ã¢ÂÅ’ Error fetching program offerings for program ID {}", programId, e))
                .onErrorResume(e -> Mono.just(new LiferayProgramOfferingResponse()));
    }

    /**
     * LÃ¡ÂºÂ¥y danh sÃƒÂ¡ch Offerings cho mÃ¡Â»â„¢t ProgramOffering
     */
    public Mono<LiferayOfferingResponse> getOfferingsForProgramOffering(Long programOfferingId) {
        if (programOfferingId == null || programOfferingId <= 0) {
            log.warn("Ã¢Å¡Â Ã¯Â¸Â Invalid programOfferingId provided: {}. Skipping offerings fetch.", programOfferingId);
            return Mono.just(new LiferayOfferingResponse());
        }
        log.debug("Fetching offerings for program offering ID: {}", programOfferingId);
        return webClient.get()
                .uri("/o/c/programofferings/{id}/96e1382c-6ff1-923e-fb42-977ae74322b2", programOfferingId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Offering Response for ProgramOffering {} ===\n{}", programOfferingId, json))
                .flatMap(json -> parseResponse(json, LiferayOfferingResponse.class))
                .doOnError(e -> log.error("Ã¢ÂÅ’ Error fetching offerings for program offering ID {}", programOfferingId, e))
                .onErrorResume(e -> Mono.just(new LiferayOfferingResponse()));
    }

    /**
     * LÃ¡ÂºÂ¥y danh sÃƒÂ¡ch Costs (Price Information) cho mÃ¡Â»â„¢t Offering
     */
    public Mono<LiferayCostResponse> getCostsForOffering(Long offeringId) {
        if (offeringId == null || offeringId <= 0) {
            log.warn("Ã¢Å¡Â Ã¯Â¸Â Invalid offeringId provided: {}. Skipping costs fetch.", offeringId);
            return Mono.just(new LiferayCostResponse());
        }
        log.debug("Fetching costs for offering ID: {}", offeringId);
        return webClient.get()
                .uri("/o/c/offerings/{id}/priceInformation", offeringId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Cost Response for Offering {} ===\n{}", offeringId, json))
                .flatMap(json -> parseResponse(json, LiferayCostResponse.class))
                .doOnError(e -> log.error("Ã¢ÂÅ’ Error fetching costs for offering ID {}", offeringId, e))
                .onErrorResume(e -> Mono.just(new LiferayCostResponse()));
    }

    /**
     * HÃƒÂ m tiÃ¡Â»â€¡n ÃƒÂ­ch Ã„â€˜Ã¡Â»Æ’ parse JSON vÃƒÂ  xÃ¡Â»Â­ lÃƒÂ½ lÃ¡Â»â€”i
     */
    private <T> Mono<T> parseResponse(String json, Class<T> clazz) {
        try {
            return Mono.just(objectMapper.readValue(json, clazz));
        } catch (Exception e) {
            log.error("Ã¢ÂÅ’ Error parsing Liferay JSON for {}", clazz.getSimpleName(), e);
            return Mono.error(new RuntimeException("Failed to parse Liferay response for " + clazz.getSimpleName(), e));
        }
    }
}