package vn.edu.ctu.organizations_gateway.dto.ooapi;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Geolocation {
    private Double latitude;
    private Double longitude;
}