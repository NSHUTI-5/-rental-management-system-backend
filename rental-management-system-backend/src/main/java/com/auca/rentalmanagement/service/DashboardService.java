package com.auca.rentalmanagement.service;

import com.auca.rentalmanagement.model.LeaseStatus;
import com.auca.rentalmanagement.repository.BuildingRepository;
import com.auca.rentalmanagement.repository.CaretakerRepository;
import com.auca.rentalmanagement.repository.LeaseRepository;
import com.auca.rentalmanagement.repository.RentPaymentRepository;
import com.auca.rentalmanagement.repository.TenantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class DashboardService {

    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private CaretakerRepository caretakerRepository;

    @Autowired
    private BuildingRepository buildingRepository;

    @Autowired
    private LeaseRepository leaseRepository;

    @Autowired
    private RentPaymentRepository rentPaymentRepository;

    public Map<String, Long> getSummary() {
        Map<String, Long> summary = new LinkedHashMap<>();

        summary.put("tenants", tenantRepository.count());
        summary.put("caretakers", caretakerRepository.count());
        summary.put("freeBuildings", (long) buildingRepository.findFreeBuildings().size());
        summary.put("leasesStartingToday", leaseRepository.countByStartDate(LocalDate.now()));
        summary.put("applied", leaseRepository.countByStatus(LeaseStatus.APPLIED));
        summary.put("rentPayments", rentPaymentRepository.count());

        return summary;
    }
}