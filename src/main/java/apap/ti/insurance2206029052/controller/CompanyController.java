package apap.ti.insurance2206029052.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import apap.ti.insurance2206029052.model.Company;
import apap.ti.insurance2206029052.service.CompanyService;

@Controller
public class CompanyController {
    @Autowired
    private CompanyService companyService;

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
        model.addAttribute("currentPage", "company");

        return "view-company";
    }
}
