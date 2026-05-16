package com.hospital.service;

import com.hospital.dto.BillDto;
import com.hospital.entity.Bill;
import com.hospital.entity.BillItem;
import com.hospital.entity.Patient;
import com.hospital.enums.BillStatus;
import com.hospital.exception.BadRequestException;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.repository.BillRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class BillingService {

    @Autowired private BillRepository billRepository;
    @Autowired private PatientService patientService;
    @Autowired private ModelMapper modelMapper;

    public BillDto generateBill(BillDto dto) {
        Patient patient = patientService.findById(dto.getPatientId());

        Bill bill = Bill.builder()
                .billNumber("BILL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .patient(patient)
                .consultationCharge(nvl(dto.getConsultationCharge()))
                .bedCharge(nvl(dto.getBedCharge()))
                .medicineCharge(nvl(dto.getMedicineCharge()))
                .labCharge(nvl(dto.getLabCharge()))
                .otherCharge(nvl(dto.getOtherCharge()))
                .discountPercent(nvl(dto.getDiscountPercent()))
                .taxPercent(dto.getTaxPercent() != null ? dto.getTaxPercent() : 18.0)
                .paidAmount(0.0)
                .status(BillStatus.PENDING)
                .notes(dto.getNotes())
                .billItems(new ArrayList<>())
                .build();

        // Add line items
        if (dto.getBillItems() != null) {
            for (BillDto.BillItemDto itemDto : dto.getBillItems()) {
                BillItem item = BillItem.builder()
                        .bill(bill)
                        .description(itemDto.getDescription())
                        .quantity(itemDto.getQuantity())
                        .unitPrice(itemDto.getUnitPrice())
                        .build();
                bill.getBillItems().add(item);
            }
        }

        bill.setTotalAmount(bill.calculateTotal());
        return toDto(billRepository.save(bill));
    }

    public BillDto getById(Long id) {
        return toDto(findById(id));
    }

    public BillDto getByBillNumber(String billNumber) {
        return toDto(billRepository.findByBillNumber(billNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Bill not found: " + billNumber)));
    }

    public Page<BillDto> getByPatient(Long patientId, Pageable pageable) {
        return billRepository.findByPatientId(patientId, pageable).map(this::toDto);
    }

    public Page<BillDto> getByStatus(BillStatus status, Pageable pageable) {
        return billRepository.findByStatus(status, pageable).map(this::toDto);
    }

    public BillDto processPayment(Long billId, BillDto.PaymentRequest request) {
        Bill bill = findById(billId);

        if (bill.getStatus() == BillStatus.PAID) {
            throw new BadRequestException("Bill is already fully paid");
        }
        if (bill.getStatus() == BillStatus.CANCELLED) {
            throw new BadRequestException("Cannot pay a cancelled bill");
        }

        double newPaidAmount = bill.getPaidAmount() + request.getAmount();
        if (newPaidAmount > bill.getTotalAmount()) {
            throw new BadRequestException("Payment amount exceeds bill total");
        }

        bill.setPaidAmount(newPaidAmount);
        bill.setPaymentMethod(request.getPaymentMethod());

        if (newPaidAmount >= bill.getTotalAmount()) {
            bill.setStatus(BillStatus.PAID);
            bill.setPaidAt(LocalDateTime.now());
        } else {
            bill.setStatus(BillStatus.PARTIALLY_PAID);
        }

        return toDto(billRepository.save(bill));
    }

    public BillDto cancelBill(Long id) {
        Bill bill = findById(id);
        if (bill.getStatus() == BillStatus.PAID) {
            throw new BadRequestException("Cannot cancel a paid bill");
        }
        bill.setStatus(BillStatus.CANCELLED);
        return toDto(billRepository.save(bill));
    }

    public double getTodayRevenue() {
        LocalDateTime start = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime end = start.plusDays(1);
        Double rev = billRepository.sumRevenueByDateRange(start, end);
        return rev != null ? rev : 0.0;
    }

    public double getOutstandingAmount() {
        Double amt = billRepository.sumOutstandingAmount();
        return amt != null ? amt : 0.0;
    }

    public Bill findById(Long id) {
        return billRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bill not found: " + id));
    }

    private double nvl(Double val) {
        return val != null ? val : 0.0;
    }

    private BillDto toDto(Bill b) {
        BillDto dto = modelMapper.map(b, BillDto.class);
        dto.setPatientName(b.getPatient().getFullName());
        dto.setDueAmount(b.getDueAmount());

        if (b.getBillItems() != null) {
            List<BillDto.BillItemDto> items = b.getBillItems().stream().map(i -> {
                BillDto.BillItemDto id = new BillDto.BillItemDto();
                id.setId(i.getId());
                id.setDescription(i.getDescription());
                id.setQuantity(i.getQuantity());
                id.setUnitPrice(i.getUnitPrice());
                id.setTotalPrice(i.getTotalPrice());
                return id;
            }).toList();
            dto.setBillItems(items);
        }
        return dto;
    }
}
