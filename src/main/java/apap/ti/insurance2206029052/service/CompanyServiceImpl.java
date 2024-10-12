package apap.ti.insurance2206029052.service;

import java.math.BigDecimal;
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
public class CompanyServiceImpl implements CompanyService{
    @Autowired
    private CompanyDb companyDb;

    @Autowired
    private CoverageServiceImpl coverageService;

    @Override
    public Company addCompany(Company company) {
        return companyDb.save(company);
    }

    @Override
    public List<Company> getAllCompanies() {
        return companyDb.findAll();
    }

    @Override
    public Company getCompanyById(UUID id) {
        for (Company company: getAllCompanies()) {
            if (company.getId().equals(id)) {
                return company;
            }
        }
        return null;
    }

    @Override
    public String joinCoverages(List<Coverage> tempList) {
        return tempList.stream()
                   .map(Coverage::getName)
                   .collect(Collectors.joining(", "));
    }

    @Override
    public long getPolicySize(List<Policy> tempList) {
        return tempList.size();
    }

    @Override
    public long getTotalHargaCoverages(List<Coverage> tempList) {
        // if (tempList == null || tempList.isEmpty()) {
        //     return 0; // Kembalikan 0 jika list null atau kosong
        // }

        long tempTotal = 0;
        for (Coverage cover: tempList) {
            tempTotal += cover.getCoverageAmount();
        }

        return tempTotal;
    }
}
