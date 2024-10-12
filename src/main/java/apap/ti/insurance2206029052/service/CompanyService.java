package apap.ti.insurance2206029052.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import apap.ti.insurance2206029052.repository.CompanyDb;
import apap.ti.insurance2206029052.model.Company;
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

    public void refreshCoverages() {
        List<Company> companyList = getAllCompanies();

        for (Company company : companyList) {
            company.setCoverages(joinCoverages(company.getListCoverage()));
            
            int tempTotal = 0;
            for (Coverage cover: company.getListCoverage()) {
                tempTotal += cover.getCoverageAmount();
            }
            company.setTotalCoverages(tempTotal);
        }
    }

    public String joinCoverages(List<Coverage> tempList) {
        return tempList.stream()
                   .map(Coverage::getName)
                   .collect(Collectors.joining(", "));
    }
}
