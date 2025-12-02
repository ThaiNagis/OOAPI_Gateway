package vn.edu.ctu.unified_ooapi_gateway.dto.buildings.liferay;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayAddress {
    private Long id;
    private String externalReferenceCode;
    private String street;
    private Integer streetNumber;
    private String description;
    private String hamletArea;
    private String city;
    private String postalCode;
    private String countryCode;
    private Map<String, Object> type;
    private String dateCreated;
    private String dateModified;
}

// package vn.edu.ctu.unified_ooapi_gateway.dto.buildings.liferay;

// import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
// import com.fasterxml.jackson.annotation.JsonProperty;
// import lombok.Data;
// import java.util.Map;

// @Data
// @JsonIgnoreProperties(ignoreUnknown = true)
// public class LiferayAddress {
//     private Long id;
//     private String externalReferenceCode;
    
//     // Address fields
//     private String street;
//     private Integer streetNumber;
//     private String description;
//     private String hamletArea;
    
//     // Relationships
//     @JsonProperty("r_address_c_xaPhuongId")
//     private Long xaPhuongId;
    
//     @JsonProperty("r_diaChi_c_tinhThanhPhoId")
//     private Long tinhThanhPhoId;
    
//     @JsonProperty("r_address_c_xaPhuongERC")
//     private String xaPhuongERC;
    
//     @JsonProperty("r_diaChi_c_tinhThanhPhoERC")
//     private String tinhThanhPhoERC;
    
//     // Type
//     private Map<String, Object> type;
    
//     // Metadata
//     private String dateCreated;
//     private String dateModified;
//     private Map<String, Object> status;
//     private Map<String, Object> creator;
// }