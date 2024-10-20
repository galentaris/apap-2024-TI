package apap.ti.insurance2206029052.restdto.response;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class PolicyResponseDTO {
    private String id;
    private Integer status;
    private Date expiryDate;
    private Long totalCoverage;
    private Long totalCovered;

    @JsonFormat(shape = JsonFormat.Shape.STRING, timezone = "Asia/Jakarta")
    private Date createdAt;

    @JsonFormat(shape = JsonFormat.Shape.STRING, timezone = "Asia/Jakarta")
    private Date updatedAt;

    private PatientResponseDTO patient;
    private CompanyResponseDTO company;
}
