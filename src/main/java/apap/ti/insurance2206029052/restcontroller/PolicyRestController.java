package apap.ti.insurance2206029052.restcontroller;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import apap.ti.insurance2206029052.dto.request.AddPolicyRequestDTO;
import apap.ti.insurance2206029052.restdto.request.AddPolicyRequestRestDTO;
import apap.ti.insurance2206029052.restdto.response.BaseResponseDTO;
import apap.ti.insurance2206029052.restdto.response.PolicyResponseDTO;
import apap.ti.insurance2206029052.restservice.PolicyRestService;
import apap.ti.insurance2206029052.service.PolicyService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/policy")
public class PolicyRestController {

    @Autowired
    private PolicyService policyService;

    @Autowired
    private PolicyRestService policyRestService;

    @GetMapping("/detail")
    public ResponseEntity<?> getPolicyDetail(@RequestParam("id") String id) {
        BaseResponseDTO<PolicyResponseDTO> response = new BaseResponseDTO<>();

        try {
            PolicyResponseDTO policy = policyRestService.getPolicyById(id);
            response.setStatus(HttpStatus.OK.value());
            response.setMessage(String.format("Policy with ID %s successfully found", id));
            response.setData(policy);
            response.setTimestamp(new Date());
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            response.setStatus(HttpStatus.NOT_FOUND.value());
            response.setMessage("Policy not found");
            response.setTimestamp(new Date());
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping("/create")
    public ResponseEntity<?> createPolicy(@RequestParam("nik") String nik,
                                          @Valid @RequestBody AddPolicyRequestRestDTO policyDTO,
                                          BindingResult bindingResult) {
        var baseResponseDTO = new BaseResponseDTO<PolicyResponseDTO>();

        // Handle validation errors
        if (bindingResult.hasErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            List<FieldError> errors = bindingResult.getFieldErrors();
            for (FieldError error : errors) {
                errorMessages.append(error.getDefaultMessage()).append("; ");
            }

            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(null);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        try {
            // Add the new policy
            PolicyResponseDTO policyResponse = policyRestService.addPolicy(nik, policyDTO);
            baseResponseDTO.setStatus(HttpStatus.CREATED.value());
            baseResponseDTO.setData(policyResponse);
            baseResponseDTO.setMessage(String.format("Policy dengan ID %s berhasil dibuat", policyResponse.getId()));
            baseResponseDTO.setTimestamp(new Date());

            return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage("Error: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(null);

            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/stat")
    public ResponseEntity<List<Integer>> getPolicyStatisticsApi(@RequestParam String period, @RequestParam String year) {
        List<Integer> data = policyService.getPolicyStatistics(period, year);
        return ResponseEntity.ok(data);
    }
}
