package vn.edu.ctu.unified_ooapi_gateway.dto.news.ooapi;

import lombok.*;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocalizedString {
    private String language;
    private String value;
}