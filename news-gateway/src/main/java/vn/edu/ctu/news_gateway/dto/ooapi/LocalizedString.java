package vn.edu.ctu.news_gateway.dto.ooapi;

import lombok.*;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocalizedString {
    private String language;
    private String value;
}