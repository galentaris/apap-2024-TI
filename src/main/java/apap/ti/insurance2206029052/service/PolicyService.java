package apap.ti.insurance2206029052.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import apap.ti.insurance2206029052.repository.PolicyDb;
import apap.ti.insurance2206029052.model.Policy;
import java.text.NumberFormat;
import java.util.Locale;

@Service
public class PolicyService {
    @Autowired
    private PolicyDb PolicyDb;

    public List<Policy> getAllPolicy() {
        return PolicyDb.findAll();
    }

    public String getStatusDescription(int status) {
        switch (status) {
            case 0:
                return "Created";
            case 1:
                return "Partially Claimed";
            case 2:
                return "Fully Claimed";
            case 3:
                return "Expired";
            case 4:
                return "Cancelled";
            default:
                return "Unknown Status";
        }
    }

    public String formatCurrency(Long amount) {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        return formatter.format(amount);
    }
}
