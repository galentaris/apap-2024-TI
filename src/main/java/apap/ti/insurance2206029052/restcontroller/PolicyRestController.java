package apap.ti.insurance2206029052.restcontroller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import apap.ti.insurance2206029052.service.PolicyService;

@RestController
@RequestMapping("/api/policy")
public class PolicyRestController {

    @Autowired
    private PolicyService policyService;

    @PostMapping("/stat")
    public List<Integer> getPolicyStatisticsApi(@RequestParam String period, @RequestParam String year) {
        return policyService.getPolicyStatistics(period, year);
    }
}
