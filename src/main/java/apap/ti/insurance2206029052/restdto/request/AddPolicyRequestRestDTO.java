package apap.ti.insurance2206029052.restdto.request;

import java.util.Date;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

import org.springframework.format.annotation.DateTimeFormat;

@Data
@NoArgsConstructor
public class AddPolicyRequestRestDTO {

    @NotNull(message = "Company ID tidak boleh kosong")
    private UUID companyId;

    @NotNull(message = "Expiry date tidak boleh kosong")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date expiryDate;

}
