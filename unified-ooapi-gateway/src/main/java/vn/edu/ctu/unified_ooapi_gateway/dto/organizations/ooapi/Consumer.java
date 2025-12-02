package vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Consumer {
    private String consumerKey;
    private String additional;
    private String attributes;
}