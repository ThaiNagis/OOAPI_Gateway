package vn.edu.ctu.unified_ooapi_gateway.dto.academic_sessions.ooapi;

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
