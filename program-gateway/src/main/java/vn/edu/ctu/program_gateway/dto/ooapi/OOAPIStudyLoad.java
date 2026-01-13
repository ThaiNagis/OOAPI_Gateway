package vn.edu.ctu.program_gateway.dto.ooapi;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OOAPIStudyLoad {
    private String studyLoadUnit; // Ví dụ: "Tín chỉ"
    private String value; // Ví dụ: "156"
}