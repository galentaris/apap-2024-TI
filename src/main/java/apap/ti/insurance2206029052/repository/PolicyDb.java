package apap.ti.insurance2206029052.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import apap.ti.insurance2206029052.model.Policy;

@Repository
public interface PolicyDb extends JpaRepository<Policy, String> {
    @Query("SELECT MONTH(p.createdAt) AS month, COUNT(p) AS count FROM Policy p WHERE YEAR(p.createdAt) = :year GROUP BY MONTH(p.createdAt) ORDER BY month")
    List<Object[]> findPolicyCountByMonth(@Param("year") String year);

    @Query("SELECT QUARTER(p.createdAt) AS quarter, COUNT(p) AS count FROM Policy p WHERE YEAR(p.createdAt) = :year GROUP BY QUARTER(p.createdAt) ORDER BY quarter")
    List<Object[]> findPolicyCountByQuarter(@Param("year") String year);
}