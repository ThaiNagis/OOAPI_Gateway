package vn.edu.ctu.organizations_gateway.dto.ooapi;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Consumer {
    private String consumerKey;
    private String additional;
    private String attributes;
}