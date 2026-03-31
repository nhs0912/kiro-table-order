package com.tableorder.deposit.service;

import com.tableorder.deposit.dto.DepositResponse;
import com.tableorder.deposit.model.Deposit;
import com.tableorder.deposit.model.DepositStatus;
import com.tableorder.deposit.repository.DepositRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DepositService {

    private static final int DEPOSIT_AMOUNT = 10000;
    private final DepositRepository depositRepository;

    public DepositService(DepositRepository depositRepository) {
        this.depositRepository = depositRepository;
    }

    public void createDeposit(String storeId, Integer tableNumber, String sessionId) {
        String now = Instant.now().toString();
        String storeIdDate = DepositRepository.buildStoreIdDate(storeId, LocalDate.now());

        Deposit deposit = new Deposit();
        deposit.setStoreIdDate(storeIdDate);
        deposit.setTableNumber(tableNumber);
        deposit.setAmount(DEPOSIT_AMOUNT);
        deposit.setStatus(DepositStatus.COLLECTED.name());
        deposit.setSessionId(sessionId);
        deposit.setCreatedAt(now);
        deposit.setUpdatedAt(now);
        depositRepository.save(deposit);
    }

    public void updateDepositStatus(String storeId, Integer tableNumber, String newStatus) {
        String storeIdDate = DepositRepository.buildStoreIdDate(storeId, LocalDate.now());
        Deposit deposit = depositRepository.findByStoreIdDateAndTableNumber(storeIdDate, tableNumber)
                .orElseThrow(() -> new IllegalArgumentException("보증금 정보를 찾을 수 없습니다"));

        DepositStatus current = DepositStatus.valueOf(deposit.getStatus());
        DepositStatus target = DepositStatus.valueOf(newStatus);

        if (!current.canTransitionTo(target)) {
            throw new InvalidDepositTransitionException(
                    String.format("보증금 상태를 %s에서 %s로 변경할 수 없습니다", current, target));
        }

        deposit.setStatus(newStatus);
        deposit.setUpdatedAt(Instant.now().toString());
        depositRepository.update(deposit);
    }

    public String getCurrentDepositStatus(String storeId, Integer tableNumber) {
        String storeIdDate = DepositRepository.buildStoreIdDate(storeId, LocalDate.now());
        return depositRepository.findByStoreIdDateAndTableNumber(storeIdDate, tableNumber)
                .map(Deposit::getStatus)
                .orElse(null);
    }

    public List<DepositResponse> getAllDeposits(String storeId) {
        String storeIdDate = DepositRepository.buildStoreIdDate(storeId, LocalDate.now());
        return depositRepository.findByStoreIdDate(storeIdDate).stream()
                .map(d -> new DepositResponse(
                        d.getTableNumber(),
                        d.getAmount(),
                        d.getStatus(),
                        d.getSessionId()
                ))
                .collect(Collectors.toList());
    }
}
