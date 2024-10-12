package apap.ti.insurance2206029052.service;

import java.util.List;

import apap.ti.insurance2206029052.model.Coverage;

public interface CoverageService {
    List<Coverage> getAllCoverage();
    Coverage getCoverageById(Long id);
}
