# Branch Messaging Web App - Backend

Spring Boot backend for the Branch Customer Service Messaging Application.

## Tech Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **Spring WebSocket**
- **PostgreSQL** (Neon DB)
- **Maven**
- **Swagger/OpenAPI**

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- PostgreSQL database (Neon DB)

## Setup Instructions

### 1. Database Setup

1. Create a PostgreSQL database on Neon DB (or use your existing database)
2. Get your database connection URL from Neon DB dashboard
3. The URL format should be: `jdbc:postgresql://[host]:[port]/[database]?sslmode=require`

### 2. Environment Variables

Set the following environment variables:

```bash
export DATABASE_URL=jdbc:postgresql://your-neon-db-url
export DATABASE_USER=your-username
export DATABASE_PASSWORD=your-password
export CORS_ORIGINS=http://localhost:3000,https://your-frontend-url.onrender.com
```

For Render deployment, add these in the Render dashboard under Environment Variables.

### 3. Build and Run

```bash
# Navigate to Backend directory
cd Backend

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 4. Import CSV Data

After starting the application, import the CSV file:

**Option 1: Using API endpoint**
```bash
curl -X POST http://localhost:8080/api/import/csv/path \
  -H "Content-Type: application/json" \
  -d '{"path": "/path/to/GeneralistRails_Project_MessageData.csv"}'
```

**Option 2: Using Postman**
- Use the Postman collection provided
- Call the `/api/import/csv/path` endpoint with the CSV file path

## API Documentation

Once the application is running, access Swagger UI at:
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/api-docs

## Key Endpoints

### Messages
- `GET /api/messages` - Get all messages (paginated)
- `GET /api/messages/urgent` - Get urgent messages
- `GET /api/messages/unread` - Get unread messages
- `GET /api/messages/search?query=...` - Search messages
- `GET /api/messages/{id}` - Get message by ID
- `POST /api/messages` - Create new message
- `POST /api/messages/{id}/respond` - Respond to message
- `PUT /api/messages/{id}/read` - Mark message as read
- `GET /api/messages/stats` - Get dashboard statistics

### Canned Messages
- `GET /api/canned-messages` - Get all canned messages
- `POST /api/canned-messages` - Create canned message
- `PUT /api/canned-messages/{id}` - Update canned message
- `DELETE /api/canned-messages/{id}` - Delete canned message

### Customers
- `GET /api/customers` - Get all customers
- `GET /api/customers/{userId}` - Get customer by user ID
- `PUT /api/customers/{userId}` - Update customer info

### Import
- `POST /api/import/csv` - Upload and import CSV file
- `POST /api/import/csv/path` - Import CSV from file path

## WebSocket

WebSocket endpoint: `ws://localhost:8080/ws`

Subscribe to `/topic/messages` to receive real-time message updates.

## Deployment on Render

1. Create a new Web Service on Render
2. Connect your GitHub repository
3. Set build command: `cd Backend && mvn clean install`
4. Set start command: `cd Backend && java -jar target/messaging-app-1.0.0.jar`
5. Add environment variables:
   - `DATABASE_URL`
   - `DATABASE_USER`
   - `DATABASE_PASSWORD`
   - `CORS_ORIGINS` (your frontend URL)
6. Deploy!

## Features

- ✅ Message management with urgency detection
- ✅ Full-text search using PostgreSQL
- ✅ Real-time updates via WebSocket
- ✅ Canned messages for quick responses
- ✅ Customer information management
- ✅ CSV data import
- ✅ RESTful API with Swagger documentation

