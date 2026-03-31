package com.tableorder.table.repository;

import com.tableorder.table.model.Table;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class TableRepository {

    private final DynamoDbTable<Table> tableTable;

    public TableRepository(DynamoDbEnhancedClient enhancedClient) {
        this.tableTable = enhancedClient.table("Tables", TableSchema.fromBean(Table.class));
    }

    public List<Table> findByStoreId(String storeId) {
        return tableTable.query(QueryConditional.keyEqualTo(
                Key.builder().partitionValue(storeId).build()
        )).items().stream().collect(Collectors.toList());
    }

    public Optional<Table> findByStoreIdAndTableNumber(String storeId, Integer tableNumber) {
        Key key = Key.builder()
                .partitionValue(storeId)
                .sortValue(tableNumber)
                .build();
        return Optional.ofNullable(tableTable.getItem(key));
    }

    public void save(Table table) {
        tableTable.putItem(table);
    }

    public void update(Table table) {
        tableTable.updateItem(table);
    }
}
