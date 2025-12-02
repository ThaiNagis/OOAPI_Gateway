package vn.edu.ctu.unified_ooapi_gateway.dto.buildings.ooapi;

import lombok.*;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Consumer {
    private String consumerKey;
    private String additional;
    private String attributes;
}