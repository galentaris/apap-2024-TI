package apap.ti.insurance2206029052.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import apap.ti.insurance2206029052.dto.request.AddCompanyRequestDTO;
import apap.ti.insurance2206029052.dto.request.UpdateCompanyRequestDTO;
import apap.ti.insurance2206029052.model.Company;
import apap.ti.insurance2206029052.model.Coverage;
import apap.ti.insurance2206029052.service.CompanyServiceImpl;
import apap.ti.insurance2206029052.service.CoverageServiceImpl;
import jakarta.validation.Valid;

@Controller
public class CompanyController {
    @Autowired
    private CompanyServiceImpl companyService;

    @Autowired
    private CoverageServiceImpl coverageService;

    @GetMapping("/company/all")
    public String getCompanies(Model model) {
        List<Company> companies = companyService.getAllCompanies();
        model.addAttribute("companies", companies);
        model.addAttribute("currentPage", "company");

        return "viewall-company";
    }

    @GetMapping("/company/{id}")
    public String getDetailCompany(@PathVariable("id") UUID id, Model model) {
        Company company = companyService.getCompanyById(id);
        model.addAttribute("company", company);

        return "view-company";
    }

    @GetMapping("/company/add")
    public String addCompanyForm(Model model) {

        var companyDTO = new AddCompanyRequestDTO();

        model.addAttribute("companyDTO", companyDTO);
        model.addAttribute("listCoverage", coverageService.getAllCoverage());

        return "form-add-company";
    }

    @PostMapping("/company/add")
    public String addCompany(@Valid @ModelAttribute("companyDTO") AddCompanyRequestDTO companyDTO,
            BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("listCoverage", coverageService.getAllCoverage());
            return "form-add-company";
        }

        var company = new Company();
        company.setName(companyDTO.getName());
        company.setEmail(companyDTO.getEmail());
        company.setContact(companyDTO.getContact());
        company.setAddress(companyDTO.getAddress());
        company.setListCoverage(companyDTO.getListCoverage());

        companyService.addCompany(company);

        model.addAttribute("responseMessage",
                String.format("Berhasil menambahkan Company %s", company.getName()));

        return "response/response-company";
    }

    @PostMapping(value = "/company/add", params = { "addRow" })
    public String addRowCoverageCompany(@ModelAttribute AddCompanyRequestDTO companyDTO, Model model) {
        if (companyDTO.getListCoverage() == null || companyDTO.getListCoverage().isEmpty()) {
            companyDTO.setListCoverage(new ArrayList<>());
        }

        companyDTO.getListCoverage().add(new Coverage());

        model.addAttribute("listCoverageExisting", coverageService.getAllCoverage());
        model.addAttribute("companyDTO", companyDTO);
        return "form-add-company";
    }

    @PostMapping(value = "/company/add", params = { "deleteRow" })
    public String deleteRowCoverageCompany(@ModelAttribute AddCompanyRequestDTO companyDTO,
            @RequestParam("deleteRow") int row, Model model) {

        companyDTO.getListCoverage().remove(row);

        model.addAttribute("listCoverageExisting", coverageService.getAllCoverage());
        model.addAttribute("companyDTO", companyDTO);
        return "form-add-company";
    }

    @GetMapping("/company/{id}/update")
    public String updateCompanyForm(@PathVariable("id") UUID id, Model model) {
        // Ambil company berdasarkan ID
        var company = companyService.getCompanyById(id);

        // Inisialisasi DTO dan isi field dari entity Company
        var companyDTO = new UpdateCompanyRequestDTO();
        companyDTO.setId(company.getId());
        companyDTO.setName(company.getName());
        companyDTO.setEmail(company.getEmail());
        companyDTO.setContact(company.getContact());
        companyDTO.setAddress(company.getAddress());

        // Set listCoverage ke companyDTO
        companyDTO.setListCoverage(company.getListCoverage() != null ? company.getListCoverage() : new ArrayList<>());

        // Kirim data ke view
        model.addAttribute("companyDTO", companyDTO);
        model.addAttribute("listCoverageExisting", coverageService.getAllCoverage()); // Coverage yang sudah ada

        return "form-update-company";
    }

    @PostMapping("/company/{id}/update")
    public String updateCompany(@Valid @ModelAttribute("companyDTO") UpdateCompanyRequestDTO companyDTO,
            BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("listCoverageExisting", coverageService.getAllCoverage());
            return "form-update-company";
        }

        // Fetch the existing company from the database
        Company companyFromDB = companyService.getCompanyById(companyDTO.getId());

        // Update the basic fields
        companyFromDB.setName(companyDTO.getName());
        companyFromDB.setEmail(companyDTO.getEmail());
        companyFromDB.setContact(companyDTO.getContact());
        companyFromDB.setAddress(companyDTO.getAddress());

        // Prepare the list of managed Coverage entities
        List<Coverage> updatedCoverages = new ArrayList<>();
        if (companyDTO.getListCoverage() != null) {
            for (Coverage coverageDTO : companyDTO.getListCoverage()) {
                Long coverageId = coverageDTO.getId();
                if (coverageId != null) {
                    // Fetch the Coverage entity from the database
                    Coverage coverage = coverageService.getCoverageById(coverageId);
                    if (coverage != null) {
                        updatedCoverages.add(coverage);
                    } else {
                        // Handle the case where the Coverage ID is invalid
                        bindingResult.rejectValue("listCoverage", "error.listCoverage", "Invalid coverage selected.");
                        model.addAttribute("listCoverageExisting", coverageService.getAllCoverage());
                        return "form-update-company";
                    }
                }
            }
        }

        // Set the managed Coverages to the Company entity
        companyFromDB.setListCoverage(updatedCoverages);

        // Save the updated Company entity
        companyService.updateCompany(companyFromDB);

        model.addAttribute("responseMessage",
                String.format("Data Company %s berhasil diubah.", companyFromDB.getName()));

        return "response/response-company";
    }

    @PostMapping(value = "/company/{id}/update", params = { "addRow" })
    public String addRowCoverageCompanyUpdate(@ModelAttribute UpdateCompanyRequestDTO companyDTO, Model model) {
        if (companyDTO.getListCoverage() == null || companyDTO.getListCoverage().isEmpty()) {
            companyDTO.setListCoverage(new ArrayList<>());
        }

        companyDTO.getListCoverage().add(new Coverage()); // Tambahkan row baru

        model.addAttribute("listCoverageExisting", coverageService.getAllCoverage());
        model.addAttribute("companyDTO", companyDTO);
        return "form-update-company";
    }

    @PostMapping(value = "/company/{id}/update", params = { "deleteRow" })
    public String deleteRowCoverageCompanyUpdate(@ModelAttribute UpdateCompanyRequestDTO companyDTO,
            @RequestParam("deleteRow") int row, Model model) {
        companyDTO.getListCoverage().remove(row);

        model.addAttribute("listCoverageExisting", coverageService.getAllCoverage());
        model.addAttribute("companyDTO", companyDTO);
        return "form-update-company";
    }

    @GetMapping("/company/{id}/delete")
    public String deleteCompany(@PathVariable("id") UUID id, Model model) {
        var company = companyService.getCompanyById(id);

        String stringResponse = String.format("Tidak bisa menghapus data Company %s", company.getName());

        if (company.getListPolicy().isEmpty()) {
            stringResponse = String.format("Berhasil menghapus data Company %s", company.getName());
            companyService.deleteCompany(company);
        }

        model.addAttribute("responseMessage", stringResponse);

        return "response/response-company";
    }

}
