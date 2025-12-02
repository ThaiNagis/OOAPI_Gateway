package vn.edu.ctu.unified_ooapi_gateway.service.buildings;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.buildings.liferay.*;
import vn.edu.ctu.unified_ooapi_gateway.dto.buildings.ooapi.*;
import java.util.*;

@Slf4j
@Service("buildingsTransformService")
@RequiredArgsConstructor
public class TransformService {

    private final LiferayService liferayService;

    public Mono<OOAPIBuildingResponse> transformToOOAPI(
            String primaryCode, Integer pageSize, Integer pageNumber, 
            String consumer, String q, String sort) {
        log.info("Ã°Å¸Å¡â‚¬ Starting OOAPI transformation with filters (primaryCode={}, pageSize={}, pageNumber={}, consumer={}, q={}, sort={})...",
                primaryCode, pageSize, pageNumber, consumer, q, sort);
        
        return liferayService.getBuildings(pageSize, pageNumber, q, sort)
            .flatMap(liferayResp -> {
                log.info("Ã°Å¸â€œÂ¦ Received {} buildings from Liferay",
                    liferayResp.getItems() != null ? liferayResp.getItems().size() : 0);

                return Flux.fromIterable(liferayResp.getItems())
                    .flatMap(building -> {
                        log.info("Ã°Å¸ÂÂ¢ Processing building: {}", building.getName());
                        return this.transformBuilding(building)
                            .onErrorResume(e -> {
                                log.error("Ã¢ÂÅ’ Error transforming building {}: {}",
                                    building.getName(), e.getMessage(), e);
                                // TiÃ¡ÂºÂ¿p tÃ¡Â»Â¥c vÃ¡Â»â€ºi building tiÃ¡ÂºÂ¿p theo thay vÃƒÂ¬ fail toÃƒÂ n bÃ¡Â»â„¢
                                return Mono.empty();
                            });
                    })
                    .collectList()
                    .map(items -> {
                        // Apply client-side filtering
                        List<OOAPIBuilding> filteredItems = applyFilters(items, primaryCode, consumer, q);
                        
                        // Apply client-side sorting if needed
                        List<OOAPIBuilding> sortedItems = applySorting(filteredItems, sort);
                        
                        log.info("Ã¢Å“â€¦ Successfully transformed {} buildings (filtered to {})", 
                                items.size(), sortedItems.size());
                        return buildResponse(liferayResp, sortedItems);
                    });
            });
    }

