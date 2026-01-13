package vn.edu.ctu.unified_ooapi_gateway.dto.person.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OOAPIGroup {
    
    @JsonProperty("groupId")
    private String groupId;
    
    @JsonProperty("primaryCode")
    private PrimaryCode primaryCode;
    
    @JsonProperty("groupType")
    private String groupType;
    
    @JsonProperty("name")
    private List<LocalizedString> name;
    
    @JsonProperty("description")
    private List<LocalizedString> description;
    
    @JsonProperty("startDate")
    private String startDate;
    
    @JsonProperty("endDate")
    private String endDate;
    
    @JsonProperty("personCount")
    private Integer personCount;
    
    @JsonProperty("otherCodes")
    private List<Code> otherCodes;
    
    @JsonProperty("consumers")
    private List<Consumer> consumers;
    
    @JsonProperty("organization")
    private String organization;
    
    @JsonProperty("ext")
    private Object ext;
}
