package com.tableorder.table.service;

import com.tableorder.deposit.model.Deposit;
import com.tableorder.deposit.model.DepositStatus;
import com.tableorder.deposit.repository.DepositRepository;
import com.tableorder.deposit.service.DepositService;
import com.tableorder.table.dto.*;
import com.tableorder.table.model.Table;
import com.tableorder.table.model.TableSession;
import com.tableorder.table.model.TableStatus;
import com.tableorder.table.repository.TableRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TableService {

    private final TableRepository tableRepository;
    private final TableSessionService sessionService;
    private final DepositService depositService;

    public TableService(TableRepository tableRepository,
                        TableSessionService sessionService,
                        DepositService depositService) {
        this.tableRepository = tableRepository;
        this.sessionService = sessionService;
        this.depositService = depositService;
    }

    public List<TableResponse> getAllTables(String storeId) {
        List<Table> tables = tableRepository.findByStoreId(storeId);
        return tables.stream()
                .sorted(Comparator.comparing(Table::getTableNumber))
                .map(t -> {
                    String depositStatus = null;
                    if (t.getCurrentSessionId() != null) {
                        depositStatus = depositService.getCurrentDepositStatus(storeId, t.getTableNumber());
                    }
                    return new TableResponse(
                            t.getTableNumber(),
                            t.getStatus(),
                            t.getCurrentSessionId(),
                            depositStatus
                    );
                })
                .collect(Collectors.toList());
    }

    public TableAssignResponse assignTable(String storeId) {
        List<Table> tables = tableRepository.findByStoreId(storeId);

        Optional<Table> availableTable = tables.stream()
                .filter(t -> TableStatus.AVAILABLE.name().equals(t.getStatus()))
                .min(Comparator.comparing(Table::getTableNumber));

        if (availableTable.isEmpty()) {
            throw new NoAvailableTableException("빈 테이블이 없습니다");
        }

        Table table = availableTable.get();
        TableSession session = sessionService.createSession(storeId, table.getTableNumber());

        String now = Instant.now().toString();
        table.setStatus(TableStatus.OCCUPIED.name());
        table.setCurrentSessionId(session.getSessionId());
        table.setUpdatedAt(now);
        tableRepository.update(table);

        // 보증금 생성 (COLLECTED)
        depositService.createDeposit(storeId, table.getTableNumber(), session.getSessionId());

        return new TableAssignResponse(
                table.getTableNumber(),
                session.getSessionId(),
                DepositStatus.COLLECTED.name()
        );
    }

    public TableSetupResponse setupTable(String storeId, Integer tableNumber, TableSetupRequest request) {
        Table table = tableRepository.findByStoreIdAndTableNumber(storeId, tableNumber)
                .orElseThrow(() -> new IllegalArgumentException("테이블을 찾을 수 없습니다: " + tableNumber));

        TableSession session = sessionService.createSession(storeId, tableNumber);

        String now = Instant.now().toString();
        table.setPin(request.pin());
        table.setStatus(TableStatus.OCCUPIED.name());
        table.setCurrentSessionId(session.getSessionId());
        table.setUpdatedAt(now);
        tableRepository.update(table);

        return new TableSetupResponse(tableNumber, session.getSessionId(), request.pin());
    }

    public CheckoutResponse checkout(String storeId, Integer tableNumber) {
        Table table = tableRepository.findByStoreIdAndTableNumber(storeId, tableNumber)
                .orElseThrow(() -> new IllegalArgumentException("테이블을 찾을 수 없습니다: " + tableNumber));

        if (!TableStatus.OCCUPIED.name().equals(table.getStatus())) {
            throw new IllegalStateException("사용 중인 테이블만 이용 완료 처리할 수 있습니다");
        }

        String previousSessionId = table.getCurrentSessionId();

        // 세션 종료
        if (previousSessionId != null) {
            sessionService.completeSession(previousSessionId);
        }

        // 테이블 상태 리셋
        String now = Instant.now().toString();
        table.setStatus(TableStatus.AVAILABLE.name());
        table.setCurrentSessionId(null);
        table.setUpdatedAt(now);
        tableRepository.update(table);

        // 보증금 반환
        depositService.updateDepositStatus(storeId, tableNumber, DepositStatus.REFUNDED.name());

        return new CheckoutResponse(
                tableNumber,
                previousSessionId,
                DepositStatus.REFUNDED.name()
        );
    }
}