    /**
     * Apply client-side filters for OOAPI-specific parameters
     */
    private List<OOAPIBuilding> applyFilters(List<OOAPIBuilding> items, 
            String primaryCode, String consumer, String q) {
        return items.stream()
            .filter(building -> {
                // Filter by primaryCode
                if (primaryCode != null && !primaryCode.isEmpty()) {
                    if (building.getPrimaryCode() == null || 
                        !primaryCode.equals(building.getPrimaryCode().getCode())) {
                        return false;
                    }
                }
                
                // Filter by consumer
                if (consumer != null && !consumer.isEmpty()) {
                    if (building.getConsumers() == null || building.getConsumers().isEmpty()) {
                        return false;
                    }
                    // Check if any consumer matches the search term
                    boolean consumerFound = building.getConsumers().stream()
                        .anyMatch(c -> c != null && c.getConsumerKey() != null && 
                            c.getConsumerKey().equals(consumer));
                    if (!consumerFound) {
                        return false;
                    }
                }
                
                // Search filter (q) - search in name, abbreviation
                if (q != null && !q.isEmpty()) {
                    String searchTerm = q.toLowerCase();
                    boolean matchFound = false;
                    
                    // Search in names
                    if (building.getName() != null) {
                        matchFound = building.getName().stream()
                            .anyMatch(name -> name.getValue() != null && 
                                name.getValue().toLowerCase().contains(searchTerm));
                    }
                    
                    // Search in abbreviation
                    if (!matchFound && building.getAbbreviation() != null) {
                        matchFound = building.getAbbreviation().toLowerCase().contains(searchTerm);
                    }
                    
                    // Search in buildingId
                    if (!matchFound && building.getBuildingId() != null) {
                        matchFound = building.getBuildingId().toLowerCase().contains(searchTerm);
                    }
                    
                    if (!matchFound) {
                        return false;
                    }
                }
                
                return true;
            })
            .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Apply sorting based on OOAPI sort parameter
     * Format: "attribute" for ascending, "-attribute" for descending
     */
    private List<OOAPIBuilding> applySorting(List<OOAPIBuilding> items, String sort) {
        if (sort == null || sort.isEmpty()) {
            return items;
        }
        
        boolean descending = sort.startsWith("-");
        String attribute = descending ? sort.substring(1) : sort;
        
        java.util.Comparator<OOAPIBuilding> comparator = null;
        
        switch (attribute) {
            case "name":
                comparator = java.util.Comparator.comparing(b -> 
                    b.getName() != null && !b.getName().isEmpty() ? 
                    b.getName().get(0).getValue() : "");
                break;
            case "buildingId":
                comparator = java.util.Comparator.comparing(b -> 
                    b.getBuildingId() != null ? b.getBuildingId() : "");
                break;
            case "abbreviation":
                comparator = java.util.Comparator.comparing(b -> 
                    b.getAbbreviation() != null ? b.getAbbreviation() : "");
                break;
            default:
                // Default to name
                comparator = java.util.Comparator.comparing(b -> 
                    b.getName() != null && !b.getName().isEmpty() ? 
                    b.getName().get(0).getValue() : "");
        }
        
        if (descending) {
            comparator = comparator.reversed();
        }
        
        return items.stream()
            .sorted(comparator)
            .collect(java.util.stream.Collectors.toList());
    }

    /**

     * Transform mÃ¡Â»â„¢t building theo buildingId

     */

    public Mono<OOAPIBuilding> transformBuildingById(String buildingId) {

        log.info("Ã°Å¸Å¡â‚¬ Starting single building transformation for ID: {}", buildingId);
        return liferayService.getBuildingById(buildingId)
            .flatMap(this::transformBuilding)
            .doOnNext(building -> log.info("Ã¢Å“â€¦ Successfully transformed building: {}", buildingId))
            .doOnError(e -> log.error("Ã¢ÂÅ’ Error transforming building {}: {}", buildingId, e.getMessage(), e));

    }

    /**

     * Transform rooms for a building identified by externalReferenceCode

     * Returns paginated response matching OOAPI format

     */

    public Mono<OOAPIRoomResponse> transformRoomsByBuildingId(
            String buildingExternalReferenceCode,
            Integer pageSize, Integer pageNumber,
            String consumer, String q, String roomType, String sort) {
        log.info("Ã°Å¸Å¡Âª Transforming rooms for building ERC: {} with filters (pageSize={}, pageNumber={}, consumer={}, q={}, roomType={}, sort={})",
                buildingExternalReferenceCode, pageSize, pageNumber, consumer, q, roomType, sort);
        
        return liferayService.getRoomsForBuilding(buildingExternalReferenceCode, pageSize, pageNumber, q, sort)
            .flatMap(liferayResp -> {
                if (liferayResp.getItems() == null || liferayResp.getItems().isEmpty()) {
                    // Return empty response
                    return Mono.just(buildEmptyRoomResponse());
                }

                return Flux.fromIterable(liferayResp.getItems())
                    .flatMap(lr -> mapRoomWithGeolocation(lr)
                        .onErrorResume(e -> {
                            log.error("Ã¢ÂÅ’ Error mapping room {}: {}", lr.getName(), e.getMessage(), e);
                            return Mono.empty();
                        }))
                    .collectList()
                    .map(rooms -> {
                        // Apply client-side filtering
                        List<OOAPIRoom> filteredRooms = applyRoomFilters(rooms, consumer, q, roomType);
                        
                        // Apply client-side sorting
                        List<OOAPIRoom> sortedRooms = applyRoomSorting(filteredRooms, sort);
                        
                        log.info("Ã¢Å“â€¦ Transformed {} rooms for building {} (filtered to {})",
                                rooms.size(), buildingExternalReferenceCode, sortedRooms.size());
                        return buildRoomResponse(liferayResp, sortedRooms);
                    });

            });

    }

    /**
     * Apply client-side filters for rooms
     */
    private List<OOAPIRoom> applyRoomFilters(List<OOAPIRoom> items,
            String consumer, String q, String roomType) {
        return items.stream()
            .filter(room -> {
                // Filter by consumer
                if (consumer != null && !consumer.isEmpty()) {
                    if (room.getConsumers() == null || room.getConsumers().isEmpty()) {
                        return false;
                    }
                    boolean consumerFound = room.getConsumers().stream()
                        .anyMatch(c -> c != null && c.getConsumerKey() != null &&
                            c.getConsumerKey().equals(consumer));
                    if (!consumerFound) {
                        return false;
                    }
                }
                
                // Filter by roomType (hÃ¡Â»â€” trÃ¡Â»Â£ cÃ¡ÂºÂ£ tiÃ¡ÂºÂ¿ng ViÃ¡Â»â€¡t vÃƒÂ  tiÃ¡ÂºÂ¿ng Anh)
                if (roomType != null && !roomType.isEmpty()) {
                    if (room.getRoomType() == null) {
                        return false;
                    }
                    // Normalize input roomType to OOAPI format
                    String normalizedRoomType = normalizeRoomType(roomType);
                    if (!normalizedRoomType.equalsIgnoreCase(room.getRoomType())) {
                        return false;
                    }
                }
                
                // Search filter (q) - search in name, abbreviation, roomId
                if (q != null && !q.isEmpty()) {
                    String searchTerm = q.toLowerCase();
                    boolean matchFound = false;
                    
                    // Search in names
                    if (room.getName() != null) {
                        matchFound = room.getName().stream()
                            .anyMatch(name -> name.getValue() != null &&
                                name.getValue().toLowerCase().contains(searchTerm));
                    }
                    
                    // Search in abbreviation
                    if (!matchFound && room.getAbbreviation() != null) {
                        matchFound = room.getAbbreviation().toLowerCase().contains(searchTerm);
                    }
                    
                    // Search in roomId
                    if (!matchFound && room.getRoomId() != null) {
                        matchFound = room.getRoomId().toLowerCase().contains(searchTerm);
                    }
                    
                    if (!matchFound) {
                        return false;
                    }
                }
                
                return true;
            })
            .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Apply sorting for rooms based on OOAPI sort parameter
     */
    private List<OOAPIRoom> applyRoomSorting(List<OOAPIRoom> items, String sort) {
        if (sort == null || sort.isEmpty()) {
            return items;
        }
        
        boolean descending = sort.startsWith("-");
        String attribute = descending ? sort.substring(1) : sort;
        
        java.util.Comparator<OOAPIRoom> comparator = null;
        
        switch (attribute) {
            case "name":
                comparator = java.util.Comparator.comparing(r ->
                    r.getName() != null && !r.getName().isEmpty() ?
                    r.getName().get(0).getValue() : "");
                break;
            case "roomId":
                comparator = java.util.Comparator.comparing(r ->
                    r.getRoomId() != null ? r.getRoomId() : "");
                break;
            case "abbreviation":
                comparator = java.util.Comparator.comparing(r ->
                    r.getAbbreviation() != null ? r.getAbbreviation() : "");
                break;
            case "roomType":
                comparator = java.util.Comparator.comparing(r ->
                    r.getRoomType() != null ? r.getRoomType() : "");
                break;
            case "totalSeats":
                comparator = java.util.Comparator.comparing(r ->
                    r.getTotalSeats() != null ? r.getTotalSeats() : 0);
                break;
            case "availableSeats":
                comparator = java.util.Comparator.comparing(r ->
                    r.getAvailableSeats() != null ? r.getAvailableSeats() : 0);
                break;
            default:
                // Default to name
                comparator = java.util.Comparator.comparing(r ->
                    r.getName() != null && !r.getName().isEmpty() ?
                    r.getName().get(0).getValue() : "");
        }
        
        if (descending) {
            comparator = comparator.reversed();
        }
        
        return items.stream()
            .sorted(comparator)
            .collect(java.util.stream.Collectors.toList());
    }

    private OOAPIRoomResponse buildEmptyRoomResponse() {
        return OOAPIRoomResponse.builder()
            .pageSize(20)
            .pageNumber(1)
            .totalPages(0)
            .hasNextPage(false)
            .hasPreviousPage(false)
            .items(new ArrayList<>())
            .ext(new HashMap<>())
            .build();

    }

    private OOAPIRoomResponse buildRoomResponse(LiferayRoomResponse liferayResp, List<OOAPIRoom> items) {
        return OOAPIRoomResponse.builder()
            .pageSize(liferayResp.getPageSize() != null ? liferayResp.getPageSize() : 20)
            .pageNumber(liferayResp.getPage() != null ? liferayResp.getPage() : 1)
            .totalPages(liferayResp.getLastPage() != null ? liferayResp.getLastPage() : 1)
            .hasNextPage(liferayResp.getPage() != null && liferayResp.getLastPage() != null &&
                        liferayResp.getPage() < liferayResp.getLastPage())
            .hasPreviousPage(liferayResp.getPage() != null && liferayResp.getPage() > 1)
            .items(items)
            .ext(new HashMap<>())
            .build();

    }

    /**
     * Map room vÃ¡Â»â€ºi geolocation (async fetch)
     */

    private Mono<OOAPIRoom> mapRoomWithGeolocation(LiferayRoom lr) {
        log.info("  Ã°Å¸â€œÂ Mapping room: {} (ID: {}, GeoID: {})",
            lr.getName(), lr.getRoomID(), lr.getGeolocationId());
        // LÃ¡ÂºÂ¥y geolocation nÃ¡ÂºÂ¿u cÃƒÂ³ geoLocationId
        Mono<LiferayGeolocation> geoMono = (lr.getGeolocationId() != null
                ? liferayService.getGeolocation(lr.getGeolocationId())
                : Mono.just(new LiferayGeolocation()));
        return geoMono.map(geo -> {
            // Localized names
            List<LocalizedString> names = Arrays.asList(
                LocalizedString.builder()
                    .language("vi-VN")
                    .value(lr.getName())
                    .build(),

                LocalizedString.builder()
                    .language("en-GB")
                    .value(translateRoomName(lr.getName()))
                    .build()

            );

            // Description (tÃ¡ÂºÂ¡o tÃ¡Â»Â« room type nÃ¡ÂºÂ¿u cÃƒÂ³)

            List<LocalizedString> descriptions = new ArrayList<>();
            if (lr.getRoomType() != null && lr.getRoomType().containsKey("name")) {
                String typeNameVi = lr.getRoomType().get("name");
                descriptions.add(LocalizedString.builder()
                    .language("vi-VN")
                    .value(typeNameVi)
                    .build());

            }
            // Room type - chuyÃ¡Â»Æ’n Ã„â€˜Ã¡Â»â€¢i tÃ¡Â»Â« tiÃ¡ÂºÂ¿ng ViÃ¡Â»â€¡t sang tiÃ¡ÂºÂ¿ng Anh
            String roomTypeOOAPI = convertRoomType(lr.getRoomType());
            // Primary code
            PrimaryCode primaryCode = PrimaryCode.builder()
                .codeType("roomCode")
                .code(lr.getRoomID() != null ? lr.getRoomID() : String.valueOf(lr.getId()))
                .build();
            // Other codes
            List<Code> otherCodes = new ArrayList<>();
            otherCodes.add(Code.builder()
                .codeType("liferayId")
                .code(String.valueOf(lr.getId()))
                .build());
            if (lr.getExternalReferenceCode() != null) {
                otherCodes.add(Code.builder()
                    .codeType("externalReferenceCode")
                    .code(lr.getExternalReferenceCode())
                    .build());
            }

            // Building reference
            String buildingRef = lr.getBuildingERC() != null ? lr.getBuildingERC() :
                                (lr.getBuildingERC() != null ? lr.getBuildingERC() : null);
            // Build geolocation cho OOAPI
            Geolocation geolocation = null;
            if (geo != null && geo.getLatitude() != null && geo.getLongtituede() != null) {
                geolocation = Geolocation.builder()
                    .latitude(geo.getLatitude())
                    .longitude(geo.getLongtituede())
                    .build();
                log.info("    Ã°Å¸Å’Â Geolocation: ({}, {})", geo.getLatitude(), geo.getLongtituede());
            } else {
                log.warn("    Ã¢Å¡Â Ã¯Â¸Â  No geolocation found for room {}", lr.getName());
            }
            return OOAPIRoom.builder()
                .roomId(lr.getExternalReferenceCode() != null ? lr.getExternalReferenceCode() : String.valueOf(lr.getId()))
                .primaryCode(primaryCode)
                .roomType(roomTypeOOAPI)
                .abbreviation(lr.getAbbreviation())
                .name(names)
                .description(descriptions)
                .totalSeats(lr.getTotalSeats())
                .availableSeats(lr.getAvailableSeats())
                .floor(lr.getFloor())
                .wing(lr.getWing() != null && !lr.getWing().isEmpty() ? lr.getWing() : "None")
                .geolocation(geolocation)
                .otherCodes(otherCodes)
                .building(buildingRef)
                .consumers(new ArrayList<>())
                .ext(new HashMap<>())
                .build();

        });

    }

    /**
     * ChuyÃ¡Â»Æ’n Ã„â€˜Ã¡Â»â€¢i room type tÃ¡Â»Â« Liferay sang OOAPI format
     */

    private String convertRoomType(Map<String, String> roomType) {
        if (roomType == null || !roomType.containsKey("key")) {
            return "general space";
        }

        String key = roomType.get("key");
        // Mapping tÃ¡Â»Â« Liferay room type keys sang OOAPI room types
        switch (key) {
            case "studyRoom":
                return "lecture hall";
            case "examRoom":
                return "exam location";
            case "lab":
            case "laboratory":
                return "laboratory";
            case "office":
                return "office";
            case "meetingRoom":
                return "meeting room";
            case "library":
                return "library";
            case "computerRoom":
                return "computer lab";
            default:
                return "general space";
        }
    }

    /**
     * Normalize room type tÃ¡Â»Â« tiÃ¡ÂºÂ¿ng ViÃ¡Â»â€¡t hoÃ¡ÂºÂ·c tiÃ¡ÂºÂ¿ng Anh sang OOAPI format
     * HÃ¡Â»â€” trÃ¡Â»Â£ cÃ¡ÂºÂ£ input tiÃ¡ÂºÂ¿ng ViÃ¡Â»â€¡t (PhÃƒÂ²ng hÃ¡Â»Âc lÃƒÂ½ thuyÃ¡ÂºÂ¿t) vÃƒÂ  tiÃ¡ÂºÂ¿ng Anh (lecture hall)
     */
    private String normalizeRoomType(String input) {
        if (input == null || input.isEmpty()) {
            return "general space";
        }
        
        String normalized = input.toLowerCase().trim();
        
        // Mapping tiÃ¡ÂºÂ¿ng ViÃ¡Â»â€¡t sang OOAPI format
        switch (normalized) {
            case "phÃƒÂ²ng hÃ¡Â»Âc lÃƒÂ½ thuyÃ¡ÂºÂ¿t":
            case "giÃ¡ÂºÂ£ng Ã„â€˜Ã†Â°Ã¡Â»Âng":
            case "lecture hall":
                return "lecture hall";
                
            case "phÃƒÂ²ng thÃƒÂ­ nghiÃ¡Â»â€¡m":
            case "laboratory":
            case "lab":
                return "laboratory";
                
            case "phÃƒÂ²ng mÃƒÂ¡y tÃƒÂ­nh":
            case "phÃƒÂ²ng mÃƒÂ¡y":
            case "computer lab":
            case "computer room":
                return "computer lab";
                
            case "vÃ„Æ’n phÃƒÂ²ng":
            case "office":
                return "office";
                
            case "phÃƒÂ²ng hÃ¡Â»Âp":
            case "phÃƒÂ²ng hÃ¡Â»â„¢i nghÃ¡Â»â€¹":
            case "meeting room":
            case "conference room":
                return "meeting room";
                
            case "thÃ†Â° viÃ¡Â»â€¡n":
            case "library":
                return "library";
                
            case "phÃƒÂ²ng thi":
            case "exam location":
            case "exam room":
                return "exam location";
                
            case "khÃƒÂ´ng gian lÃƒÂ m viÃ¡Â»â€¡c":
            case "workspace":
                return "workspace";
                
            case "phÃƒÂ²ng sinh hoÃ¡ÂºÂ¡t chung":
            case "phÃƒÂ²ng Ã„â€˜a nÃ„Æ’ng":
            case "general purpose":
            case "general space":
                return "general space";
                
            default:
                // NÃ¡ÂºÂ¿u khÃƒÂ´ng match, trÃ¡ÂºÂ£ vÃ¡Â»Â input gÃ¡Â»â€˜c (cÃƒÂ³ thÃ¡Â»Æ’ Ã„â€˜ÃƒÂ£ lÃƒÂ  OOAPI format)
                return normalized;
        }
    }

    /**

     * DÃ¡Â»â€¹ch tÃƒÂªn phÃƒÂ²ng sang tiÃ¡ÂºÂ¿ng Anh

     */

    private String translateRoomName(String name) {
        if (name == null) return "";
        return name
            .replace("PhÃƒÂ²ng", "Room")
            .replace("P.", "Room ");

    }

    private Mono<OOAPIBuilding> transformBuilding(LiferayBuilding lf) {
        log.info("Ã°Å¸ÂÂ¢ Transforming building: {} (ID: {}, AddressID: {}, CodeID: {})",
            lf.getName(), lf.getId(), lf.getAddressId(), lf.getCodeId());
        // LÃ¡ÂºÂ¥y thÃƒÂ´ng tin address nÃ¡ÂºÂ¿u cÃƒÂ³ addressId
        Mono<LiferayAddress> addressMono = (lf.getAddressId() != null
                ? liferayService.getAddress(lf.getAddressId())
                : Mono.just(new LiferayAddress()));

        // LÃ¡ÂºÂ¥y geolocation nÃ¡ÂºÂ¿u cÃƒÂ³ addressId

        Mono<LiferayGeolocationResponse> geolocationMono = (lf.getAddressId() != null
                ? liferayService.getGeolocationsByAddressId(lf.getAddressId())
                : Mono.just(new LiferayGeolocationResponse()));

        // LÃ¡ÂºÂ¥y code nÃ¡ÂºÂ¿u cÃƒÂ³ codeId

        Mono<LiferayCode> codeMono = (lf.getCodeId() != null
                ? liferayService.getCode(lf.getCodeId())
                : Mono.just(new LiferayCode()));

        // KÃ¡ÂºÂ¿t hÃ¡Â»Â£p cÃ¡ÂºÂ£ address, geolocation vÃƒÂ  code
        return Mono.zip(addressMono, geolocationMono, codeMono)
            .map(tuple -> {
                LiferayAddress addr = tuple.getT1();
                LiferayGeolocationResponse geoResp = tuple.getT2();
                LiferayCode code = tuple.getT3();
                log.info("  Ã°Å¸â€œÂ Address: {} {}, {} (Type: {})",
                    addr.getStreet(),
                    addr.getStreetNumber(),
                    addr.getCity(),
                    addr.getType() != null ? addr.getType().get("name") : "N/A");
                // XÃ¡Â»Â­ lÃƒÂ½ Code data
                String codeTypeKey = "identifier"; // default
                String codeValue = lf.getBuildingID(); // fallback
                if (code != null && code.getCode() != null && !code.getCode().isEmpty()) {
                    codeValue = code.getCode();
                    if (code.getCodeType() != null && code.getCodeType().containsKey("key")) {
                        codeTypeKey = (String) code.getCodeType().get("key");
                    }
                    log.info("  Ã°Å¸â€œâ€¹ Code: {} (type: {})", codeValue, codeTypeKey);
                } else {
                    log.warn("  Ã¢Å¡Â Ã¯Â¸Â  No code found, using buildingID as fallback: {}", codeValue);
                }

                // LÃ¡ÂºÂ¥y geolocation Ã„â€˜Ã¡ÂºÂ§u tiÃƒÂªn nÃ¡ÂºÂ¿u cÃƒÂ³
                LiferayGeolocation geo = (geoResp.getItems() != null && !geoResp.getItems().isEmpty())
                    ? geoResp.getItems().get(0)
                    : null;

                if (geo != null) {
                    log.info("  Ã°Å¸Å’Â Geolocation: ({}, {})", geo.getLatitude(), geo.getLongtituede());
                } else {
                    log.warn("  Ã¢Å¡Â Ã¯Â¸Â  No geolocation found, using default CTU coordinates");
                }

                // Build geolocation cho OOAPI
                Geolocation.GeolocationBuilder geoBuilder = Geolocation.builder();
                if (geo != null) {
                    geoBuilder.latitude(geo.getLatitude());
                    // LÃ†Â°u ÃƒÂ½: Liferay cÃƒÂ³ typo "longtituede"
                    geoBuilder.longitude(geo.getLongtituede());
                } else {
                    // Default geolocation cho CTU
                    geoBuilder.latitude(10.031566534091715);
                    geoBuilder.longitude(105.76784585160718);
                }

                return OOAPIBuilding.builder()
                    .buildingId(lf.getExternalReferenceCode())
                    .primaryCode(PrimaryCode.builder()
                        .codeType(codeTypeKey)
                        .code(codeValue)
                        .build())
                    .abbreviation(lf.getAbbreviation())
                    .name(Arrays.asList(
                        LocalizedString.builder()
                            .language("vi-VN")
                            .value(lf.getName())
                            .build(),
                        LocalizedString.builder()
                            .language("en-GB")
                            .value(translate(lf.getName()))
                            .build()
                    ))
                    .description(Arrays.asList(
                        LocalizedString.builder()
                            .language("vi-VN")
                            .value(addr.getDescription() != null ? addr.getDescription() : "TÃƒÂ²a nhÃƒÂ  " + lf.getName())
                            .build()
                    ))
                    .address(OOAPIAddress.builder()
                        .addressType(getAddressType(addr))
                        .street(addr.getStreet() != null ? addr.getStreet() : "")
                        .streetNumber(addr.getStreetNumber() != null ? addr.getStreetNumber().toString() : "")
                        .city(addr.getCity() != null ? addr.getCity() : "Can Tho")
                        .postalCode(addr.getPostalCode() != null ? addr.getPostalCode() : "")
                        .countryCode(addr.getCountryCode() != null ? addr.getCountryCode() : "VN")
                        .additional(buildAdditional(addr))
                        .geolocation(geoBuilder.build())
                        .ext(new HashMap<>())
                        .build())
                    .otherCodes(Arrays.asList(
                        Code.builder()
                            .codeType("liferayId")
                            .code(String.valueOf(lf.getId()))
                            .build()
                    ))
                    .consumers(new ArrayList<>())
                    .ext(new HashMap<>())
                    .build();
            });
    }

    private String getAddressType(LiferayAddress addr) {
        // LÃ¡ÂºÂ¥y trÃ¡Â»Â±c tiÃ¡ÂºÂ¿p tÃ¡Â»Â« type.name cÃ¡Â»Â§a Liferay (picklist)
        if (addr.getType() != null && addr.getType().containsKey("name")) {
            String typeName = (String) addr.getType().get("name");
            // TrÃ¡ÂºÂ£ vÃ¡Â»Â tÃƒÂªn type tÃ¡Â»Â« Liferay (VD: "TrÃ¡Â»Â¥ sÃ¡Â»Å¸ chÃƒÂ­nh", "CÃ†Â¡ sÃ¡Â»Å¸ 2", etc.)
            return typeName != null ? typeName : "postal";
        }
        return "postal";
    }

    private List<LocalizedString> buildAdditional(LiferayAddress addr) {
        List<LocalizedString> additional = new ArrayList<>();
        if (addr.getHamletArea() != null && !addr.getHamletArea().isEmpty()) {
            additional.add(LocalizedString.builder()
                .language("vi-VN")
                .value(addr.getHamletArea())
                .build());
        }
        return additional;
    }

    private OOAPIBuildingResponse buildResponse(LiferayBuildingResponse lf,List<OOAPIBuilding> items) {
        return OOAPIBuildingResponse.builder()
            .pageSize(lf.getPageSize())
            .pageNumber(lf.getPage())
            .totalPages(lf.getLastPage())
            .hasNextPage(lf.getPage() < lf.getLastPage())
            .hasPreviousPage(lf.getPage() > 1)
            .items(items)
            .ext(new HashMap<>())
            .build();
    }

    private String translate(String text) {
        return text.replace("NhÃƒÂ  hÃ¡Â»Âc", "Building");
    }
}