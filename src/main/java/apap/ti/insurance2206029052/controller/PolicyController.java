package apap.ti.insurance2206029052.controller;

import org.springframework.web.bind.annotation.*;

import apap.ti.insurance2206029052.dto.request.AddCompanyRequestDTO;
import apap.ti.insurance2206029052.dto.request.AddPolicyRequestDTO;
import apap.ti.insurance2206029052.dto.request.AddPatientPolicyRequestDTO;
import apap.ti.insurance2206029052.dto.request.SearchPatientDTO;
import apap.ti.insurance2206029052.dto.request.UpdatePolicyRequestDTO;
import apap.ti.insurance2206029052.model.Company;
import apap.ti.insurance2206029052.model.Coverage;
import apap.ti.insurance2206029052.model.Patient;
import apap.ti.insurance2206029052.model.Policy;
import apap.ti.insurance2206029052.repository.PolicyDb;
import apap.ti.insurance2206029052.service.CompanyServiceImpl;
import apap.ti.insurance2206029052.service.PatientServiceImpl;
import apap.ti.insurance2206029052.service.PolicyServiceImpl;
import jakarta.validation.Valid;

import org.springframework.ui.*;
import org.springframework.validation.BindingResult;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.MergedAnnotations.Search;
import org.springframework.stereotype.Controller;

@Controller
public class PolicyController {
    private final PolicyServiceImpl policyService;
    private final PatientServiceImpl patientService;
    private final CompanyServiceImpl companyService;

    // Constructor Injection
    public PolicyController(PolicyServiceImpl policyService, 
                            PatientServiceImpl patientService,
                            CompanyServiceImpl companyService) {
        this.policyService = policyService;
        this.patientService = patientService;
        this.companyService = companyService;
    }


