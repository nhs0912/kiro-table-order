package com.tableorder.table.repository;

import com.tableorder.table.model.TableSession;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.util.Optional;

@Repository
public class TableSessionRepository {

    private final DynamoDbTable<TableSession> sessionTable;

    public TableSessionRepository(DynamoDbEnhancedClient enhancedClient) {
        this.sessionTable = enhancedClient.table("TableSessions", TableSchema.fromBean(TableSession.class));
    }

    public Optional<TableSession> findBySessionId(String sessionId) {
        Key key = Key.builder().partitionValue(sessionId).build();
        return Optional.ofNullable(sessionTable.getItem(key));
    }

    public void save(TableSession session) {
        sessionTable.putItem(session);
    }

    public void update(TableSession session) {
        sessionTable.updateItem(session);
    }
}
