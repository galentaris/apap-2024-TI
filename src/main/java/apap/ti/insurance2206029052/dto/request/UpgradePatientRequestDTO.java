package apap.ti.insurance2206029052.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class UpgradePatientRequestDTO {
    @NotNull(message = "Insurance Class tidak boleh kosong")
    private Integer pClass;

    private UUID id;
}