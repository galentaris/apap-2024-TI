package apap.ti.insurance2206029052.service;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import apap.ti.insurance2206029052.model.Company;
import apap.ti.insurance2206029052.model.Coverage;
import apap.ti.insurance2206029052.model.Patient;
import apap.ti.insurance2206029052.model.Policy;

public interface PatientService {
    List<Patient> getAllPatient();
    Patient getPatientById(UUID id);
    Patient getPatientByNIK(String nik);
    Patient addPatient(Patient patient);
    long getPatientClassLimit(int pClass);
    boolean checkAvailableLimit(Patient patient, long currentTotalCoverage);
    long getAvailableLimit(Patient patient, long currentTotalCoverage);
    boolean checkAvailableLimitRegistered(Patient patient, long currentTotalCoverage);
    long getAvailableLimitRegistered(Patient patient);
    String getGenderString(int gender);
    String formattedBirthDate(Date birthDate);
}
