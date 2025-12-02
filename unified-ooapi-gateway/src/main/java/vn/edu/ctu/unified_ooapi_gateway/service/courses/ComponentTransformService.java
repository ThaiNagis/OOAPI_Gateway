package vn.edu.ctu.unified_ooapi_gateway.service.courses;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.courses.liferay.*;
import vn.edu.ctu.unified_ooapi_gateway.dto.courses.ooapi.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service("coursesComponentTransformService")
@RequiredArgsConstructor
public class ComponentTransformService {

    private final LiferayApiService liferayService;

    /**
     * Transform components response tá»« Liferay sang OOAPI
     */
    public Mono<OOAPIComponentResponse> transformComponentsResponse(
            Mono<LiferayComponentResponse> liferayResponseMono,
            Integer pageNumber) {
        
        return liferayResponseMono.flatMap(liferayResponse -> {
            List<LiferayComponent> components = liferayResponse.getItems() != null 
                    ? liferayResponse.getItems() : Collections.emptyList();
            
            log.debug("Transforming {} components", components.size());
            
            // Transform tá»«ng component
            return Flux.fromIterable(components)
                    .flatMap(this::transformComponent)
                    .collectList()
                    .map(transformedComponents -> buildComponentResponse(
                            transformedComponents,
                            liferayResponse,
                            pageNumber));
        });
    }
    
    /**
     * Transform components response vá»›i client-side filtering
     */
    public Mono<OOAPIComponentResponse> transformComponentsResponse(
            Mono<LiferayComponentResponse> liferayResponseMono,
            Integer pageNumber,
            String teachingLanguage,
            String componentType) {
        
        return liferayResponseMono.flatMap(liferayResponse -> {
            List<LiferayComponent> components = liferayResponse.getItems() != null 
                    ? liferayResponse.getItems() : Collections.emptyList();
            
            log.debug("Processing {} components before filtering", components.size());
            
            // Client-side filtering - Tá»‘i Æ°u: chain filters theo Ä‘á»™ selective
            List<LiferayComponent> filteredComponents = components.stream()
                    .filter(component -> {
                        // 1. Filter by componentType (more selective)
                        if (componentType != null && !componentType.isEmpty()) {
                            if (component.getComponentType() == null || component.getComponentType().getKey() == null) {
                                return false;
                            }
                            return component.getComponentType().getKey().equals(componentType);
                        }
                        return true;
                    })
                    .filter(component -> {
                        // 2. Filter by teachingLanguage
                        if (teachingLanguage != null && !teachingLanguage.isEmpty()) {
                            return component.getTeachingLanguage() != null 
                                    && component.getTeachingLanguage().equals(teachingLanguage);
                        }
                        return true;
                    })
                    .collect(Collectors.toList());
            
            log.info("Filtered {} components from {} total (teachingLanguage={}, componentType={})",
                    filteredComponents.size(), components.size(), teachingLanguage, componentType);
            
            // Transform filtered components
            return Flux.fromIterable(filteredComponents)
                    .flatMap(this::transformComponent)
                    .collectList()
                    .map(transformedComponents -> buildComponentResponse(
                            transformedComponents,
                            liferayResponse,
                            pageNumber));
        });
    }

    /**
     * Transform má»™t LiferayComponent sang OOAPIComponent
     */
    private Mono<OOAPIComponent> transformComponent(LiferayComponent liferayComponent) {
        log.debug("Transforming component: {} - {}", 
                liferayComponent.getComponentID(), liferayComponent.getName());

        // Láº¥y addresses tá»« organization
        Mono<LiferayAddressResponse> addressesMono = liferayComponent.getR_components_c_organizationId() != null
                ? liferayService.getOrganizationAddresses(liferayComponent.getR_components_c_organizationId())
                : Mono.just(new LiferayAddressResponse());

        return addressesMono.flatMap(addressResponse -> {
            List<LiferayAddress> addresses = addressResponse.getItems() != null 
                    ? addressResponse.getItems() : Collections.emptyList();
            
            log.debug("Found {} addresses for component {}", addresses.size(), liferayComponent.getComponentID());

            // Transform addresses vá»›i geolocation
            return transformAddressesWithGeoLocation(addresses)
                    .map(transformedAddresses -> buildOOAPIComponent(liferayComponent, transformedAddresses));
        });
    }

    /**
     * Transform addresses vÃ  láº¥y geolocation cho má»—i address
     */
    private Mono<List<OOAPIAddress>> transformAddressesWithGeoLocation(List<LiferayAddress> addresses) {
        if (addresses == null || addresses.isEmpty()) {
            log.debug("No addresses to transform");
            return Mono.just(Collections.emptyList());
        }

        log.debug("Transforming {} addresses with geolocation", addresses.size());

        return Flux.fromIterable(addresses)
                .flatMap(address -> {
                    log.debug("Fetching geolocation for address ID: {}", address.getId());
                    
                    Mono<LiferayGeoLocationResponse> geoMono = address.getId() != null
                            ? liferayService.getGeoLocationByAddressId(address.getId())
                            : Mono.just(new LiferayGeoLocationResponse());

                    return geoMono.map(geoResp -> {
                        LiferayGeoLocation geo = null;
                        if (geoResp.getItems() != null && !geoResp.getItems().isEmpty()) {
                            geo = geoResp.getItems().get(0);
                            log.debug("Found geolocation: lat={}, lon={}", geo.getLatitude(), geo.getLongitude());
                        } else {
                            log.debug("No geolocation found for address ID: {}", address.getId());
                        }
                        return mapAddress(address, geo);
                    });
                })
                .collectList();
    }

