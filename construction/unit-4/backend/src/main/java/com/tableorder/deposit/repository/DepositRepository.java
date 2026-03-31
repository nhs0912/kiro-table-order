package com.tableorder.deposit.repository;

import com.tableorder.deposit.model.Deposit;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class DepositRepository {

    private final DynamoDbTable<Deposit> depositTable;

    public DepositRepository(DynamoDbEnhancedClient enhancedClient) {
        this.depositTable = enhancedClient.table("Deposits", TableSchema.fromBean(Deposit.class));
    }

    public Optional<Deposit> findByStoreIdDateAndTableNumber(String storeIdDate, Integer tableNumber) {
        Key key = Key.builder()
                .partitionValue(storeIdDate)
                .sortValue(tableNumber)
                .build();
        return Optional.ofNullable(depositTable.getItem(key));
    }

    public List<Deposit> findByStoreIdDate(String storeIdDate) {
        return depositTable.query(QueryConditional.keyEqualTo(
                Key.builder().partitionValue(storeIdDate).build()
        )).items().stream().collect(Collectors.toList());
    }

    public void save(Deposit deposit) {
        depositTable.putItem(deposit);
    }

    public void update(Deposit deposit) {
        depositTable.updateItem(deposit);
    }

    public static String buildStoreIdDate(String storeId, LocalDate date) {
        return storeId + "#" + date.toString();
    }
}
