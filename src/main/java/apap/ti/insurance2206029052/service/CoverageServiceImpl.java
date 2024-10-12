package apap.ti.insurance2206029052.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import apap.ti.insurance2206029052.repository.CoverageDb;
import apap.ti.insurance2206029052.model.Company;
import apap.ti.insurance2206029052.model.Coverage;

@Service
public class CoverageServiceImpl implements CoverageService{
    @Autowired
    private CoverageDb coverageDb;

    @Override
    public List<Coverage> getAllCoverage() {
        return coverageDb.findAll();
    }

    @Override
    public Coverage getCoverageById(Long id) {
        Optional<Coverage> coverage = coverageDb.findById(id);
        if (coverage.isPresent()) {
            return coverage.get();
        } else {
            return null;
        }
    }
}
