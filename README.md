# Person & Client Management Microservice

A production-ready serverless microservice built with **Micronaut Framework** and **AWS Lambda**. This system demonstrates modern serverless architecture patterns with comprehensive person and client management, sophisticated relationship modeling, and multi-table DynamoDB design.

## Features

- **RESTful API** for person and client management (full CRUD operations)
- **Person Management** - Comprehensive person entities with multiple contact methods
- **Client-Person Relationships** - Clients linked to persons with caregiver relationships
- **Contact Management** - Multiple emails and phone numbers per person with validation
- **Serverless Architecture** using dedicated AWS Lambda functions for each operation
- **Direct Lambda Integration** (no proxy pattern) - each endpoint has its own Lambda function
- **Multi-Table DynamoDB Design** for clear data separation and maintainability
- **API Gateway** for HTTP routing with direct Lambda integration
- **Fast JAR Deployment** with Micronaut AOT optimizations for quick cold starts
- **Domain-Driven Design** with aggregate patterns and business rule enforcement
- **Comprehensive error handling** and validation at multiple layers
- **Infrastructure as Code** using AWS SAM
- **Automated deployment** scripts with comprehensive testing

## API Endpoints

### Person Management
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/persons` | Create a new person |
| GET | `/persons` | List all persons |
| GET | `/persons/{id}` | Get person by ID |
| PUT | `/persons/{id}` | Update person |
| DELETE | `/persons/{id}` | Delete person |

### Contact Management
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/persons/{personId}/contacts` | Add contact info to person |
| DELETE | `/persons/{personId}/contacts/{contactType}/{contactId}` | Delete contact info |

### Client Management
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/clients` | Create a new client (requires person) |
| GET | `/clients` | List all clients |
| GET | `/clients/{id}` | Get client by ID |
| PUT | `/clients/{id}` | Update client |
| DELETE | `/clients/{id}` | Delete client |
| PUT | `/clients/{id}/caregiver` | Update client caregiver relationship |

## Domain Models

### Person Model
```json
{
  "id": "string (UUID)",
  "firstName": "string (required, 1-50 chars)",
  "lastName": "string (required, 1-50 chars)",
  "middleName": "string (optional, max 50 chars)",
  "address": "string (optional, max 500 chars)",
  "dateOfBirth": "string (ISO 8601 timestamp, optional)",
  "emails": [
    {
      "id": "string (UUID)",
      "value": "string (email address)",
      "type": "EMAIL",
      "label": "string (e.g., 'work', 'home')",
      "primary": "boolean",
      "verified": "boolean"
    }
  ],
  "phoneNumbers": [
    {
      "id": "string (UUID)",
      "value": "string (phone number)",
      "type": "PHONE",
      "label": "string (e.g., 'mobile', 'home')",
      "primary": "boolean",
      "verified": "boolean"
    }
  ],
  "createdAt": "string (ISO 8601 timestamp)",
  "updatedAt": "string (ISO 8601 timestamp)"
}
```

### Client Model
```json
{
  "id": "string (UUID)",
  "selfPersonId": "string (required, Person ID)",
  "caregiverRelationship": {
    "caregiverPersonId": "string (Person ID)",
    "relationshipType": "enum (PARENT, LEGAL_GUARDIAN, etc.)",
    "isLegalGuardian": "boolean",
    "notes": "string (optional)",
    "effectiveFrom": "string (ISO 8601 timestamp, optional)",
    "effectiveTo": "string (ISO 8601 timestamp, optional)"
  },
  "notes": "string (optional, max 1000 chars)",
  "status": "enum (ACTIVE, INACTIVE, SUSPENDED, ARCHIVED)",
  "createdAt": "string (ISO 8601 timestamp)",
  "updatedAt": "string (ISO 8601 timestamp)"
}
```

## Example Usage

### Create a person
```bash
curl -X POST https://your-api-gateway-url/persons \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "middleName": "William",
    "address": "123 Main St, City, State",
    "emails": [
      {
        "value": "john.doe@example.com",
        "type": "EMAIL",
        "label": "personal",
        "primary": true
      }
    ],
    "phoneNumbers": [
      {
        "value": "+1234567890",
        "type": "PHONE",
        "label": "mobile",
        "primary": true
      }
    ]
  }'
