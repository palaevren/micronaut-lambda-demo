package com.pala.micronaut_lambda_demo.repository;

import com.pala.micronaut_lambda_demo.DynamoConfiguration;
import com.pala.micronaut_lambda_demo.model.ContactInfo;
import com.pala.micronaut_lambda_demo.model.ContactType;
import com.pala.micronaut_lambda_demo.model.Person;
import io.micronaut.context.annotation.Requires;
import io.micronaut.serde.ObjectMapper;
import jakarta.inject.Singleton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;

import java.io.IOException;
import java.time.Instant;
import java.util.*;
import java.util.Arrays;

@Singleton
@Requires(property = "dynamodb.person-table-name")
public class PersonRepositoryMultiTable {
    
    private static final Logger LOG = LoggerFactory.getLogger(PersonRepositoryMultiTable.class);
    
    private final DynamoDbClient dynamoDbClient;
    private final DynamoConfiguration dynamoConfiguration;
    private final ObjectMapper objectMapper;

    public PersonRepositoryMultiTable(DynamoDbClient dynamoDbClient,
                                     DynamoConfiguration dynamoConfiguration,
                                     ObjectMapper objectMapper) {
        this.dynamoDbClient = dynamoDbClient;
        this.dynamoConfiguration = dynamoConfiguration;
        this.objectMapper = objectMapper;
    }

    public Person save(Person person) {
        try {
            // Set timestamps if not already set
            if (person.getId() == null) {
                person.setId(UUID.randomUUID().toString());
            }
            if (person.getCreatedAt() == null) {
                person.setCreatedAt(Instant.now());
            }
            person.setUpdatedAt(Instant.now());

            // Set contact info metadata
            if (person.getEmails() != null) {
                person.getEmails().forEach(email -> {
                    if (email.getId() == null) {
                        email.setId(UUID.randomUUID().toString());
                    }
                    if (email.getCreatedAt() == null) {
                        email.setCreatedAt(Instant.now());
                    }
                    email.setUpdatedAt(Instant.now());
                });
            }

            if (person.getPhoneNumbers() != null) {
                person.getPhoneNumbers().forEach(phone -> {
                    if (phone.getId() == null) {
                        phone.setId(UUID.randomUUID().toString());
                    }
                    if (phone.getCreatedAt() == null) {
                        phone.setCreatedAt(Instant.now());
                    }
                    phone.setUpdatedAt(Instant.now());
                });
            }

            Map<String, AttributeValue> item = buildPersonItem(person);

            PutItemRequest request = PutItemRequest.builder()
                    .tableName(dynamoConfiguration.getPersonTableName())
                    .item(item)
                    .build();

            dynamoDbClient.putItem(request);
            LOG.info("Successfully saved person with ID: {}", person.getId());
            return person;

        } catch (Exception e) {
            LOG.error("Error saving person with ID: {}", person.getId(), e);
            throw new RuntimeException("Failed to save person", e);
        }
    }

    public Optional<Person> findById(String personId) {
        try {
            GetItemRequest request = GetItemRequest.builder()
                    .tableName(dynamoConfiguration.getPersonTableName())
                    .key(Map.of("personId", AttributeValue.builder().s(personId).build()))
                    .build();
                    
            GetItemResponse response = dynamoDbClient.getItem(request);
            
            if (response.hasItem()) {
                return Optional.of(mapItemToPerson(response.item()));
            }
            return Optional.empty();
            
        } catch (Exception e) {
            LOG.error("Error finding person by ID: {}", personId, e);
            throw new RuntimeException("Failed to find person", e);
        }
    }

    public List<Person> findAll() {
        try {
            ScanRequest request = ScanRequest.builder()
                    .tableName(dynamoConfiguration.getPersonTableName())
                    .build();
                    
            ScanResponse response = dynamoDbClient.scan(request);
            
            return response.items().stream()
                    .map(this::mapItemToPerson)
                    .toList();
                    
        } catch (Exception e) {
            LOG.error("Error finding all persons", e);
            throw new RuntimeException("Failed to find persons", e);
        }
    }

    public Optional<Person> findByEmail(String email) {
        try {
            QueryRequest request = QueryRequest.builder()
                    .tableName(dynamoConfiguration.getPersonTableName())
                    .indexName("email-index")
                    .keyConditionExpression("email = :email")
                    .expressionAttributeValues(Map.of(
                        ":email", AttributeValue.builder().s(email).build()
                    ))
                    .build();
                    
            QueryResponse response = dynamoDbClient.query(request);
            
            if (!response.items().isEmpty()) {
                return Optional.of(mapItemToPerson(response.items().get(0)));
            }
            return Optional.empty();
            
        } catch (Exception e) {
            LOG.error("Error finding person by email: {}", email, e);
            throw new RuntimeException("Failed to find person by email", e);
        }
    }

    public void deleteById(String personId) {
        try {
            DeleteItemRequest request = DeleteItemRequest.builder()
                    .tableName(dynamoConfiguration.getPersonTableName())
                    .key(Map.of("personId", AttributeValue.builder().s(personId).build()))
                    .build();
                    
            dynamoDbClient.deleteItem(request);
            LOG.info("Successfully deleted person with ID: {}", personId);
            
        } catch (Exception e) {
            LOG.error("Error deleting person with ID: {}", personId, e);
            throw new RuntimeException("Failed to delete person", e);
        }
    }

