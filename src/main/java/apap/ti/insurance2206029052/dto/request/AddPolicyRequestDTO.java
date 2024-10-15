package apap.ti.insurance2206029052.dto.request;

import jakarta.validation.constraints.*;


import java.util.Date;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class AddPolicyRequestDTO {
    @NotNull(message = "Expiry Date tidak boleh kosong")
    @DateTimeFormat(pattern = "dd-MM-yyyy")
    private Date expiryDate;

    @NotNull(message = "Company tidak boleh kosong")
    private UUID companyId;

    @NotNull(message = "Total Coverage tidak boleh kosong")
    private long totalCoverage;
}
