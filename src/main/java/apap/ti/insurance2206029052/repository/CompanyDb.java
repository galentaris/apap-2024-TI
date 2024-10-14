package apap.ti.insurance2206029052.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import apap.ti.insurance2206029052.model.Company;

@Repository
public interface CompanyDb extends JpaRepository<Company, UUID> {
    @Query("SELECT c FROM Company c WHERE deletedAt IS NULL")
    List<Company> findAllNotDeleted();
}