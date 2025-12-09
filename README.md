# Branch Messaging Web App

A complete customer service messaging application for Branch that enables agents to efficiently handle high volumes of customer inquiries with automatic urgency detection and real-time updates.

## 🚀 Features

- ✅ **Multi-Agent Support**: Multiple agents can log in and respond simultaneously
- ✅ **Real-Time Updates**: WebSocket-based instant message delivery
- ✅ **Urgency Detection**: Automatic identification of urgent messages using AI-powered scoring
- ✅ **CSV Import**: Bulk import of customer service messages
- ✅ **Search & Filter**: Full-text search and advanced filtering
- ✅ **Canned Messages**: Quick response templates
- ✅ **Customer Context**: Display customer information for agents
- ✅ **Responsive UI**: Clean, modern interface

## 📋 Requirements

- Java 17+
- Node.js 18+
- PostgreSQL (Neon DB or local)
- Maven 3.6+

## 🛠️ Quick Start

### Local Development

1. **Clone and Setup**
   ```bash
   git clone <repository-url>
   cd branch
   ```

2. **Start Backend**
   ```bash
   cd Backend
   mvn spring-boot:run
   ```
   Backend runs on `http://localhost:8080`

3. **Start Frontend**
   ```bash
   cd Frontend
   npm install
   npm run dev
   ```
   Frontend runs on `http://localhost:3000`

4. **Import CSV Data**
   ```bash
   ./import-csv.sh
   ```

### Using Start Scripts

```bash
# Start both backend and frontend
./start.sh

# Stop both
./stop.sh
```

## 📚 Documentation

- **[PROJECT_FLOW.md](./PROJECT_FLOW.md)** - Complete project flow, architecture, and study guide
- **[REQUIREMENTS_CHECKLIST.md](./REQUIREMENTS_CHECKLIST.md)** - All requirements implementation status
- **[DEPLOYMENT.md](./DEPLOYMENT.md)** - Render deployment guide
- **[SETUP_GUIDE.md](./SETUP_GUIDE.md)** - Detailed setup instructions
- **[URGENCY_IMPLEMENTATION.md](./URGENCY_IMPLEMENTATION.md)** - Urgency detection details

## 🏗️ Architecture

- **Backend**: Spring Boot REST API + WebSocket
- **Frontend**: React with Vite
- **Database**: PostgreSQL with full-text search
- **Real-Time**: WebSocket (STOMP) for instant updates

## 📡 API Documentation

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- API Docs: `http://localhost:8080/api-docs`
- Postman Collection: `Postman_Collection.json`

## 🎯 Core Features

### 1. Urgency Detection
- Keyword-based scoring (High/Medium/Low)
- 7 Regex patterns for common phrases
- Follow-up boost for repeated messages
- Score breakdown stored for transparency

### 2. Real-Time Communication
- WebSocket for instant updates
- New messages appear immediately
- Agent responses delivered in real-time
- No page refresh needed

### 3. Message Management
- View all messages with filtering
- Search by content or user ID
- Sort by urgency and timestamp
- Mark as read/unread

### 4. Customer Information
- Automatic customer profile creation
- Display external/internal info
- Message and response history
- Context for agents

## 📊 Project Statistics

- **Total Messages**: 74
- **Urgent Messages**: 27
- **API Endpoints**: 20+
- **React Components**: 8
- **Backend Services**: 4

## 🚢 Deployment

See [DEPLOYMENT.md](./DEPLOYMENT.md) for Render deployment instructions.

## 📖 Study Guide

For complete project understanding, see [PROJECT_FLOW.md](./PROJECT_FLOW.md) which includes:
- End-to-end flow diagrams
- Urgency detection algorithm
- Real-time communication architecture
- Database schema
- Interview preparation guide

## 🧪 Testing

```bash
# Test API endpoints
curl http://localhost:8080/api/messages/stats

# Test search
curl "http://localhost:8080/api/messages/search?query=loan"

# Import CSV
curl -X POST http://localhost:8080/api/import/csv/path \
  -H "Content-Type: application/json" \
  -d '{"path": "/absolute/path/to/GeneralistRails_Project_MessageData.csv"}'
```

## 📝 License

This project is part of Branch internship assignment.

## 👤 Author

Built for Branch Internship Assignment

---

**Status**: ✅ Production Ready
**All Requirements**: ✅ 8/8 Implemented
