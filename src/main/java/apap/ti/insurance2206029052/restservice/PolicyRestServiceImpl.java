package apap.ti.insurance2206029052.restservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import apap.ti.insurance2206029052.model.Company;
import apap.ti.insurance2206029052.model.Patient;
import apap.ti.insurance2206029052.model.Policy;
import apap.ti.insurance2206029052.restdto.request.AddPolicyRequestRestDTO;
import apap.ti.insurance2206029052.restdto.response.CompanyResponseDTO;
import apap.ti.insurance2206029052.restdto.response.CoverageResponseDTO;
import apap.ti.insurance2206029052.restdto.response.PatientResponseDTO;
import apap.ti.insurance2206029052.restdto.response.PolicyResponseDTO;
import apap.ti.insurance2206029052.service.CompanyServiceImpl;
import apap.ti.insurance2206029052.service.PatientService;
import apap.ti.insurance2206029052.service.PatientServiceImpl;
import apap.ti.insurance2206029052.service.PolicyService;
import apap.ti.insurance2206029052.service.PolicyServiceImpl;

import java.util.ArrayList;
import java.util.List;

@Service
public class PolicyRestServiceImpl implements PolicyRestService {

    @Autowired
    private PolicyServiceImpl policyService;
    @Autowired
    private PatientServiceImpl patientService;
    @Autowired
    private CompanyServiceImpl companyService;

    @Override
    public PolicyResponseDTO getPolicyById(String id) throws Exception {
        Policy policy = policyService.getPolicyById(id);

        if (policy == null) {
            throw new Exception("Policy not found");
        }

        // Convert Policy to PolicyResponseDTO
        PolicyResponseDTO responseDTO = policyToResponseDTO(policy);

        return responseDTO;
    }

    @Override
    public PolicyResponseDTO addPolicy(String nik, AddPolicyRequestRestDTO policyDTO) throws Exception {
        // Validasi NIK
        Patient patient = patientService.getPatientByNIK(nik);
        if (patient == null) {
            throw new Exception("Pasien dengan NIK " + nik + " tidak ditemukan");
        }

        // Validasi Company ID
        Company company = companyService.getCompanyById(policyDTO.getCompanyId());
        if (company == null) {
            throw new Exception("Company dengan ID " + policyDTO.getCompanyId() + " tidak ditemukan");
        }

        // Generate Policy ID
        String policyId = policyService.generatePolicyId(patient, company);

        // Hitung Total Coverage
        Long totalCoverage = companyService.getTotalHargaCoverages(company.getListCoverage());

        // Periksa Limit Coverage Pasien
        boolean isAvailable = patientService.checkAvailableLimitRegistered(patient, totalCoverage);
        if (!isAvailable) {
            throw new Exception("Total coverage melebihi limit pasien");
        }

        // Buat Policy Baru
        Policy policy = new Policy();
        policy.setId(policyId);
        policy.setCompany(company);
        policy.setPatient(patient);
        policy.setTotalCoverage(totalCoverage);
        policy.setExpiryDate(policyDTO.getExpiryDate());
        policy.setStatus(0); // Status awal
        policy.setTotalCovered(0L);

        // Simpan Policy
        policyService.addPolicy(policy);

        // Konversi Policy ke PolicyResponseDTO
        PolicyResponseDTO responseDTO = policyToResponseDTO(policy);

        return responseDTO;
    }

    private PolicyResponseDTO policyToResponseDTO(Policy policy) {
        PolicyResponseDTO responseDTO = new PolicyResponseDTO();
        responseDTO.setId(policy.getId());
        responseDTO.setStatus(policy.getStatus());
        responseDTO.setExpiryDate(policy.getExpiryDate());
        responseDTO.setTotalCoverage(policy.getTotalCoverage());
        responseDTO.setTotalCovered(policy.getTotalCovered());
        responseDTO.setCreatedAt(policy.getCreatedAt());
        responseDTO.setUpdatedAt(policy.getUpdatedAt());

        // Map Patient
        PatientResponseDTO patientDTO = new PatientResponseDTO();
        patientDTO.setId(policy.getPatient().getId());
        patientDTO.setNik(policy.getPatient().getNik());
        patientDTO.setName(policy.getPatient().getName());
        patientDTO.setGender(policy.getPatient().getGender());
        patientDTO.setBirthDate(policy.getPatient().getBirthDate());
        patientDTO.setEmail(policy.getPatient().getEmail());
        patientDTO.setPClass(policy.getPatient().getPClass());
        patientDTO.setCreatedAt(policy.getPatient().getCreatedAt());
        patientDTO.setUpdatedAt(policy.getPatient().getUpdatedAt());
        responseDTO.setPatient(patientDTO);

        // Map Company
        CompanyResponseDTO companyDTO = new CompanyResponseDTO();
        companyDTO.setId(policy.getCompany().getId());
        companyDTO.setName(policy.getCompany().getName());
        companyDTO.setContact(policy.getCompany().getContact());
        companyDTO.setEmail(policy.getCompany().getEmail());
        companyDTO.setAddress(policy.getCompany().getAddress());
        companyDTO.setCreatedAt(policy.getCompany().getCreatedAt());
        companyDTO.setUpdatedAt(policy.getCompany().getUpdatedAt());

        // Map Coverages
        List<CoverageResponseDTO> coverageDTOList = new ArrayList<>();
        policy.getCompany().getListCoverage().forEach(coverage -> {
            CoverageResponseDTO coverageDTO = new CoverageResponseDTO();
            coverageDTO.setId(coverage.getId());
            coverageDTO.setName(coverage.getName());
            coverageDTO.setCoverageAmount(coverage.getCoverageAmount());
            coverageDTO.setCreatedAt(coverage.getCreatedAt());
            coverageDTO.setUpdatedAt(coverage.getUpdatedAt());
            coverageDTOList.add(coverageDTO);
        });
        companyDTO.setListCoverage(coverageDTOList);

        responseDTO.setCompany(companyDTO);

        return responseDTO;
    }
}
