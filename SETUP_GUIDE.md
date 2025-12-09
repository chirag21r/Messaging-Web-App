# Setup Guide - Branch Messaging Web App

## Quick Start Guide

### Prerequisites
- Java 17+
- Maven 3.6+
- Node.js 18+ and npm
- PostgreSQL database (Neon DB recommended)

### Step 1: Database Setup

1. Create a PostgreSQL database on [Neon DB](https://neon.tech)
2. Copy your connection string from the Neon dashboard
3. Extract the connection details:
   - Host, Port, Database name
   - Username and Password

### Step 2: Backend Setup

```bash
cd Backend

# Set environment variables (Linux/Mac)
export DATABASE_URL=jdbc:postgresql://your-host:5432/your-database?sslmode=require
export DATABASE_USER=your-username
export DATABASE_PASSWORD=your-password
export CORS_ORIGINS=http://localhost:3000

# Build and run
mvn clean install
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

### Step 3: Import CSV Data

After the backend is running, import the CSV file:

**Option A: Using the script**
```bash
cd ..
./import-csv.sh GeneralistRails_Project_MessageData.csv
```

**Option B: Using Postman**
1. Import `Postman_Collection.json` into Postman
2. Use the "Import CSV from Path" request
3. Set the path to your CSV file location

**Option C: Using curl**
```bash
curl -X POST http://localhost:8080/api/import/csv/path \
  -H "Content-Type: application/json" \
  -d '{"path": "/full/path/to/GeneralistRails_Project_MessageData.csv"}'
```

### Step 4: Frontend Setup

```bash
cd Frontend

# Install dependencies
npm install

# Create .env file
echo "VITE_API_URL=http://localhost:8080/api" > .env
echo "VITE_WS_URL=http://localhost:8080/ws" >> .env

# Run development server
npm run dev
```

The frontend will start on `http://localhost:3000`

### Step 5: Access the Application

1. Open `http://localhost:3000` in your browser
2. You should see the dashboard with message statistics
3. Use the customer message form to simulate incoming messages
4. Test real-time updates by opening multiple browser tabs

## Testing the Application

### Test Real-time Updates
1. Open the app in two browser tabs
2. Use the customer message form to send a message
3. The message should appear in both tabs in real-time

### Test Urgency Detection
Send messages with urgent keywords:
- "When will my loan be disbursed?" (High urgency)
- "I need the batch number urgently" (High urgency)
- "How do I update my account?" (Low urgency)

### Test Search
1. Use the search bar in the message list
2. Search for keywords like "loan", "payment", "approval"
3. Search for user IDs like "208"

### Test Canned Messages
1. Click on a message to view details
2. Click "Show Canned Messages"
3. Select a canned message to auto-fill the response

## Deployment on Render

### Backend Deployment

1. **Create Web Service**
   - Go to Render dashboard
   - Click "New" → "Web Service"
   - Connect your GitHub repository

2. **Configure Build**
   - Build Command: `cd Backend && mvn clean install`
   - Start Command: `cd Backend && java -jar target/messaging-app-1.0.0.jar`

3. **Set Environment Variables**
   - `DATABASE_URL` - Your Neon DB connection URL
   - `DATABASE_USER` - Your database username
   - `DATABASE_PASSWORD` - Your database password
   - `CORS_ORIGINS` - Your frontend URL (e.g., `https://your-frontend.onrender.com`)

4. **Deploy**
   - Click "Create Web Service"
   - Wait for deployment to complete
   - Note your backend URL

### Frontend Deployment

1. **Create Static Site**
   - Go to Render dashboard
   - Click "New" → "Static Site"
   - Connect your GitHub repository

2. **Configure Build**
   - Build Command: `cd Frontend && npm install && npm run build`
   - Publish Directory: `Frontend/dist`

3. **Set Environment Variables**
   - `VITE_API_URL` - Your backend API URL (e.g., `https://your-backend.onrender.com/api`)
   - `VITE_WS_URL` - Your backend WebSocket URL (e.g., `wss://your-backend.onrender.com/ws`)

4. **Deploy**
   - Click "Create Static Site"
   - Wait for deployment to complete
   - Update backend `CORS_ORIGINS` with your frontend URL

## Troubleshooting

### Backend won't start
- Check Java version: `java -version` (should be 17+)
- Check database connection string
- Check if port 8080 is available

### Frontend can't connect to backend
- Check `VITE_API_URL` in `.env` file
- Check CORS settings in backend
- Check if backend is running

### CSV import fails
- Check file path is absolute
- Check file format matches expected CSV structure
- Check backend logs for errors

### WebSocket not working
- Check `VITE_WS_URL` in frontend `.env`
- For production, use `wss://` instead of `ws://`
- Check backend WebSocket configuration

## API Documentation

Once backend is running:
- Swagger UI: http://localhost:8080/swagger-ui.html
- API Docs: http://localhost:8080/api-docs

## Features Checklist

- ✅ Multi-agent support (no authentication)
- ✅ Customer message API
- ✅ CSV data import
- ✅ Message viewing and responses
- ✅ Urgency detection
- ✅ Full-text search
- ✅ Customer context
- ✅ Canned messages
- ✅ Real-time updates

## Support

For issues or questions, refer to:
- Backend README: `Backend/README.md`
- Frontend README: `Frontend/README.md`
- Main README: `README.md`

