package vn.edu.ctu.education_specification_gateway.dto.ooapi;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LocalizedString {
    private String language;
    private String value;
}
