package vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * OOAPI Room DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OOAPIRoom {
    @JsonProperty("roomId")
    private String roomId;
    
    @JsonProperty("primaryCode")
    private PrimaryCode primaryCode;
    
    @JsonProperty("roomType")
    private String roomType;
    
    @JsonProperty("name")
    private List<LocalizedString> name;
    
    @JsonProperty("abbreviation")
    private String abbreviation;
    
    @JsonProperty("description")
    private List<LocalizedString> description;
    
    @JsonProperty("totalSeats")
    private Integer totalSeats;
    
    @JsonProperty("availableSeats")
    private Integer availableSeats;
    
    @JsonProperty("floor")
    private String floor;
    
    @JsonProperty("wing")
    private String wing;
    
    @JsonProperty("geolocation")
    private Geolocation geolocation;
    
    @JsonProperty("otherCodes")
    private List<Code> otherCodes;
    
    @JsonProperty("building")
    private String building;
    
    @JsonProperty("consumers")
    private List<Consumer> consumers;
    
    @JsonProperty("ext")
    private Map<String, Object> ext;
}
