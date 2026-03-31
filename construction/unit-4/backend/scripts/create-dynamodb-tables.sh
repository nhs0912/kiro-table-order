#!/bin/bash
# Unit 4: DynamoDB 테이블 생성 스크립트 (Tables, TableSessions, Deposits)

ENDPOINT="http://localhost:8000"

echo "Creating Tables table..."
aws dynamodb create-table \
  --endpoint-url $ENDPOINT \
  --table-name Tables \
  --attribute-definitions \
    AttributeName=storeId,AttributeType=S \
    AttributeName=tableNumber,AttributeType=N \
  --key-schema \
    AttributeName=storeId,KeyType=HASH \
    AttributeName=tableNumber,KeyType=RANGE \
  --billing-mode PAY_PER_REQUEST \
  2>/dev/null && echo "Tables created." || echo "Tables already exists."

echo "Creating TableSessions table..."
aws dynamodb create-table \
  --endpoint-url $ENDPOINT \
  --table-name TableSessions \
  --attribute-definitions \
    AttributeName=sessionId,AttributeType=S \
  --key-schema \
    AttributeName=sessionId,KeyType=HASH \
  --billing-mode PAY_PER_REQUEST \
  2>/dev/null && echo "TableSessions created." || echo "TableSessions already exists."

echo "Creating Deposits table..."
aws dynamodb create-table \
  --endpoint-url $ENDPOINT \
  --table-name Deposits \
  --attribute-definitions \
    AttributeName=storeIdDate,AttributeType=S \
    AttributeName=tableNumber,AttributeType=N \
  --key-schema \
    AttributeName=storeIdDate,KeyType=HASH \
    AttributeName=tableNumber,KeyType=RANGE \
  --billing-mode PAY_PER_REQUEST \
  2>/dev/null && echo "Deposits created." || echo "Deposits already exists."

echo "Unit 4 DynamoDB tables setup complete."