```

### Create a client (requires existing person)
```bash
curl -X POST https://your-api-gateway-url/clients \
  -H "Content-Type: application/json" \
  -d '{
    "selfPersonId": "person-123",
    "caregiverRelationship": {
      "caregiverPersonId": "person-456",
      "relationshipType": "PARENT",
      "isLegalGuardian": true,
      "notes": "Primary caregiver"
    },
    "notes": "Client notes",
    "status": "ACTIVE"
  }'
```

## Prerequisites

- **Java 21** or higher
- **AWS CLI** configured with appropriate credentials
- **SAM CLI** (for serverless deployment)
- **Gradle** (included via wrapper)

## Technology Stack

- **Framework**: Micronaut 4.5.4 with compile-time dependency injection
- **Runtime**: Java 21 on AWS Lambda
- **Database**: Amazon DynamoDB with multi-table design
- **API**: Amazon API Gateway with direct Lambda integration
- **Infrastructure**: AWS SAM (Serverless Application Model)
- **Build**: Gradle with Shadow plugin for fat JAR creation
- **Deployment**: Automated with SAM CLI

## Quick Start

### 1. Clone and Setup

```bash
git clone <repository-url>
cd micronaut-lambda-demo
```

### 2. Configure AWS Credentials

```bash
aws configure
# Enter your AWS Access Key ID, Secret Access Key, and region (eu-central-1)
```

### 3. Deploy to AWS

```bash
# Build and deploy everything with SAM
./deploy-jar.sh

# Or set custom parameters
STACK_NAME=my-client-service ENVIRONMENT=prod AWS_REGION=eu-central-1 ./deploy-jar.sh
```

### 4. Test the API

After deployment, you'll get an API Gateway URL. Test it with:

```bash
# List all clients
curl -X GET https://your-api-gateway-url/clients

# Create a new client
curl -X POST https://your-api-gateway-url/clients \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com",
    "phone": "+1234567890",
    "address": "123 Main St"
  }'

# Get client by ID
curl -X GET https://your-api-gateway-url/clients/{client-id}

# Update client
curl -X PUT https://your-api-gateway-url/clients/{client-id} \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Smith",
    "email": "john.smith@example.com",
    "phone": "+1234567890",
    "address": "456 Oak Ave"
  }'

# Delete client
curl -X DELETE https://your-api-gateway-url/clients/{client-id}
```

## Local Development

### Run Tests

```bash
./gradlew test
```

### Build JAR Locally

```bash
./gradlew clean build shadowJar
```

### Create Deployment Package

```bash
cp build/libs/demo-*-all.jar build/libs/function.jar
```

## Infrastructure

The SAM template (`template.yaml`) creates:

- **DynamoDB Tables**:
  - `persons-dev` with `personId` as primary key and email/phone GSIs
  - `clients-dev` with `clientId` as primary key and person/caregiver GSIs
- **Lambda Functions**: 13 individual functions for each API operation
- **API Gateway**: REST API with CORS enabled and direct Lambda integration
- **IAM Roles**: Granular permissions for each Lambda function
- **CloudWatch Logs**: Automatic log groups for monitoring and debugging

## Deployment with SAM

### Deploy

```bash
./deploy-jar.sh
```

The script automatically:
- Checks prerequisites (AWS CLI, SAM CLI, Java)
- Builds the Micronaut application with AOT optimizations
- Creates the fat JAR deployment package
- Deploys using SAM CLI
- Shows the API Gateway URL for testing

### Destroy

```bash
aws cloudformation delete-stack --stack-name client-management-stack --region eu-central-1
```

### Environment Variables

You can customize the deployment:
- `STACK_NAME`: CloudFormation stack name (default: client-management-stack)
- `ENVIRONMENT`: Environment name (default: dev)
- `AWS_REGION`: AWS region (default: eu-central-1)

## Architecture

```
┌─────────────┐    ┌─────────────┐    ┌─────────────────────────────────┐    ┌─────────────────┐
│   Client    │───▶│ API Gateway │───▶│        Lambda Functions         │───▶│    DynamoDB     │
│ (REST API)  │    │             │    │ ┌─────────────────────────────┐ │    │ ┌─────────────┐ │
└─────────────┘    └─────────────┘    │ │ Person Functions:           │ │    │ │ persons-dev │ │
                                      │ │ - CreatePersonFunction      │ │    │ └─────────────┘ │
                                      │ │ - ListPersonsFunction       │ │    │ ┌─────────────┐ │
                                      │ │ - GetPersonByIdFunction     │ │    │ │ clients-dev │ │
                                      │ │ - UpdatePersonFunction      │ │    │ └─────────────┘ │
                                      │ │ - DeletePersonFunction      │ │    └─────────────────┘
                                      │ │ - AddPersonContactFunction  │ │
                                      │ │                             │ │
                                      │ │ Client Functions:           │ │
                                      │ │ - CreateClientFunction      │ │
                                      │ │ - ListClientsFunction       │ │
                                      │ │ - GetClientByIdFunction     │ │
                                      │ │ - UpdateClientFunction      │ │
                                      │ │ - DeleteClientFunction      │ │
                                      │ └─────────────────────────────┘ │
                                      └─────────────────────────────────┘
