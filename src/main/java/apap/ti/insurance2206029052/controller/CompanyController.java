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
        System.out.println("tes: " + companyDTO.getListCoverage());
        // company.setListCoverage(companyDTO.getListCoverage());
        
        // companyService.addCompany(company);

        model.addAttribute("responseMessage",
                String.format("Company %s dengan ID %s berhasil ditambahkan.", company.getName(), company.getId()));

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


}
