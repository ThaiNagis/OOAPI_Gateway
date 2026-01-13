package vn.edu.ctu.unified_ooapi_gateway.dto.person.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/**
 * Response for successful POST /persons (201 Created)
 * Based on OOAPI v5 specification
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OOAPIPersonCreateResponse {
    private String personId; // required - UUID of created person
    private List<LocalizedString> message; // required - non-empty
    private String redirect; // <uri> - optional deeplink URL
}
