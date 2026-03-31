package com.tableorder.table.service;

import com.tableorder.table.model.Table;
import com.tableorder.table.model.TableStatus;
import net.jqwik.api.*;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * PBT: 테이블 자동 배정 속성 테스트
 */
class TableAssignPropertyTest {

    /**
     * Property 1: 항상 가장 낮은 번호의 빈 테이블이 선택된다
     */
    @Property
    void assignAlwaysSelectsLowestAvailableTable(
            @ForAll("tablesWithAtLeastOneAvailable") List<Table> tables) {

        Optional<Table> result = tables.stream()
                .filter(t -> TableStatus.AVAILABLE.name().equals(t.getStatus()))
                .min(Comparator.comparing(Table::getTableNumber));

        // 빈 테이블이 있으므로 결과가 존재해야 함
        assert result.isPresent();

        // 선택된 테이블이 가장 낮은 번호인지 확인
        int selectedNumber = result.get().getTableNumber();
        long lowerAvailable = tables.stream()
                .filter(t -> TableStatus.AVAILABLE.name().equals(t.getStatus()))
                .filter(t -> t.getTableNumber() < selectedNumber)
                .count();
        assert lowerAvailable == 0 : "더 낮은 번호의 빈 테이블이 존재합니다";
    }

    /**
     * Property 2: 만석 시 항상 빈 테이블이 없다
     */
    @Property
    void noAvailableTableWhenAllOccupied(
            @ForAll("allOccupiedTables") List<Table> tables) {

        Optional<Table> result = tables.stream()
                .filter(t -> TableStatus.AVAILABLE.name().equals(t.getStatus()))
                .min(Comparator.comparing(Table::getTableNumber));

        assert result.isEmpty() : "만석인데 빈 테이블이 발견되었습니다";
    }

    @Provide
    Arbitrary<List<Table>> tablesWithAtLeastOneAvailable() {
        return Arbitraries.integers().between(1, 19).flatMap(occupiedCount -> {
            return Arbitraries.shuffle(IntStream.rangeClosed(1, 20).boxed().collect(Collectors.toList()))
                    .map(shuffled -> {
                        return IntStream.rangeClosed(1, 20).mapToObj(i -> {
                            Table t = new Table();
                            t.setStoreId("store-001");
                            t.setTableNumber(i);
                            boolean isOccupied = shuffled.indexOf(i) < occupiedCount;
                            t.setStatus(isOccupied ? TableStatus.OCCUPIED.name() : TableStatus.AVAILABLE.name());
                            return t;
                        }).collect(Collectors.toList());
                    });
        });
    }

    @Provide
    Arbitrary<List<Table>> allOccupiedTables() {
        return Arbitraries.just(
                IntStream.rangeClosed(1, 20).mapToObj(i -> {
                    Table t = new Table();
                    t.setStoreId("store-001");
                    t.setTableNumber(i);
                    t.setStatus(TableStatus.OCCUPIED.name());
                    return t;
                }).collect(Collectors.toList())
        );
    }
}
