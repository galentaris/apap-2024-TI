package apap.ti.insurance2206029052.service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import apap.ti.insurance2206029052.repository.CompanyDb;
import apap.ti.insurance2206029052.model.Company;
import apap.ti.insurance2206029052.model.Policy;
import apap.ti.insurance2206029052.model.Coverage;

@Service
public class CompanyService {
    @Autowired
    private CompanyDb companyDb;

    @Autowired
    private CoverageService coverageService;

    public List<Company> getAllCompanies() {
        return companyDb.findAll();
    }

    public Company getCompanyById(UUID id) {
        for (Company company: getAllCompanies()) {
            if (company.getId().equals(id)) {
                return company;
            }
        }
        return null;
    }

    // public void refreshCoverages() {
    //     List<Company> companyList = getAllCompanies();

    //     for (Company company : companyList) {
    //         company.setStringCoverages(joinCoverages(company.getListCoverage()));
            
    //         int tempTotal = 0;
    //         for (Coverage cover: company.getListCoverage()) {
    //             tempTotal += cover.getCoverageAmount();
    //         }
    //         company.setTotalCoverages(tempTotal);
    //     }
    // }

    public String joinCoverages(List<Coverage> tempList) {
        return tempList.stream()
                   .map(Coverage::getName)
                   .collect(Collectors.joining(", "));
    }

    public long getPolicySize(List<Policy> tempList) {
        return tempList.size();
    }

    public long getTotalHargaCoverages(List<Coverage> tempList) {
        long tempTotal = 0;
        for (Coverage cover: tempList) {
            tempTotal += cover.getCoverageAmount();
        }

        return tempTotal;
    }
}
