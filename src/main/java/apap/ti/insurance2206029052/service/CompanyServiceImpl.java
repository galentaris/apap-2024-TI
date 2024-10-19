package apap.ti.insurance2206029052.service;

import java.math.BigDecimal;
import java.util.Date;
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

    @Override
    public Company addCompany(Company company) {
        return companyDb.save(company);
    }

    @Override
    public Company updateCompany(Company company) {
        Company getCompany = getCompanyById(company.getId());
        if (getCompany != null) {
            getCompany.setName(company.getName());
            getCompany.setEmail(company.getEmail());
            getCompany.setContact(company.getContact());
            getCompany.setAddress(company.getAddress());
            getCompany.setListCoverage(company.getListCoverage());
            
            companyDb.save(getCompany);

            return getCompany;
        }

        return null;
    }

    @Override
    public void deleteCompany(Company company) {
        Date today = new Date();
        company.setDeletedAt(today);
        companyDb.save(company);
    }

    @Override
    public List<Company> getAllCompanies() {
        return companyDb.findAllNotDeleted();
    }

    public long getAllCompaniesSize() {
        return companyDb.findAllNotDeleted().size();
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
        long tempTotal = 0;
        for (Coverage cover: tempList) {
            tempTotal += cover.getCoverageAmount();
        }

        return tempTotal;
    }
}
