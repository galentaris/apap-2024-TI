package apap.ti.insurance2206029052.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class SearchPatientDTO {
    @NotNull(message = "NIK tidak boleh kosong")
    private String nik;

}