```

**Direct Lambda Integration**: Each API endpoint is directly integrated with its own Lambda function, providing:
- **Better Performance**: No proxy overhead
- **Granular Scaling**: Each function scales independently
- **Clearer Separation**: Each function has a single responsibility
- **Easier Monitoring**: Function-level metrics and logs

## Error Handling

The application includes comprehensive error handling:

- **400 Bad Request**: Invalid input data or validation errors
- **404 Not Found**: Client not found
- **409 Conflict**: Client with email already exists
- **500 Internal Server Error**: Unexpected errors

All errors return a structured JSON response:

```json
{
  "error": {
    "code": "ERROR_CODE",
    "message": "Human readable error message",
    "status": 400,
    "timestamp": "2025-01-01T12:00:00Z",
    "path": "/clients"
  }
}
```

## Project Structure

```
├── src/main/java/com/pala/micronaut_lambda_demo/
│   ├── function/            # Lambda function handlers
│   │   ├── CreatePersonFunction.java
│   │   ├── ListPersonsFunction.java
│   │   ├── GetPersonByIdFunction.java
│   │   ├── UpdatePersonFunction.java
│   │   ├── DeletePersonFunction.java
│   │   ├── AddPersonContactFunction.java
│   │   ├── CreateClientFunction.java
│   │   ├── ListClientsFunction.java
│   │   ├── GetClientByIdFunction.java
│   │   ├── UpdateClientFunction.java
│   │   ├── DeleteClientFunction.java
│   │   └── UpdateClientCaregiverFunction.java
│   ├── service/             # Business logic layer
│   │   ├── PersonService.java
│   │   └── ClientService.java
│   ├── repository/          # Data access layer
│   │   ├── PersonRepositoryMultiTable.java
│   │   └── ClientRepositoryMultiTable.java
│   ├── model/               # Domain models
│   │   ├── Person.java
│   │   ├── Client.java
│   │   ├── ContactInfo.java
│   │   └── CaregiverRelationship.java
│   ├── exception/           # Custom exceptions
│   ├── DynamoConfiguration.java
│   └── Application.java
├── src/test/java/           # Unit tests
├── template.yaml            # SAM template (Infrastructure as Code)
├── deploy-jar.sh           # JAR deployment script
├── build.gradle.kts        # Build configuration
└── README.md
```

## Architecture Benefits

### Multi-Table DynamoDB Design
- **Clear Data Separation**: Person and Client entities in separate tables
- **Self-Documenting Schema**: Table and attribute names are intuitive
- **Independent Scaling**: Each table can be optimized separately
- **Easier Maintenance**: No complex partition key patterns to decode

### Direct Lambda Integration
- **Better Performance**: No proxy overhead between API Gateway and Lambda
- **Granular Scaling**: Each function scales independently based on usage
- **Clearer Separation**: Each function has a single responsibility
- **Easier Monitoring**: Function-level metrics and logs

### SAM Benefits
- **Simplified Configuration**: Purpose-built for serverless, requiring less boilerplate
- **Built-in Best Practices**: Automatic IAM policies, API Gateway integration, and CloudWatch logs
- **Local Development**: `sam local` commands for testing locally
- **Integrated Deployment**: Single command deployment with `sam deploy`
- **AWS Native**: Direct integration with CloudFormation and AWS services

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests
5. Run tests: `./gradlew test`
6. Submit a pull request

## License

This project is licensed under the MIT License.
