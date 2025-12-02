package vn.edu.ctu.unified_ooapi_gateway.dto.buildings.ooapi;


import lombok.*;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Geolocation {
    private Double latitude;
    private Double longitude;
}