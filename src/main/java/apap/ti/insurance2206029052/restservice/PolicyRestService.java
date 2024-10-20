package apap.ti.insurance2206029052.restservice;


import apap.ti.insurance2206029052.restdto.request.AddPolicyRequestRestDTO;
import apap.ti.insurance2206029052.restdto.response.PolicyResponseDTO;

public interface PolicyRestService {
    PolicyResponseDTO getPolicyById(String id) throws Exception;
    PolicyResponseDTO addPolicy(String nik, AddPolicyRequestRestDTO policyDTO) throws Exception;
}
