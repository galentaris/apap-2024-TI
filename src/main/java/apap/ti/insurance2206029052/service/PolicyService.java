package apap.ti.insurance2206029052.service;

import java.util.List;

import apap.ti.insurance2206029052.model.Policy;

public interface PolicyService {
    List<Policy> getAllPolicy();
    Policy getPolicyById(String id);
    void refreshPolicy();
    String getStatusDescription(int status);
}
