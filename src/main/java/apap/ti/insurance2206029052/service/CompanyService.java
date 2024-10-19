package apap.ti.insurance2206029052.service;

import java.util.List;
import java.util.UUID;

import apap.ti.insurance2206029052.model.Company;
import apap.ti.insurance2206029052.model.Coverage;
import apap.ti.insurance2206029052.model.Policy;

public interface CompanyService {
    Company addCompany(Company company);
    Company updateCompany(Company company);
    void deleteCompany(Company company);
    List<Company> getAllCompanies();
    Company getCompanyById(UUID id);
    String joinCoverages(List<Coverage> tempList);
    long getPolicySize(List<Policy> tempList);
    long getTotalHargaCoverages(List<Coverage> tempList);
}
