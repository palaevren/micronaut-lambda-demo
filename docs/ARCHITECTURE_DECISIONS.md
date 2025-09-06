# Architecture Decisions

## DynamoDB Single-Table Design

### Why Single Table?

1. **Cost Efficiency**: One table reduces DynamoDB costs significantly
2. **Performance**: Related data is co-located for faster queries
3. **Microservice Ownership**: Each service owns its complete data model
4. **Atomic Transactions**: Can perform ACID transactions across related entities
5. **Scalability**: DynamoDB scales better with fewer tables

### Table Structure

```
Main Table (pk, sk):
- Person: pk="PERSON#<id>", sk="METADATA"
- Person Contact: pk="PERSON#<id>", sk="CONTACT#<type>#<id>"
- Client: pk="CLIENT#<id>", sk="METADATA"

Email/Phone Index (email_phone_pk, email_phone_sk):
- Email lookup: pk="EMAIL", sk="<email_address>"
- Phone lookup: pk="PHONE", sk="<phone_number>"

Caregiver Index (caregiver_pk, caregiver_sk):
- Caregiver relationships: pk="CAREGIVER#<person_id>", sk="CLIENT#<client_id>"
```

### Access Patterns Supported

1. **Get Person by ID**: Query main table with pk="PERSON#<id>"
2. **Get Person by Email**: Query email-phone-index with pk="EMAIL", sk="<email>"
3. **Get Person by Phone**: Query email-phone-index with pk="PHONE", sk="<phone>"
4. **Get Clients by Caregiver**: Query caregiver-index with pk="CAREGIVER#<person_id>"
5. **Get Client by ID**: Query main table with pk="CLIENT#<id>"

## Patterns Implemented

### ✅ Aggregate Pattern (Partial)

**Person Aggregate:**
- Root: Person entity
- Entities: ContactInfo (emails, phones)
- Value Objects: ContactType, timestamps
- Business Rules: Primary contact validation, email format validation

**Client Aggregate:**
- Root: Client entity  
- Entities: CaregiverRelationship
- Value Objects: ClientStatus, RelationshipType
- Business Rules: Person existence validation, caregiver validation

### ✅ Direct Lambda Integration (No Proxy)

Each API endpoint maps to a dedicated Lambda function:
- `POST /persons` → CreatePersonFunction
- `GET /persons` → ListPersonsFunction
- `GET /persons/{id}` → GetPersonByIdFunction
- `POST /clients` → CreateClientFunction
- etc.

### ✅ Event-Driven Architecture (Foundation)

- SQS queues for PersonEvents and ClientEvents
- Event models for async communication
- Dead letter queue for error handling
- Ready for future microservice communication

## Improvements Needed

### 1. Better Attribute Names
Current generic names (gsi1pk, gsi1sk) should be more descriptive:
- `email_phone_pk` instead of `gsi1pk`
- `caregiver_pk` instead of `gsi2pk`

### 2. Stronger Aggregate Boundaries
- Add domain events for aggregate changes
- Implement aggregate consistency rules
- Add aggregate version for optimistic locking

### 3. Enhanced Domain Events
```java
// Example domain events
PersonCreatedEvent
PersonEmailAddedEvent
ClientCaregiverAssignedEvent
```

### 4. Repository Pattern Enhancement
- Abstract DynamoDB implementation details
- Add proper error handling and retries
- Implement caching strategies

## Trade-offs Made

### Single Table Benefits vs Complexity
- **Benefit**: Lower cost, better performance
- **Cost**: More complex queries, harder debugging

### Direct Lambda vs Proxy
- **Benefit**: Better performance, clearer separation
- **Cost**: More Lambda functions to manage

### Event-Driven vs Synchronous
- **Benefit**: Better scalability, loose coupling
- **Cost**: Eventual consistency, more complex debugging
