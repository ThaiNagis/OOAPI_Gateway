package vn.edu.ctu.unified_ooapi_gateway.service.offering;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.offering.liferay.LiferayAssociation;
import vn.edu.ctu.unified_ooapi_gateway.dto.offering.liferay.LiferayAssociationResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.offering.liferay.LiferayResult;
import vn.edu.ctu.unified_ooapi_gateway.dto.offering.ooapi.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service("offeringAssociationTransformService")
@RequiredArgsConstructor
@Slf4j
public class AssociationTransformService {

    private final LiferayService liferayService;

    public Mono<AssociationsResponse> transformAssociationsForOffering(
            Long offeringId,
            Integer pageSize,
            Integer pageNumber,
            String associationType,
            String role,
            String state,
            String resultState,
            String q,
            String sort,
            String consumer) {

        return liferayService.getAssociationsForOffering(
                offeringId, pageSize, pageNumber, associationType, role, state, resultState, q, sort, consumer)
                .flatMap(this::transformAssociationResponse);
    }

    public Mono<AssociationsResponse> transformAssociationsForOfferingByErc(
            String offeringErc,
            Integer pageSize,
            Integer pageNumber,
            String associationType,
            String role,
            String state,
            String resultState,
            String q,
            String sort,
            String consumer) {

        // First get offering by ERC to get numeric ID
        return liferayService.getOfferingByErc(offeringErc)
                .flatMap(offering -> {
                    if (offering.getId() == null) {
                        log.warn("Offering not found for ERC: {}", offeringErc);
                        return Mono.just(AssociationsResponse.builder()
                                .pageSize(0)
                                .pageNumber(1)
                                .hasPreviousPage(false)
                                .hasNextPage(false)
                                .totalPages(0)
                                .items(new ArrayList<>())
                                .build());
                    }
                    // Then get associations using the numeric ID
                    return liferayService.getAssociationsForOffering(
                            offering.getId(), pageSize, pageNumber, associationType, role, state, resultState, q, sort, consumer)
                            .flatMap(this::transformAssociationResponse);
                })
                .onErrorResume(e -> {
                    log.error("Error fetching associations by ERC: {}", offeringErc, e);
                    return Mono.just(AssociationsResponse.builder()
                            .pageSize(0)
                            .pageNumber(1)
                            .hasPreviousPage(false)
                            .hasNextPage(false)
                            .totalPages(0)
                            .items(new ArrayList<>())
                            .build());
                });
    }

    private Mono<AssociationsResponse> transformAssociationResponse(LiferayAssociationResponse liferayResponse) {
        if (liferayResponse == null || liferayResponse.getItems() == null) {
            return Mono.just(AssociationsResponse.builder()
                    .pageSize(0)
                    .pageNumber(1)
                    .hasPreviousPage(false)
                    .hasNextPage(false)
                    .totalPages(0)
                    .items(new ArrayList<>())
                    .build());
        }

        return Flux.fromIterable(liferayResponse.getItems())
                .flatMap(this::transformSingleAssociation)
                .collectList()
                .map(associations -> {
                    int currentPage = liferayResponse.getPage() != null ? liferayResponse.getPage() : 1;
                    int lastPage = liferayResponse.getLastPage() != null ? liferayResponse.getLastPage() : 1;
                    int size = liferayResponse.getPageSize() != null ? liferayResponse.getPageSize() : 20;

                    return AssociationsResponse.builder()
                            .pageSize(size)
                            .pageNumber(currentPage)
                            .hasPreviousPage(currentPage > 1)
                            .hasNextPage(currentPage < lastPage)
                            .totalPages(lastPage)
                            .items(associations)
                            .build();
                });
    }

    private Mono<Association> transformSingleAssociation(LiferayAssociation liferay) {
        // Fetch result asynchronously if exists
        Mono<Result> resultMono = Mono.justOrEmpty(liferay.getR_resultAssociation_c_resultId())
                .flatMap(resultId -> liferayService.getResultById(resultId)
                        .map(this::transformResult)
                        .onErrorResume(e -> {
                            log.warn("Could not fetch result for association {}: {}",
                                    liferay.getId(), e.getMessage());
                            return Mono.empty();
                        }));

        // Transform consumers
        List<Consumer> consumers = null;
        if (liferay.getConsumers() != null && !liferay.getConsumers().isEmpty()) {
            consumers = liferay.getConsumers().stream()
                    .map(this::transformConsumer)
                    .collect(Collectors.toList());
        }

        List<Consumer> finalConsumers = consumers;

        return resultMono
                .map(result -> buildAssociation(liferay, result, finalConsumers))
                .switchIfEmpty(Mono.just(buildAssociation(liferay, null, finalConsumers)));
    }

    private Association buildAssociation(LiferayAssociation liferay, Result result, List<Consumer> consumers) {
        return Association.builder()
                .associationId(liferay.getExternalReferenceCode()) // Use ERC as UUID
                .associationType(extractKey(liferay.getAssociationType()))
                .role(extractKey(liferay.getRole()))
                .state(extractKey(liferay.getState()))
                .remoteState(extractKey(liferay.getRemoteState()))
                .consumers(consumers)
                .ext(liferay.getExt())
                .result(result)
                .person(Person.builder()
                        .personId(liferay.getR_associations_c_personsERC()) // Use person ERC as UUID
                        .primaryCode(null)
                        .build())
                .build();
    }

    private Result transformResult(LiferayResult liferay) {
        if (liferay == null) {
            return null;
        }

        // Transform studyLoad
        StudyLoad studyLoad = null;
        if (liferay.getStudyLoad() != null) {
            String key = liferay.getStudyLoad().get("key");
            Integer value = null;
            try {
                if (key != null && !key.isEmpty()) {
                    value = Integer.parseInt(key);
                }
            } catch (NumberFormatException e) {
                log.warn("Could not parse studyLoad value: {}", key);
            }

            studyLoad = StudyLoad.builder()
                    .studyLoadUnit("ects") // Default unit
                    .value(value)
                    .build();
        }

        return Result.builder()
                .state(liferay.getState())
                .pass(liferay.getPass())
                .comment(liferay.getComment())
                .score(liferay.getScore())
                .resultDate(liferay.getResultDate())
                .ext(liferay.getExt())
                .studyLoad(studyLoad)
                .build();
    }

    private Consumer transformConsumer(Map<String, Object> consumerMap) {
        if (consumerMap == null) {
            return null;
        }

        Consumer.ConsumerBuilder builder = Consumer.builder();

        if (consumerMap.containsKey("consumerKey")) {
            builder.consumerKey((String) consumerMap.get("consumerKey"));
        }

        // Add other custom attributes
        consumerMap.forEach((key, value) -> {
            if (!"consumerKey".equals(key)) {
                // You can add additional fields to Consumer DTO if needed
            }
        });

        return builder.build();
    }

    private String extractKey(Map<String, String> map) {
        if (map == null) {
            return null;
        }
        return map.get("key");
    }
}
