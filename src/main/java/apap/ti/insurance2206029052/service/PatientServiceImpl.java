package apap.ti.insurance2206029052.service;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import apap.ti.insurance2206029052.repository.CoverageDb;
import apap.ti.insurance2206029052.repository.PatientDb;
import apap.ti.insurance2206029052.model.Company;
import apap.ti.insurance2206029052.model.Coverage;
import apap.ti.insurance2206029052.model.Patient;
import apap.ti.insurance2206029052.model.Policy;

@Service
public class PatientServiceImpl implements PatientService {
    @Autowired
    private PatientDb patientDb;

    @Override
    public List<Patient> getAllPatient() {
        return patientDb.findAll();
    }

    public long getAllPatientSize() {
        return patientDb.findAll().size();
    }

    @Override
    public Patient getPatientById(UUID id) {
        for (Patient patient : getAllPatient()) {
            if (patient.getId().equals(id)) {
                return patient;
            }
        }
        return null;
    }

    @Override
    public Patient getPatientByNIK(String nik) {
        for (Patient patient : getAllPatient()) {
            if (patient.getNik().equals(nik)) {
                return patient;
            }
        }
        return null;
    }

    @Override
    public Patient addPatient(Patient patient) {
        return patientDb.save(patient);
    }

    @Override
    public String getGenderString(int gender) {
        if (gender == 1) {
            return "Male";
        } else if (gender == 2) {
            return "Female";
        } else {
            return "Preferred Not to Say";
        }
    }

    @Override
    public String formattedBirthDate(Date birthDate) {
        SimpleDateFormat dateFormatter = new SimpleDateFormat("MMMM dd, yyyy");
        String formattedDate = dateFormatter.format(birthDate);
    
        // Mendapatkan tanggal hari ini
        Calendar today = Calendar.getInstance();
    
        // Mendapatkan tanggal lahir dalam bentuk Calendar
        Calendar birthCal = Calendar.getInstance();
        birthCal.setTime(birthDate);
    
        // Menghitung perbedaan tahun, bulan, dan hari
        int years = today.get(Calendar.YEAR) - birthCal.get(Calendar.YEAR);
        int months = today.get(Calendar.MONTH) - birthCal.get(Calendar.MONTH);
        int days = today.get(Calendar.DAY_OF_MONTH) - birthCal.get(Calendar.DAY_OF_MONTH);
    
        // Jika bulan atau hari negatif, kita perlu melakukan penyesuaian
        if (months < 0) {
            years--;
            months += 12;
        }
    
        if (days < 0) {
            months--;
            // Mendapatkan jumlah hari di bulan sebelumnya
            birthCal.add(Calendar.MONTH, -1);
            int daysInPrevMonth = birthCal.getActualMaximum(Calendar.DAY_OF_MONTH);
            days += daysInPrevMonth;
        }
    
        // Format umur menjadi "(3 years, 8 months, 12 days)"
        String formattedAge = String.format("(%d years, %d months, %d days)", years, months, days);
    
        // Gabungkan format tanggal dan umur
        return formattedDate + " " + formattedAge;
    }

    @Override
    public long getPatientClassLimit(int pClass) {
        switch (pClass) {
            case 1:
                return 100000000;
            case 2:
                return 50000000;
            case 3:
                return 25000000;
            default:
                return 0;
        }
    }

    @Override
    public boolean checkAvailableLimit(Patient patient, long currentTotalCoverage) {
        long tempLimit = getPatientClassLimit(patient.getPClass());

        if (currentTotalCoverage < tempLimit) {
            return true;
        }
        return false;
    }

    @Override
    public long getAvailableLimit(Patient patient, long currentTotalCoverage) {
        long tempLimit = getPatientClassLimit(patient.getPClass());

        return tempLimit - currentTotalCoverage;
    }

    @Override
    public boolean checkAvailableLimitRegistered(Patient patient, long currentTotalCoverage) {
        int tempTotal = 0;
        for (Policy pcy: patient.getListPolicy()) {
            if (pcy.getStatus() == 4) {
                continue;
            }
            tempTotal += pcy.getTotalCoverage();
        }

        long tempLimit = getPatientClassLimit(patient.getPClass());

        if (tempTotal + currentTotalCoverage < tempLimit) {
            return true;
        }
        return false;
    }

    @Override
    public long getAvailableLimitRegistered(Patient patient) {
        int tempTotal = 0;
        for (Policy pcy: patient.getListPolicy()) {
            if (pcy.getStatus() == 4) {
                continue;
            }
            tempTotal += pcy.getTotalCoverage();
        }

        long tempLimit = getPatientClassLimit(patient.getPClass());

        return tempLimit - tempTotal;
    }

}
