package com.auca.rentalmanagement.controller;

import com.auca.rentalmanagement.model.Lease;
import com.auca.rentalmanagement.model.LeaseStatus;
import com.auca.rentalmanagement.service.LeaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/leases")
public class LeaseController {

    @Autowired
    private LeaseService leaseService;

    // Part A + D1: Save lease
    @PostMapping("/save")
    public ResponseEntity<String> save(@RequestBody Lease lease) {

        String message = leaseService.save(lease);

        if (message.equals("Lease saved successfully")) {
            return new ResponseEntity<>(message, HttpStatus.CREATED);
        } else if (message.equals("Lease date cannot be in the past")) {
            return new ResponseEntity<>(message, HttpStatus.BAD_REQUEST);
        } else if (message.equals(
                "Caretaker already has a lease starting on that date")) {
            return new ResponseEntity<>(message, HttpStatus.CONFLICT);
        }

        return new ResponseEntity<>(message, HttpStatus.BAD_REQUEST);
    }

    // Part A: Get all leases
    @GetMapping("/all")
    public ResponseEntity<List<Lease>> getAll() {
        return new ResponseEntity<>(leaseService.getAll(), HttpStatus.OK);
    }

    // B2: Find leases by status
    @GetMapping("/by-status")
    public ResponseEntity<List<Lease>> getByStatus(
            @RequestParam LeaseStatus status) {

        return new ResponseEntity<>(
                leaseService.getByStatus(status), HttpStatus.OK);
    }

    // B3: Find leases between dates
    @GetMapping("/between")
    public ResponseEntity<List<Lease>> getBetweenDates(
            @RequestParam String start,
            @RequestParam String end) {

        LocalDate startDate = LocalDate.parse(start);
        LocalDate endDate = LocalDate.parse(end);

        return new ResponseEntity<>(
                leaseService.getBetweenDates(startDate, endDate),
                HttpStatus.OK);
    }

    // Bonus: GET /api/leases/page?page=0&size=5&sort=startDate,desc
    @GetMapping("/page")
    public ResponseEntity<Page<Lease>> getPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "startDate,asc") String sort) {

        String[] parts = sort.split(",");
        Sort.Direction direction = Sort.Direction.ASC;
        if (parts.length > 1 && parts[1].equalsIgnoreCase("desc")) {
            direction = Sort.Direction.DESC;
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, parts[0]));

        return new ResponseEntity<>(leaseService.getPage(pageable), HttpStatus.OK);
    }

    // Part A: Get lease by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable UUID id) {

        Optional<Lease> lease = leaseService.getById(id);

        if (lease.isPresent()) {
            return new ResponseEntity<>(lease.get(), HttpStatus.OK);
        }

        return new ResponseEntity<>(
                "The lease with that id does not exist",
                HttpStatus.NOT_FOUND);
    }

    // Part A: Update lease
    @PutMapping("/update/{id}")
    public ResponseEntity<String> update(
            @PathVariable UUID id,
            @RequestBody Lease lease) {

        String message = leaseService.update(id, lease);

        if (message.equals("Lease updated successfully")) {
            return new ResponseEntity<>(message, HttpStatus.OK);
        }

        return new ResponseEntity<>(message, HttpStatus.NOT_FOUND);
    }

    // D2: Change lease status
    @PatchMapping("/{id}/status")
    public ResponseEntity<String> changeStatus(
            @PathVariable UUID id,
            @RequestParam LeaseStatus status) {

        String message = leaseService.changeStatus(id, status);

        if (message.equals("Lease status updated successfully")) {
            return new ResponseEntity<>(message, HttpStatus.OK);
        } else if (message.equals(
                "The lease with that id does not exist")) {
            return new ResponseEntity<>(message, HttpStatus.NOT_FOUND);
        }

        return new ResponseEntity<>(message, HttpStatus.BAD_REQUEST);
    }

    // E3: Delete lease with rent-payment protection
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> delete(@PathVariable UUID id) {

        String message = leaseService.delete(id);

        if (message.equals("Lease deleted successfully")) {
            return new ResponseEntity<>(message, HttpStatus.OK);
        } else if (message.equals(
                "That lease has rent payments, delete them first")) {
            return new ResponseEntity<>(message, HttpStatus.CONFLICT);
        }

        return new ResponseEntity<>(message, HttpStatus.NOT_FOUND);
    }

    // F1: Get number of leases per status
    @GetMapping("/stats/by-status")
    public ResponseEntity<List<Object[]>> getLeaseStatsByStatus() {

        return new ResponseEntity<>(
                leaseService.getLeaseStatsByStatus(),
                HttpStatus.OK);
    }

    // F2: Cancel caretaker's leases on a particular date
    @PatchMapping("/cancel-day")
    public ResponseEntity<String> cancelLeasesByCaretakerAndDate(
            @RequestParam UUID caretakerId,
            @RequestParam String date) {

        LocalDate selectedDate = LocalDate.parse(date);

        int count = leaseService.cancelLeasesByCaretakerAndDate(
                caretakerId, selectedDate);

        return new ResponseEntity<>(
                count + " leases cancelled",
                HttpStatus.OK);
    }
}
