package apap.ti.insurance2206029052.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import apap.ti.insurance2206029052.model.Coverage;

@Repository
public interface CoverageDb extends JpaRepository<Coverage, Long> {
    
}