    @GetMapping("/policy/all")
    public String getPolicy(
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "minCoverage", required = false) Long minCoverage,
            @RequestParam(value = "maxCoverage", required = false) Long maxCoverage,
            Model model) {
        List<Policy> listPolicy = policyService.getFilteredPolicies(status, minCoverage, maxCoverage);

        model.addAttribute("listPolicy", listPolicy);
        model.addAttribute("currentPage", "policy");
        return "viewall-policy";
    }

    @GetMapping("/policy/{id}")
    public String getDetailPolicy(@PathVariable("id") String id, Model model) {
        Policy policy = policyService.getPolicyById(id);
        model.addAttribute("policy", policy);

        return "view-policy";
    }

    @GetMapping("/policy/create/search-patient")
    public String getSearchPatientPage(Model model) {
        model.addAttribute("searchPatientDTO", new SearchPatientDTO());
        return "createpolicy/form-search-patient";
    }

    @PostMapping("/policy/create/search-patient")
    public String searchPatientByNIK(@Valid @ModelAttribute("searchPatientDTO") SearchPatientDTO searchPatientDTO,
            Model model) {
        String nik = searchPatientDTO.getNik();

        Patient patient = patientService.getPatientByNIK(nik);

        if (patient != null) {
            model.addAttribute("patient", patient);
            return "createpolicy/patient-found";
        } else {
            model.addAttribute("nik", nik);
            return "error/patient-notfound";
        }
    }

    @GetMapping("/policy/create-with-patient")
    public String getCreateWithPatientPage(Model model) {
        List<Company> listCompany = companyService.getAllCompanies();
        AddPatientPolicyRequestDTO patientPolicyDTO = new AddPatientPolicyRequestDTO();

        model.addAttribute("patientPolicyDTO", patientPolicyDTO);
        model.addAttribute("listCompany", listCompany);
        return "createpolicy/form-new-patient";
    }

    @PostMapping("/policy/create-with-patient")
    public String createWithPatientPage(
            @Valid @ModelAttribute("patientPolicyDTO") AddPatientPolicyRequestDTO patientPolicyDTO,
            BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("listCompany", companyService.getAllCompanies());
            return "createpolicy/form-new-patient";
        }

        var patient = new Patient();
        patient.setName(patientPolicyDTO.getName());
        patient.setNik(patientPolicyDTO.getNik());
        patient.setEmail(patientPolicyDTO.getEmail());
        patient.setGender(patientPolicyDTO.getGender());
        patient.setBirthDate(patientPolicyDTO.getBirthDate());
        patient.setPClass(patientPolicyDTO.getPClass());

        Company tempCompany = companyService.getCompanyById(patientPolicyDTO.getCompanyId());
        String policyId = policyService.generatePolicyId(patient, tempCompany);

        var policy = new Policy();
        policy.setId(policyId);
        policy.setCompany(tempCompany);
        policy.setPatient(patient);
        policy.setTotalCoverage(companyService.getTotalHargaCoverages(tempCompany.getListCoverage()));
        policy.setExpiryDate(patientPolicyDTO.getExpiryDate());
        policy.setStatus(0);

        long tempTotalCovered = 0;
        policy.setTotalCovered(tempTotalCovered);

        if (patientService.checkAvailableLimit(patient, policy.getTotalCoverage())) {
            patientService.addPatient(patient);
            policyService.addPolicy(policy);
        } else {
            model.addAttribute("patient", patient);
            model.addAttribute("currentTotalCoverage", policy.getTotalCoverage());
            return "error/patient-exceed-limit";
        }

        model.addAttribute("responseMessage",
                String.format("Berhasil menambahkan Patient Nama: %s dan Policy Id: %s", patient.getName(),
                        policy.getId()));

        return "response/response-policy";
    }

    @GetMapping("/policy/load-coverage")
    @ResponseBody
    public Map<String, Object> loadCoverage(@RequestParam("companyId") UUID companyId) {
        Company company = companyService.getCompanyById(companyId);
        List<Coverage> listCoverage = company.getListCoverage();

        long totalCoverage = companyService.getTotalHargaCoverages(listCoverage);

        Map<String, Object> response = new HashMap<>();
        response.put("listCoverage", listCoverage);
        response.put("totalCoverage", totalCoverage);

        return response;
    }

    @GetMapping("/policy/{nik}/create")
    public String getRegisteredPatientPage(@PathVariable("nik") String nik, Model model) {
        List<Company> listCompany = companyService.getAllCompanies();
        AddPolicyRequestDTO policyDTO = new AddPolicyRequestDTO();
        Patient patient = patientService.getPatientByNIK(nik);

        model.addAttribute("policyDTO", policyDTO);
        model.addAttribute("listCompany", listCompany);
        model.addAttribute("patient", patient);
        return "createpolicy/form-registered-patient";

    }

    @PostMapping("/policy/{nik}/create")
    public String createPolicyRegisteredPatientPage(@PathVariable("nik") String nik,
            @Valid @ModelAttribute("policyDTO") AddPolicyRequestDTO policyDTO,
            BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("listCompany", companyService.getAllCompanies());
            return "createpolicy/form-registered-patient";
        }

        Patient patient = patientService.getPatientByNIK(nik);
        Company tempCompany = companyService.getCompanyById(policyDTO.getCompanyId());
        String policyId = policyService.generatePolicyId(patient, tempCompany);

        var policy = new Policy();
        policy.setId(policyId);
        policy.setCompany(tempCompany);
        policy.setPatient(patient);
        policy.setTotalCoverage(companyService.getTotalHargaCoverages(tempCompany.getListCoverage()));
        policy.setExpiryDate(policyDTO.getExpiryDate());
        policy.setStatus(0);

        long tempTotalCovered = 0;
        policy.setTotalCovered(tempTotalCovered);

        if (patientService.checkAvailableLimitRegistered(patient, policy.getTotalCoverage())) {
            policyService.addPolicy(policy);
        } else {
            model.addAttribute("patient", patient);
            model.addAttribute("currentTotalCoverage", policy.getTotalCoverage());
            return "error/patient-exceed-limit";
        }

        model.addAttribute("responseMessage",
                String.format("Berhasil menambahkan Policy Id: %s",
                        policy.getId()));

        return "response/response-policy";
    }

    @GetMapping("/policy/{id}/update")
    public String getUpdatePolicyPage(@PathVariable("id") String id, Model model) {
        Policy policy = policyService.getPolicyById(id);
        UpdatePolicyRequestDTO policyDTO = new UpdatePolicyRequestDTO();

        policyDTO.setPolicyId(policy.getId());
        policyDTO.setExpiryDate(policy.getExpiryDate());

        model.addAttribute("policy", policy);
        model.addAttribute("policyDTO", policyDTO);
        return "form-update-policy";
    }

    @PostMapping("/policy/update")
    public String UpdatePolicyPage(@Valid @ModelAttribute("policyDTO") UpdatePolicyRequestDTO policyDTO,
            BindingResult bindingResult, Model model) {
        Policy policy = policyService.getPolicyById(policyDTO.getPolicyId());

        var policyFromDTO = new Policy();
        policyFromDTO.setId(policy.getId());
        policyFromDTO.setExpiryDate(policyDTO.getExpiryDate());

        policyService.updatePolicy(policyFromDTO);

        model.addAttribute("responseMessage",
                String.format("Data Polis %s berhasil diubah",
                        policy.getId()));

        model.addAttribute("policy", policy);
        model.addAttribute("policyDTO", policyDTO);
        return "response/response-policy";
    }

    @GetMapping("/policy/{id}/delete")
    public String deleteCompany(@PathVariable("id") String id, Model model) {
        Policy policy = policyService.getPolicyById(id);

        String stringResponse = String.format("Berhasil menghapus data Policy dengan ID %s", policy.getId());
        policyService.deletePolicy(policy);
        
        model.addAttribute("responseMessage", stringResponse);

        return "response/response-policy";
    }

    @GetMapping("/policy/stat")
    public String getPolicyStatistics(@RequestParam(value = "period", required = false, defaultValue = "Monthly") String period,
                                      @RequestParam(value = "year", required = false, defaultValue = "2024") String year,
                                      Model model) {
        // Mendapatkan data statistik berdasarkan periode dan tahun
        List<Integer> chartData = policyService.getPolicyStatistics(period, year);
        List<String> labels = policyService.getLabels(period);

        model.addAttribute("chartData", chartData);
        model.addAttribute("labels", labels);
        model.addAttribute("periodName", period.equals("Monthly") ? "Month" : "Quarter");
        model.addAttribute("selectedPeriod", period);
        model.addAttribute("selectedYear", year);

        return "view-policy-statistics";
    }
}
