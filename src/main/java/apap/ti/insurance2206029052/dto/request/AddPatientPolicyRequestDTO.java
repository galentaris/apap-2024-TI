package apap.ti.insurance2206029052.dto.request;

import jakarta.validation.constraints.*;

import apap.ti.insurance2206029052.model.Coverage;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class AddPatientPolicyRequestDTO {

    @NotBlank(message = "Nama Patient tidak boleh kosong")
    private String name;

    @NotBlank(message = "NIK tidak boleh kosong")
    private String nik;

    @NotBlank(message = "Email tidak boleh kosong")
    private String email;

    @NotNull(message = "Gender tidak boleh kosong")
    private Integer gender;

    @NotNull(message = "Date of Birth tidak boleh kosong")
    @DateTimeFormat(pattern = "dd-MM-yyyy")
    private Date birthDate;

    @NotNull(message = "Insurance Class tidak boleh kosong")
    private Integer pClass;

    @NotNull(message = "Expiry Date tidak boleh kosong")
    @DateTimeFormat(pattern = "dd-MM-yyyy")
    private Date expiryDate;

    @NotNull(message = "Company tidak boleh kosong")
    private UUID companyId;

    @NotNull(message = "Total Coverage tidak boleh kosong")
    private long totalCoverage;
}
