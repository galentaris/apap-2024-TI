package apap.ti.insurance2206029052.controller;

import org.springframework.web.bind.annotation.*;

import apap.ti.insurance2206029052.dto.request.SearchPatientDTO;
import apap.ti.insurance2206029052.dto.request.UpgradePatientRequestDTO;
import apap.ti.insurance2206029052.model.Patient;
import apap.ti.insurance2206029052.service.PatientServiceImpl;
import jakarta.validation.Valid;

import org.springframework.ui.*;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

@Controller
public class PatientController {
    @Autowired
    private PatientServiceImpl patientService;

    @GetMapping("/")
    private String home(Model model) {
        model.addAttribute("currentPage", "home");
        return "home";
    }

    @GetMapping("/patient/{id}/upgrade-class")
    public String getUpgradePatientPage(@PathVariable("id") UUID id, Model model) {
        Patient patient = patientService.getPatientById(id);
        UpgradePatientRequestDTO upgradePatientDTO = new UpgradePatientRequestDTO();
        upgradePatientDTO.setId(id);

        model.addAttribute("patient", patient);
        model.addAttribute("upgradePatientDTO", upgradePatientDTO);
        return "form-upgrade-patient";
    }

    @PostMapping("/patient/upgrade-class")
    public String upgradeClass(@Valid @ModelAttribute("upgradePatientDTO") UpgradePatientRequestDTO upgradePatientDTO,
            Model model) {
        Integer pClass = upgradePatientDTO.getPClass();
        
        Patient patient = patientService.getPatientById(upgradePatientDTO.getId());

        patient.setPClass(pClass);
        patientService.addPatient(patient);

        model.addAttribute("responseMessage",
                String.format("Class Pasien %s berhasil di upgrade menjadi class %d", patient.getName(),
                        patient.getPClass()));
        
        return "response/response-upgrade-patient";
    }
}
