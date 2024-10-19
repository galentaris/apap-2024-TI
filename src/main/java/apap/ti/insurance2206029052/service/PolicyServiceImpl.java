package apap.ti.insurance2206029052.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import apap.ti.insurance2206029052.repository.PatientDb;
import apap.ti.insurance2206029052.repository.PolicyDb;
import apap.ti.insurance2206029052.model.Company;
import apap.ti.insurance2206029052.model.Patient;
import apap.ti.insurance2206029052.model.Policy;
import java.text.NumberFormat;
import java.util.Locale;

@Service
public class PolicyServiceImpl implements PolicyService{
    private final PolicyDb policyDb;
    private final CompanyServiceImpl companyService;

    // Constructor Injection
    public PolicyServiceImpl(PolicyDb policyDb, 
                             CompanyServiceImpl companyService) {
        this.policyDb = policyDb;
        this.companyService = companyService;
    }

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
            
            if (getPolicy.getStatus() != 4) {
                updatePolicyStatus(getPolicy);
            }
            policyDb.save(getPolicy);

            return getPolicy;
        }

        return null;
    }
    

    @Override
    public void deletePolicy(Policy policy) {
        policy.setStatus(4);
        policyDb.save(policy);
    }

    @Override
    public List<Policy> getAllPolicy() {
        refreshPolicy();
        return policyDb.findAll();
    }

    public long getAllPolicySize() {
        refreshPolicy();
        return policyDb.findAll().size();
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
    public void updatePolicyStatus(Policy policy) {
        // Cek apakah policy sudah expired
        if (new Date().after(policy.getExpiryDate())) {
            policy.setStatus(3); // Expired
        }
        // Cek apakah polis sudah fully claimed
        else if (policy.getTotalCovered() >= policy.getTotalCoverage()) {
            policy.setStatus(2); // Fully Claimed
        }
        // Cek apakah polis sudah partially claimed
        else if (policy.getTotalCovered() > 0 && policy.getTotalCovered() < policy.getTotalCoverage()) {
            policy.setStatus(1); // Partially Claimed
        }
        // Jika tidak, set ke Created (status default)
        else {
            policy.setStatus(0); // Created
        }
        addPolicy(policy);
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

                if (policy.getStatus() != 4) {
                    updatePolicyStatus(policy);
                }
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

    @Override
    public List<Integer> getPolicyStatistics(String period, String year) {
        if (period.equals("Monthly")) {
            return getPolicyStatisticsByMonth(year);
        } else if (period.equals("Quarter")) {
            return getPolicyStatisticsByQuarter(year);
        }
        return new ArrayList<>();
    }

    private List<Integer> getPolicyStatisticsByMonth(String year) {
        List<Integer> statistics = new ArrayList<>(Collections.nCopies(12, 0)); // 12 bulan, semua awalnya diisi 0
        List<Object[]> results = policyDb.findPolicyCountByMonth(year);
    
        for (Object[] result : results) {
            Integer month = (Integer) result[0];  // Bulan (1 - 12)
            Long count = (Long) result[1];  // Jumlah policy di bulan tersebut
            statistics.set(month - 1, count.intValue()); // Memasukkan jumlah ke bulan yang tepat
        }
    
        return statistics;
    }
    
    private List<Integer> getPolicyStatisticsByQuarter(String year) {
        List<Integer> statistics = new ArrayList<>(Collections.nCopies(4, 0)); // 4 kuartal, semua awalnya diisi 0
        List<Object[]> results = policyDb.findPolicyCountByQuarter(year);
    
        for (Object[] result : results) {
            Integer quarter = (Integer) result[0];  // Kuartal (1 - 4)
            Long count = (Long) result[1];  // Jumlah policy di kuartal tersebut
            statistics.set(quarter - 1, count.intValue()); // Memasukkan jumlah ke kuartal yang tepat
        }
    
        return statistics;
    }

    @Override
    public List<String> getLabels(String period) {
        List<String> labels = new ArrayList<>();
        if (period.equals("Monthly")) {
            labels = List.of("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec");
        } else if (period.equals("Quarter")) {
            labels = List.of("Q1", "Q2", "Q3", "Q4");
        }

        return labels;
    }

}
