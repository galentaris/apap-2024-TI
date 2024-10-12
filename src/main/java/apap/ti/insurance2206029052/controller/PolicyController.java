package apap.ti.insurance2206029052.controller;

import org.springframework.web.bind.annotation.*;

import apap.ti.insurance2206029052.model.Company;
import apap.ti.insurance2206029052.model.Policy;
import apap.ti.insurance2206029052.repository.PolicyDb;
import apap.ti.insurance2206029052.service.PolicyServiceImpl;

import org.springframework.ui.*;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

@Controller
public class PolicyController {
    @Autowired
    private PolicyServiceImpl PolicyService;

    @GetMapping("/policy/all")
    public String getPolicy(Model model) {
        List<Policy> listPolicy = PolicyService.getAllPolicy();

        model.addAttribute("listPolicy", listPolicy);
        model.addAttribute("currentPage", "policy");
        return "viewall-policy";
    }

    @GetMapping("/policy/{id}")
    public String getDetailCompany(@PathVariable("id") String id, Model model) {
        Policy policy = PolicyService.getPolicyById(id);
        model.addAttribute("policy", policy);

        return "view-policy";
    }
}