    private Map<String, AttributeValue> buildPersonItem(Person person) {
        Map<String, AttributeValue> item = new HashMap<>();
        
        // Simple primary key for person table
        item.put("personId", AttributeValue.builder().s(person.getId()).build());
        
        // Person attributes
        item.put("firstName", AttributeValue.builder().s(person.getFirstName()).build());
        item.put("lastName", AttributeValue.builder().s(person.getLastName()).build());
        
        if (person.getMiddleName() != null) {
            item.put("middleName", AttributeValue.builder().s(person.getMiddleName()).build());
        }
        
        if (person.getDateOfBirth() != null) {
            item.put("dateOfBirth", AttributeValue.builder().s(person.getDateOfBirth().toString()).build());
        }
        
        if (person.getAddress() != null) {
            item.put("address", AttributeValue.builder().s(person.getAddress()).build());
        }
        
        item.put("createdAt", AttributeValue.builder().s(person.getCreatedAt().toString()).build());
        item.put("updatedAt", AttributeValue.builder().s(person.getUpdatedAt().toString()).build());
        
        // Store contact information as JSON strings for simplicity
        try {
            if (person.getEmails() != null && !person.getEmails().isEmpty()) {
                item.put("emails", AttributeValue.builder().s(objectMapper.writeValueAsString(person.getEmails())).build());
                // Add primary email to GSI for lookup
                person.getEmails().stream()
                    .filter(ContactInfo::isPrimary)
                    .findFirst()
                    .ifPresent(email -> item.put("email", AttributeValue.builder().s(email.getValue()).build()));
            }
            
            if (person.getPhoneNumbers() != null && !person.getPhoneNumbers().isEmpty()) {
                item.put("phoneNumbers", AttributeValue.builder().s(objectMapper.writeValueAsString(person.getPhoneNumbers())).build());
                // Add primary phone to GSI for lookup
                person.getPhoneNumbers().stream()
                    .filter(ContactInfo::isPrimary)
                    .findFirst()
                    .ifPresent(phone -> item.put("phoneNumber", AttributeValue.builder().s(phone.getValue()).build()));
            }
        } catch (IOException e) {
            LOG.error("Error serializing contact information", e);
            throw new RuntimeException("Failed to serialize contact information", e);
        }
        
        return item;
    }

    private Person mapItemToPerson(Map<String, AttributeValue> item) {
        try {
            String id = item.get("personId").s();
            String firstName = item.get("firstName").s();
            String lastName = item.get("lastName").s();
            
            Person person = new Person(firstName, lastName);
            person.setId(id);
            
            if (item.containsKey("middleName")) {
                person.setMiddleName(item.get("middleName").s());
            }
            
            if (item.containsKey("dateOfBirth")) {
                person.setDateOfBirth(Instant.parse(item.get("dateOfBirth").s()));
            }
            
            if (item.containsKey("address")) {
                person.setAddress(item.get("address").s());
            }
            
            person.setCreatedAt(Instant.parse(item.get("createdAt").s()));
            person.setUpdatedAt(Instant.parse(item.get("updatedAt").s()));
            
            // Deserialize contact information
            if (item.containsKey("emails")) {
                ContactInfo[] emails = objectMapper.readValue(
                    item.get("emails").s(),
                    ContactInfo[].class
                );
                person.setEmails(new ArrayList<>(Arrays.asList(emails)));
            }

            if (item.containsKey("phoneNumbers")) {
                ContactInfo[] phoneNumbers = objectMapper.readValue(
                    item.get("phoneNumbers").s(),
                    ContactInfo[].class
                );
                person.setPhoneNumbers(new ArrayList<>(Arrays.asList(phoneNumbers)));
            }
            
            return person;
            
        } catch (Exception e) {
            LOG.error("Error mapping item to person", e);
            throw new RuntimeException("Failed to map item to person", e);
        }
    }

    public void addContactInfo(String personId, ContactInfo contactInfo) {
        try {
            Optional<Person> personOpt = findById(personId);
            if (personOpt.isEmpty()) {
                throw new RuntimeException("Person not found with ID: " + personId);
            }

            Person person = personOpt.get();

            // Set contact info metadata
            if (contactInfo.getId() == null) {
                contactInfo.setId(UUID.randomUUID().toString());
            }
            contactInfo.setCreatedAt(Instant.now());
            contactInfo.setUpdatedAt(Instant.now());

            // Add to appropriate list
            if (contactInfo.getType() == ContactType.EMAIL) {
                if (person.getEmails() == null) {
                    person.setEmails(new ArrayList<>());
                }
                person.getEmails().add(contactInfo);
            } else if (contactInfo.getType() == ContactType.PHONE) {
                if (person.getPhoneNumbers() == null) {
                    person.setPhoneNumbers(new ArrayList<>());
                }
                person.getPhoneNumbers().add(contactInfo);
            }

            person.setUpdatedAt(Instant.now());
            save(person);

        } catch (Exception e) {
            LOG.error("Error adding contact info for person: {}", personId, e);
            throw new RuntimeException("Failed to add contact info", e);
        }
    }

    public void deleteContactInfo(String personId, String contactId, ContactType contactType) {
        try {
            Optional<Person> personOpt = findById(personId);
            if (personOpt.isEmpty()) {
                throw new RuntimeException("Person not found with ID: " + personId);
            }

            Person person = personOpt.get();

            // Remove from appropriate list
            if (contactType == ContactType.EMAIL && person.getEmails() != null) {
                person.getEmails().removeIf(contact -> contact.getId().equals(contactId));
            } else if (contactType == ContactType.PHONE && person.getPhoneNumbers() != null) {
                person.getPhoneNumbers().removeIf(contact -> contact.getId().equals(contactId));
            }

            person.setUpdatedAt(Instant.now());
            save(person);

        } catch (Exception e) {
            LOG.error("Error deleting contact info for person: {}", personId, e);
            throw new RuntimeException("Failed to delete contact info", e);
        }
    }
}
