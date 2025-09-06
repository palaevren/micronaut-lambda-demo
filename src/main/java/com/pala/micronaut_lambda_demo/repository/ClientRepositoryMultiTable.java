package com.pala.micronaut_lambda_demo.repository;

import com.pala.micronaut_lambda_demo.DynamoConfiguration;
import com.pala.micronaut_lambda_demo.model.*;
import io.micronaut.context.annotation.Requires;
import io.micronaut.serde.ObjectMapper;
import jakarta.inject.Singleton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;

import java.time.Instant;
import java.util.*;

@Singleton
@Requires(property = "dynamodb.client-table-name")
public class ClientRepositoryMultiTable {
    
    private static final Logger LOG = LoggerFactory.getLogger(ClientRepositoryMultiTable.class);
    
    private final DynamoDbClient dynamoDbClient;
    private final DynamoConfiguration dynamoConfiguration;
    private final ObjectMapper objectMapper;

    public ClientRepositoryMultiTable(DynamoDbClient dynamoDbClient,
                                     DynamoConfiguration dynamoConfiguration,
                                     ObjectMapper objectMapper) {
        this.dynamoDbClient = dynamoDbClient;
        this.dynamoConfiguration = dynamoConfiguration;
        this.objectMapper = objectMapper;
    }

    public Client save(Client client) {
        try {
            // Set timestamps if not already set
            if (client.getId() == null) {
                client.setId(UUID.randomUUID().toString());
            }
            if (client.getCreatedAt() == null) {
                client.setCreatedAt(Instant.now());
            }
            client.setUpdatedAt(Instant.now());

            Map<String, AttributeValue> item = buildClientItem(client);

            PutItemRequest request = PutItemRequest.builder()
                    .tableName(dynamoConfiguration.getClientTableName())
                    .item(item)
                    .build();

            dynamoDbClient.putItem(request);
            LOG.info("Successfully saved client with ID: {}", client.getId());
            return client;

        } catch (Exception e) {
            LOG.error("Error saving client with ID: {}", client.getId(), e);
            throw new RuntimeException("Failed to save client", e);
        }
    }

    public Optional<Client> findById(String clientId) {
        try {
            GetItemRequest request = GetItemRequest.builder()
                    .tableName(dynamoConfiguration.getClientTableName())
                    .key(Map.of("clientId", AttributeValue.builder().s(clientId).build()))
                    .build();
                    
            GetItemResponse response = dynamoDbClient.getItem(request);
            
            if (response.hasItem()) {
                return Optional.of(mapItemToClient(response.item()));
            }
            return Optional.empty();
            
        } catch (Exception e) {
            LOG.error("Error finding client by ID: {}", clientId, e);
            throw new RuntimeException("Failed to find client", e);
        }
    }

    public List<Client> findAll() {
        try {
            ScanRequest request = ScanRequest.builder()
                    .tableName(dynamoConfiguration.getClientTableName())
                    .build();
                    
            ScanResponse response = dynamoDbClient.scan(request);
            
            return response.items().stream()
                    .map(this::mapItemToClient)
                    .toList();
                    
        } catch (Exception e) {
            LOG.error("Error finding all clients", e);
            throw new RuntimeException("Failed to find clients", e);
        }
    }

    public Optional<Client> findByPersonId(String personId) {
        try {
            QueryRequest request = QueryRequest.builder()
                    .tableName(dynamoConfiguration.getClientTableName())
                    .indexName("person-index")
                    .keyConditionExpression("selfPersonId = :personId")
                    .expressionAttributeValues(Map.of(
                        ":personId", AttributeValue.builder().s(personId).build()
                    ))
                    .build();
                    
            QueryResponse response = dynamoDbClient.query(request);
            
            if (!response.items().isEmpty()) {
                return Optional.of(mapItemToClient(response.items().get(0)));
            }
            return Optional.empty();
            
        } catch (Exception e) {
            LOG.error("Error finding client by person ID: {}", personId, e);
            throw new RuntimeException("Failed to find client by person ID", e);
        }
    }

    public List<Client> findByCaregiverPersonId(String caregiverPersonId) {
        try {
            QueryRequest request = QueryRequest.builder()
                    .tableName(dynamoConfiguration.getClientTableName())
                    .indexName("caregiver-index")
                    .keyConditionExpression("caregiverPersonId = :caregiverPersonId")
                    .expressionAttributeValues(Map.of(
                        ":caregiverPersonId", AttributeValue.builder().s(caregiverPersonId).build()
                    ))
                    .build();
                    
            QueryResponse response = dynamoDbClient.query(request);
            
            return response.items().stream()
                    .map(this::mapItemToClient)
                    .toList();
                    
        } catch (Exception e) {
            LOG.error("Error finding clients by caregiver person ID: {}", caregiverPersonId, e);
            throw new RuntimeException("Failed to find clients by caregiver person ID", e);
        }
    }

