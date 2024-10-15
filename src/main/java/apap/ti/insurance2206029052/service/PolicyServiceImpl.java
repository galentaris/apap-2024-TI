package apap.ti.insurance2206029052.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import apap.ti.insurance2206029052.repository.PolicyDb;
import apap.ti.insurance2206029052.model.Company;
import apap.ti.insurance2206029052.model.Patient;
import apap.ti.insurance2206029052.model.Policy;
import java.text.NumberFormat;
import java.util.Locale;

@Service
public class PolicyServiceImpl implements PolicyService{
    @Autowired
    private PolicyDb policyDb;

    @Autowired
    private CompanyServiceImpl companyService;

    @Override
    public String generatePolicyId(Patient patient, Company company) {
        String[] nameParts = patient.getName().split(" ");
        String firstNameInitial = nameParts[0].substring(0, 1).toUpperCase();
        String lastNameInitial = nameParts.length > 1 ? nameParts[1].substring(0, 1).toUpperCase() : firstNameInitial;
    
        String companyInitial = company.getName().substring(0, 3).toUpperCase();
    
        int policyCount = policyDb.findAll().size() + 1;
    
        String policyId = String.format("POL%s%s%s%04d", firstNameInitial, lastNameInitial, companyInitial, policyCount);
    
        return policyId;
    }
    
    @Override
    public Policy addPolicy(Policy policy) {
        return policyDb.save(policy);
    }

    @Override
    public Policy updatePolicy(Policy policy) {
        Policy getPolicy = getPolicyById(policy.getId());
        if (getPolicy != null) {
            getPolicy.setExpiryDate(policy.getExpiryDate());
            
            policyDb.save(getPolicy);

            return getPolicy;
        }

        return null;
    }

    @Override
    public List<Policy> getAllPolicy() {
        refreshPolicy();
        return policyDb.findAll();
    }

    @Override
    public Policy getPolicyById(String id) {
        for (Policy policy: getAllPolicy()) {
            if (policy.getId().equals(id)) {
                return policy;
            }
        }
        return null;
    }

    @Override
    public List<Policy> getFilteredPolicies(String status, Long minCoverage, Long maxCoverage) {
        List<Policy> allPolicies = getAllPolicy();

        return allPolicies.stream()
            .filter(policy -> (status == null || status.isEmpty() || getStatusDescription(policy.getStatus()).equals(status)))
            .filter(policy -> (minCoverage == null || policy.getTotalCoverage() >= minCoverage))
            .filter(policy -> (maxCoverage == null || policy.getTotalCoverage() <= maxCoverage))
            .collect(Collectors.toList());
    }

    @Override
    public void refreshPolicy() {
        List<Company> listCompany = companyService.getAllCompanies();
        
        for (Company company: listCompany) {
            long tempTotalCoverage = companyService.getTotalHargaCoverages(company.getListCoverage());
            long tempTotalCovered = 0; // Sesuai ketentuan soal kalo total covered = 0
            
            for (Policy policy : company.getListPolicy()) {
                policy.setTotalCoverage(tempTotalCoverage);
                policy.setTotalCovered(tempTotalCovered);
            }
        }
    }

    @Override
    public String getStatusDescription(int status) {
        switch (status) {
            case 0:
                return "Created";
            case 1:
                return "Partially Claimed";
            case 2:
                return "Fully Claimed";
            case 3:
                return "Expired";
            case 4:
                return "Cancelled";
            default:
                return "Unknown Status";
        }
    }

    public String formatCurrency(Long amount) {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        return formatter.format(amount);
    }



}
