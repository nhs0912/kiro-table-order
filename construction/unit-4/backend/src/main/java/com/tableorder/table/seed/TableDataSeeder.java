package com.tableorder.table.seed;

import com.tableorder.table.model.Table;
import com.tableorder.table.model.TableStatus;
import com.tableorder.table.repository.TableRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class TableDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(TableDataSeeder.class);
    private static final String STORE_ID = "store-001";
    private static final int TABLE_COUNT = 20;

    private final TableRepository tableRepository;

    public TableDataSeeder(TableRepository tableRepository) {
        this.tableRepository = tableRepository;
    }

    @Override
    public void run(String... args) {
        // 이미 데이터가 있으면 스킵
        if (!tableRepository.findByStoreId(STORE_ID).isEmpty()) {
            log.info("테이블 시드 데이터가 이미 존재합니다. 스킵합니다.");
            return;
        }

        String now = Instant.now().toString();
        for (int i = 1; i <= TABLE_COUNT; i++) {
            Table table = new Table();
            table.setStoreId(STORE_ID);
            table.setTableNumber(i);
            table.setStatus(TableStatus.AVAILABLE.name());
            table.setCreatedAt(now);
            table.setUpdatedAt(now);
            tableRepository.save(table);
        }
        log.info("테이블 시드 데이터 {}개 생성 완료", TABLE_COUNT);
    }
}
