package ctu.edu.vn.academic_sessions_gateway.dto.ooapi;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocalizedString {
    private String language;
    private String value;
}