    public void deleteById(String clientId) {
        try {
            DeleteItemRequest request = DeleteItemRequest.builder()
                    .tableName(dynamoConfiguration.getClientTableName())
                    .key(Map.of("clientId", AttributeValue.builder().s(clientId).build()))
                    .build();
                    
            dynamoDbClient.deleteItem(request);
            LOG.info("Successfully deleted client with ID: {}", clientId);
            
        } catch (Exception e) {
            LOG.error("Error deleting client with ID: {}", clientId, e);
            throw new RuntimeException("Failed to delete client", e);
        }
    }

    private Map<String, AttributeValue> buildClientItem(Client client) {
        Map<String, AttributeValue> item = new HashMap<>();
        
        // Simple primary key for client table
        item.put("clientId", AttributeValue.builder().s(client.getId()).build());
        item.put("selfPersonId", AttributeValue.builder().s(client.getSelfPersonId()).build());
        item.put("status", AttributeValue.builder().s(client.getStatus().toString()).build());
        
        if (client.getNotes() != null) {
            item.put("notes", AttributeValue.builder().s(client.getNotes()).build());
        }
        
        item.put("createdAt", AttributeValue.builder().s(client.getCreatedAt().toString()).build());
        item.put("updatedAt", AttributeValue.builder().s(client.getUpdatedAt().toString()).build());
        
        // Store caregiver relationship
        if (client.getCaregiverRelationship() != null) {
            CaregiverRelationship rel = client.getCaregiverRelationship();
            item.put("caregiverPersonId", AttributeValue.builder().s(rel.getCaregiverPersonId()).build());
            item.put("relationshipType", AttributeValue.builder().s(rel.getRelationshipType().toString()).build());
            item.put("isLegalGuardian", AttributeValue.builder().bool(rel.isLegalGuardian()).build());
            
            if (rel.getNotes() != null) {
                item.put("caregiverNotes", AttributeValue.builder().s(rel.getNotes()).build());
            }
            if (rel.getEffectiveFrom() != null) {
                item.put("effectiveFrom", AttributeValue.builder().s(rel.getEffectiveFrom().toString()).build());
            }
            if (rel.getEffectiveTo() != null) {
                item.put("effectiveTo", AttributeValue.builder().s(rel.getEffectiveTo().toString()).build());
            }
        }
        
        return item;
    }

    private Client mapItemToClient(Map<String, AttributeValue> item) {
        try {
            String id = item.get("clientId").s();
            String selfPersonId = item.get("selfPersonId").s();
            ClientStatus status = ClientStatus.valueOf(item.get("status").s());
            String notes = item.containsKey("notes") ? item.get("notes").s() : null;
            Instant createdAt = Instant.parse(item.get("createdAt").s());
            Instant updatedAt = Instant.parse(item.get("updatedAt").s());

            CaregiverRelationship caregiverRelationship = null;
            if (item.containsKey("caregiverPersonId")) {
                caregiverRelationship = new CaregiverRelationship();
                caregiverRelationship.setCaregiverPersonId(item.get("caregiverPersonId").s());
                caregiverRelationship.setRelationshipType(RelationshipType.valueOf(item.get("relationshipType").s()));
                caregiverRelationship.setLegalGuardian(item.get("isLegalGuardian").bool());
                
                if (item.containsKey("caregiverNotes")) {
                    caregiverRelationship.setNotes(item.get("caregiverNotes").s());
                }
                if (item.containsKey("effectiveFrom")) {
                    caregiverRelationship.setEffectiveFrom(Instant.parse(item.get("effectiveFrom").s()));
                }
                if (item.containsKey("effectiveTo")) {
                    caregiverRelationship.setEffectiveTo(Instant.parse(item.get("effectiveTo").s()));
                }
            }

            return new Client(id, selfPersonId, caregiverRelationship, notes, status, createdAt, updatedAt);
            
        } catch (Exception e) {
            LOG.error("Error mapping item to client", e);
            throw new RuntimeException("Failed to map item to client", e);
        }
    }

    public List<Client> findByCaregiver(String caregiverPersonId) {
        return findByCaregiverPersonId(caregiverPersonId);
    }
}
