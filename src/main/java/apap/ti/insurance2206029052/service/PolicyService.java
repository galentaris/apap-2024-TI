package apap.ti.insurance2206029052.service;

import java.util.List;

import apap.ti.insurance2206029052.model.Company;
import apap.ti.insurance2206029052.model.Patient;
import apap.ti.insurance2206029052.model.Policy;

public interface PolicyService {
    String generatePolicyId(Patient patient, Company company);
    Policy addPolicy(Policy policy);
    Policy updatePolicy(Policy policy);
    List<Policy> getAllPolicy();
    List<Policy> getFilteredPolicies(String status, Long minCoverage, Long maxCoverage);
    Policy getPolicyById(String id);
    void updatePolicyStatus(Policy policy);
    void refreshPolicy();
    String getStatusDescription(int status);
    void deletePolicy(Policy policy);
    List<Integer> getPolicyStatistics(String period, String year);
    List<String> getLabels(String period);
}
