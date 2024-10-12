package apap.ti.insurance2206029052.dto.request;

import jakarta.validation.constraints.*;

import apap.ti.insurance2206029052.model.Coverage;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class AddCompanyRequestDTO {

    @NotBlank(message = "Nama Company tidak boleh kosong")
    private String name;

    @NotBlank(message = "Email tidak boleh kosong")
    private String email;

    @NotBlank(message = "Contact tidak boleh kosong")
    private String contact;

    @NotBlank(message = "Address tidak boleh kosong")
    private String address;

    @NotNull(message = "Coverage Company tidak boleh kosong")
    private List<Coverage> listCoverage;

}
