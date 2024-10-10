package apap.ti.insurance2206029052.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.ui.*;
import org.springframework.stereotype.Controller;

@Controller
public class PatientController {
    @GetMapping("/")
    private String home(Model model) {
        model.addAttribute("currentPage", "home");
        return "home";
    }
}
