#!/bin/bash

# Simple deployment script using regular JAR (not native image)
set -e

# Colors for output
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Configuration
STACK_NAME="${STACK_NAME:-client-management-stack}"
ENVIRONMENT="${ENVIRONMENT:-dev}"
AWS_REGION="${AWS_REGION:-eu-central-1}"

echo -e "${GREEN}🚀 Deploying Person & Client Management Microservice (Multi-Table Design)${NC}"
echo -e "${GREEN}Stack: ${STACK_NAME}${NC}"
echo -e "${GREEN}Environment: ${ENVIRONMENT}${NC}"
echo -e "${GREEN}Region: ${AWS_REGION}${NC}"
echo ""

# Check prerequisites
echo -e "${YELLOW}📋 Checking prerequisites...${NC}"

if ! command -v sam &> /dev/null; then
    echo -e "${RED}❌ SAM CLI is not installed. Please install it first.${NC}"
    echo "Visit: https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/install-sam-cli.html"
    exit 1
fi

if ! command -v aws &> /dev/null; then
    echo -e "${RED}❌ AWS CLI is not installed. Please install it first.${NC}"
    exit 1
fi

if ! aws sts get-caller-identity &> /dev/null; then
    echo -e "${RED}❌ AWS credentials not configured. Please run 'aws configure' first.${NC}"
    exit 1
fi

echo -e "${GREEN}✅ Prerequisites check passed!${NC}"
echo ""

# Build the application JAR
echo -e "${YELLOW}🔨 Building application JAR...${NC}"
./gradlew clean build

# Create deployment package
echo -e "${YELLOW}📦 Creating deployment package...${NC}"

# Create build directory
mkdir -p build/libs

# Copy the JAR file and rename it
cp build/libs/demo-*-all.jar build/libs/function.jar

# For Lambda, we can use the JAR directly (no need to zip it)
# The JAR file is already a valid deployment package

echo -e "${GREEN}✅ Deployment package created!${NC}"
echo ""

# Deploy with SAM
echo -e "${YELLOW}🚀 Deploying with SAM...${NC}"

sam deploy \
    --template-file template.yaml \
    --stack-name $STACK_NAME \
    --parameter-overrides Environment=$ENVIRONMENT \
    --capabilities CAPABILITY_IAM \
    --region $AWS_REGION \
    --resolve-s3 \
    --no-confirm-changeset \
    --no-fail-on-empty-changeset

echo ""
echo -e "${GREEN}🎉 Deployment completed successfully!${NC}"
echo ""

# Get outputs
echo -e "${YELLOW}📋 Getting deployment information...${NC}"
API_URL=$(aws cloudformation describe-stacks \
    --stack-name $STACK_NAME \
    --region $AWS_REGION \
    --query 'Stacks[0].Outputs[?OutputKey==`ApiGatewayUrl`].OutputValue' \
    --output text)

DYNAMODB_TABLE=$(aws cloudformation describe-stacks \
    --stack-name $STACK_NAME \
    --region $AWS_REGION \
    --query 'Stacks[0].Outputs[?OutputKey==`DynamoDBTableName`].OutputValue' \
    --output text)

echo ""
echo -e "${GREEN}=== DEPLOYMENT SUCCESSFUL ===${NC}"
echo -e "${GREEN}🌐 API Gateway URL:${NC} $API_URL"
echo -e "${GREEN}🗄️  DynamoDB Table:${NC} $DYNAMODB_TABLE"
echo ""
echo -e "${GREEN}🧪 Test your API:${NC}"
echo -e "${YELLOW}# Create a person first${NC}"
echo "curl -X POST $API_URL/persons \\"
echo "  -H 'Content-Type: application/json' \\"
echo "  -d '{\"firstName\":\"John\",\"lastName\":\"Doe\",\"emails\":[{\"value\":\"john@example.com\",\"type\":\"EMAIL\",\"primary\":true}]}'"
echo ""
echo -e "${YELLOW}# List persons${NC}"
echo "curl -X GET $API_URL/persons"
echo ""
echo -e "${YELLOW}# Create a client (requires existing person ID)${NC}"
echo "curl -X POST $API_URL/clients \\"
echo "  -H 'Content-Type: application/json' \\"
echo "  -d '{\"selfPersonId\":\"PERSON_ID_FROM_ABOVE\",\"status\":\"ACTIVE\"}'"
echo ""
echo -e "${YELLOW}# List clients${NC}"
echo "curl -X GET $API_URL/clients"
echo ""
echo -e "${GREEN}🗑️  To destroy the stack:${NC}"
echo "sam delete --stack-name $STACK_NAME --region $AWS_REGION"
echo ""
