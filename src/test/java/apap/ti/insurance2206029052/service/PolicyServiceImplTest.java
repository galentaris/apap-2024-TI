package apap.ti.insurance2206029052.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import apap.ti.insurance2206029052.model.Company;
import apap.ti.insurance2206029052.model.Patient;
import apap.ti.insurance2206029052.model.Policy;
import apap.ti.insurance2206029052.repository.PolicyDb;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class PolicyServiceImplTest {

    @Mock
    private PolicyDb policyDb;

    @Mock
    private CompanyServiceImpl companyService;

    @InjectMocks
    private PolicyServiceImpl policyService;

    private Policy policy1;
    private Policy policy2;
    private Policy policy3;

    @BeforeEach
    public void setUp() {
        // Create mock data
        Patient patient1 = new Patient();
        patient1.setId(UUID.randomUUID());
        patient1.setName("John Doe");
        patient1.setNik("1234567890123456");
        patient1.setEmail("john@example.com");

        Patient patient2 = new Patient();
        patient2.setId(UUID.randomUUID());
        patient2.setName("Jane Smith");
        patient2.setNik("2345678901234567");
        patient2.setEmail("jane@example.com");

        Company company1 = new Company();
        company1.setId(UUID.randomUUID());
        company1.setName("Company A");

        Company company2 = new Company();
        company2.setId(UUID.randomUUID());
        company2.setName("Company B");

        policy1 = new Policy();
        policy1.setId("POLJDCOA0001");
        policy1.setPatient(patient1);
        policy1.setCompany(company1);
        policy1.setTotalCoverage(100000L);
        policy1.setTotalCovered(0L);
        policy1.setStatus(0); // Created

        policy2 = new Policy();
        policy2.setId("POLJSCOA0002");
        policy2.setPatient(patient2);
        policy2.setCompany(company1);
        policy2.setTotalCoverage(200000L);
        policy2.setTotalCovered(50000L);
        policy2.setStatus(1); // Partially Claimed

        policy3 = new Policy();
        policy3.setId("POLJDC0B0003");
        policy3.setPatient(patient1);
        policy3.setCompany(company2);
        policy3.setTotalCoverage(150000L);
        policy3.setTotalCovered(150000L);
        policy3.setStatus(2); // Fully Claimed
    }

    @Test
    public void testGetFilteredPolicies_NoFilter() {
        // Mock the policyDb.findAll() method
        Mockito.when(policyDb.findAll()).thenReturn(Arrays.asList(policy1, policy2, policy3));

        // Call the method under test
        List<Policy> result = policyService.getFilteredPolicies(null, null, null);

        // Assert that all policies are returned
        assertEquals(3, result.size());
        assertTrue(result.contains(policy1));
        assertTrue(result.contains(policy2));
        assertTrue(result.contains(policy3));
    }

    @Test
    public void testGetFilteredPolicies_FilterByStatus() {
        Mockito.when(policyDb.findAll()).thenReturn(Arrays.asList(policy1, policy2, policy3));

        // Filter by status "Created"
        List<Policy> result = policyService.getFilteredPolicies("Created", null, null);

        assertEquals(1, result.size());
        assertTrue(result.contains(policy1));

        // Filter by status "Partially Claimed"
        result = policyService.getFilteredPolicies("Partially Claimed", null, null);

        assertEquals(1, result.size());
        assertTrue(result.contains(policy2));

        // Filter by status "Fully Claimed"
        result = policyService.getFilteredPolicies("Fully Claimed", null, null);

        assertEquals(1, result.size());
        assertTrue(result.contains(policy3));
    }

    @Test
    public void testGetFilteredPolicies_FilterByMinCoverage() {
        Mockito.when(policyDb.findAll()).thenReturn(Arrays.asList(policy1, policy2, policy3));

        // Filter by minCoverage 150000
        List<Policy> result = policyService.getFilteredPolicies(null, 150000L, null);

        assertEquals(2, result.size());
        assertTrue(result.contains(policy2));
        assertTrue(result.contains(policy3));

        // Filter by minCoverage 200000
        result = policyService.getFilteredPolicies(null, 200000L, null);

        assertEquals(1, result.size());
        assertTrue(result.contains(policy2));
    }

    @Test
    public void testGetFilteredPolicies_FilterByMaxCoverage() {
        Mockito.when(policyDb.findAll()).thenReturn(Arrays.asList(policy1, policy2, policy3));

        // Filter by maxCoverage 150000
        List<Policy> result = policyService.getFilteredPolicies(null, null, 150000L);

        assertEquals(2, result.size());
        assertTrue(result.contains(policy1));
        assertTrue(result.contains(policy3));

        // Filter by maxCoverage 100000
        result = policyService.getFilteredPolicies(null, null, 100000L);

        assertEquals(1, result.size());
        assertTrue(result.contains(policy1));
    }

    @Test
    public void testGetFilteredPolicies_FilterByStatusAndCoverage() {
        Mockito.when(policyDb.findAll()).thenReturn(Arrays.asList(policy1, policy2, policy3));

        // Filter by status "Created" and minCoverage 50000
        List<Policy> result = policyService.getFilteredPolicies("Created", 50000L, null);

        assertEquals(1, result.size());
        assertTrue(result.contains(policy1));

        // Filter by status "Partially Claimed" and maxCoverage 200000
        result = policyService.getFilteredPolicies("Partially Claimed", null, 200000L);

        assertEquals(1, result.size());
        assertTrue(result.contains(policy2));

        // Filter by status "Fully Claimed", minCoverage 100000, maxCoverage 200000
        result = policyService.getFilteredPolicies("Fully Claimed", 100000L, 200000L);

        assertEquals(1, result.size());
        assertTrue(result.contains(policy3));
    }

    @Test
    public void testGetFilteredPolicies_NoMatch() {
        Mockito.when(policyDb.findAll()).thenReturn(Arrays.asList(policy1, policy2, policy3));

        // Filter by status "Expired"
        List<Policy> result = policyService.getFilteredPolicies("Expired", null, null);

        assertEquals(0, result.size());

        // Filter by minCoverage 300000
        result = policyService.getFilteredPolicies(null, 300000L, null);

        assertEquals(0, result.size());

        // Filter by maxCoverage 50000
        result = policyService.getFilteredPolicies(null, null, 50000L);

        assertEquals(0, result.size());

        // Filter by status "Created" and minCoverage 200000
        result = policyService.getFilteredPolicies("Created", 200000L, null);

        assertEquals(0, result.size());
    }
}
