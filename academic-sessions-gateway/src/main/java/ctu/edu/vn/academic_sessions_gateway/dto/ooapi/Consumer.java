package ctu.edu.vn.academic_sessions_gateway.dto.ooapi;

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
