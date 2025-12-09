# Branch Messaging Web App - Project Summary

## ✅ All Core Requirements Met

### 1. ✅ Multi-Agent Support
- Multiple agents can log in simultaneously (no authentication required)
- Each agent enters their name to access the portal
- All agents can view and respond to messages in real-time

### 2. ✅ Customer Message API
- Customers can send messages via web form
- Messages are stored in PostgreSQL database
- API endpoint: `POST /api/messages`

### 3. ✅ CSV Data Import
- CSV import functionality implemented
- Messages from CSV file stored in database
- Endpoint: `POST /api/import/csv/path`

### 4. ✅ View and Respond to Messages
- Agents can view all messages in a list
- Click on any message to view details
- Agents can respond to individual messages
- Response history is maintained

### 5. ✅ Urgency Detection
- Automatic urgency scoring based on keywords
- Urgent messages flagged and highlighted
- Urgency score displayed for each message
- Filter by urgent messages

### 6. ✅ Search Functionality
- Full-text search over messages using PostgreSQL
- Search by message content or user ID
- Real-time search results

### 7. ✅ Customer Context Information
- Customer information displayed in message detail view
- External profile and internal info fields
- Message history per customer
- Total messages and responses tracked

### 8. ✅ Canned Messages
- Pre-configured response templates
- Categorized canned messages
- Quick selection for agents
- CRUD operations for canned messages

### 9. ✅ Real-Time Updates
- WebSocket implementation for real-time messaging
- New messages appear instantly for agents
- Customer responses appear in real-time
- Works for multiple concurrent users

## Application Flow

### Home Page
- User selects role: **Agent** or **Customer**

### Customer Flow
1. Enter User ID
2. View message interface
3. Send messages
4. Receive agent responses in real-time
5. View message history

### Agent Flow
1. Enter agent name (login)
2. View dashboard with statistics
3. Browse messages (All/Urgent/Unread)
4. Search messages
5. Select message to view details
6. View customer information
7. Use canned messages for quick responses
8. Send responses
9. Real-time updates for new messages

## Technology Stack

### Backend
- Java 17
- Spring Boot 3.2.0
- Spring Data JPA
- Spring WebSocket
- PostgreSQL (Neon DB)
- Maven

### Frontend
- React 19
- Vite
- Axios
- SockJS & STOMP (WebSocket)
- Simple, minimalistic UI

## Project Structure

```
branch/
├── Backend/              # Spring Boot application
│   ├── src/
│   │   └── main/
│   │       ├── java/    # Java source files
│   │       └── resources/
│   └── pom.xml
├── Frontend/            # React application
│   ├── src/
│   │   ├── components/  # React components
│   │   └── services/   # API & WebSocket services
│   └── package.json
├── start.sh             # Start both services
├── stop.sh              # Stop both services
└── README.md            # Setup instructions
```

## Key Features

1. **Simple UI**: Clean, minimalistic design easy to understand
2. **Real-Time**: WebSocket for instant message updates
3. **Urgency Detection**: Automatic flagging of urgent messages
4. **Search**: Full-text search capability
5. **Customer Context**: Rich customer information display
6. **Canned Messages**: Quick response templates
7. **Multi-User**: Supports multiple agents simultaneously

## Running the Application

```bash
# Start both backend and frontend
./start.sh

# Stop both services
./stop.sh
```

## Access Points

- **Home**: http://localhost:3000
- **Backend API**: http://localhost:8080/api
- **Swagger UI**: http://localhost:8080/swagger-ui.html

## Interview Talking Points

1. **Architecture**: Clean separation between frontend and backend
2. **Real-Time**: WebSocket implementation for live updates
3. **Database**: PostgreSQL with full-text search
4. **Urgency Algorithm**: Keyword-based scoring system
5. **Scalability**: Designed to handle multiple concurrent users
6. **Simple UI**: Easy to use, minimalistic design
7. **Error Handling**: Graceful error handling throughout
8. **Code Quality**: Clean, maintainable code structure

