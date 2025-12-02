package vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LocalizedString {
    private String language;
    private String value;
}