    /**
     * Build OOAPIComponent tá»« Liferay data
     */
    private OOAPIComponent buildOOAPIComponent(
            LiferayComponent component,
            List<OOAPIAddress> addresses) {

        return OOAPIComponent.builder()
                .componentId(component.getExternalReferenceCode())
                .primaryCode(mapPrimaryCode(component))
                .otherCodes(mapOtherCodes(component))
                .componentType(mapComponentType(component.getComponentType()))
                .name(mapLocalizedString(component.getName()))
                .abbreviation(component.getAbbreviation())
                .modeOfDelivery(mapModesOfDelivery(component.getModesOfDelivery()))
                .duration(component.getDuration())
                .description(mapLocalizedString(component.getDescription()))
                .teachingLanguage(component.getTeachingLanguage())
                .learningOutcomes(mapLearningOutcomes(component.getLearningOutcomes()))
                .enrollment(mapLocalizedString(component.getEnrollment()))
                .resources(mapResources(component.getResources()))
                .assessment(mapLocalizedString(component.getAssessment()))
                .addresses(addresses.isEmpty() ? null : addresses)
                .course(component.getR_componentes_c_courseERC())
                .organization(component.getR_components_c_organizationERC())
                .validFrom(parseDate(component.getValidFrom()))
                .validTo(parseDate(component.getValidTo()))
                .ext(new HashMap<>())
                .build();
    }

    /**
     * Build OOAPI Component Response
     */
    private OOAPIComponentResponse buildComponentResponse(
            List<OOAPIComponent> components,
            LiferayComponentResponse liferayResponse,
            Integer requestedPage) {
        
        Integer currentPage = requestedPage != null ? requestedPage : 1;
        Integer pageSize = liferayResponse.getPageSize() != null ? liferayResponse.getPageSize() : 20;
        Integer totalCount = liferayResponse.getTotalCount() != null ? liferayResponse.getTotalCount() : 0;
        Integer totalPages = (totalCount + pageSize - 1) / pageSize;

        return OOAPIComponentResponse.builder()
                .pageSize(pageSize)
                .pageNumber(currentPage)
                .hasPreviousPage(currentPage > 1)
                .hasNextPage(currentPage < totalPages)
                .totalPages(totalPages)
                .items(components)
                .ext(new HashMap<>())
                .build();
    }

    // ==================== Mapping Methods ====================

    private PrimaryCode mapPrimaryCode(LiferayComponent component) {
        if (component.getComponentID() == null) return null;
        return PrimaryCode.builder()
                .codeType("identifier")
                .code(component.getComponentID())
                .build();
    }

    private List<Code> mapOtherCodes(LiferayComponent component) {
        if (component.getComponentID() == null) return null;
        return Collections.singletonList(
                Code.builder()
                        .codeType("identifier")
                        .code(component.getComponentID())
                        .build()
        );
    }

    private String mapComponentType(LiferayComponent.ComponentType componentType) {
        if (componentType == null || componentType.getKey() == null) return null;
        return componentType.getKey();
    }

    private LocalizedString mapLocalizedString(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        return LocalizedString.builder()
                .language("vi-VN")
                .value(value)
                .build();
    }

    private List<String> mapModesOfDelivery(List<LiferayComponent.ModeOfDelivery> modes) {
        if (modes == null || modes.isEmpty()) return null;
        return modes.stream()
                .map(LiferayComponent.ModeOfDelivery::getKey)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private List<LocalizedString> mapLearningOutcomes(String learningOutcomes) {
        if (learningOutcomes == null || learningOutcomes.trim().isEmpty()) return null;
        return Collections.singletonList(mapLocalizedString(learningOutcomes));
    }

    private List<String> mapResources(String resources) {
        if (resources == null || resources.trim().isEmpty()) return null;
        return Collections.singletonList(resources);
    }

    private OOAPIAddress mapAddress(LiferayAddress address, LiferayGeoLocation geolocation) {
        OOAPIGeoLocation geoLoc = null;
        if (geolocation != null && geolocation.getLatitude() != null && geolocation.getLongitude() != null) {
            geoLoc = OOAPIGeoLocation.builder()
                    .latitude(geolocation.getLatitude())
                    .longitude(geolocation.getLongitude())
                    .build();
        }

        return OOAPIAddress.builder()
                .addressType("postal")
                .street(address.getStreet())
                .streetNumber(address.getStreetNumber() != null ? address.getStreetNumber().toString() : null)
                .additional(address.getAdditional() != null ? 
                        Collections.singletonList(mapLocalizedString(address.getAdditional())) : null)
                .postalCode(address.getPostalCode())
                .city(address.getCity())
                .countryCode(address.getCountryCode())
                .geolocation(geoLoc)
                .ext(new HashMap<>())
                .build();
    }

    private String parseDate(String dateString) {
        if (dateString == null || dateString.trim().isEmpty()) return null;
        try {
            return LocalDate.parse(dateString.substring(0, 10), DateTimeFormatter.ISO_LOCAL_DATE).toString();
        } catch (Exception e) {
            log.warn("Failed to parse date: {}", dateString, e);
            return null;
        }
    }
}
