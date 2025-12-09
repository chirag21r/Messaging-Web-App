# Branch Messaging Web App - Frontend

React frontend for the Branch Customer Service Messaging Application.

## Tech Stack

- **React 19**
- **Vite**
- **Axios** (HTTP client)
- **SockJS & STOMP** (WebSocket)

## Prerequisites

- Node.js 18+ and npm

## Setup Instructions

### 1. Install Dependencies

```bash
cd Frontend
npm install
```

### 2. Environment Variables

Create a `.env` file in the Frontend directory:

```env
VITE_API_URL=http://localhost:8080/api
VITE_WS_URL=http://localhost:8080/ws
```

For production (Render), update these to your backend URL:
```env
VITE_API_URL=https://your-backend.onrender.com/api
VITE_WS_URL=https://your-backend.onrender.com/ws
```

### 3. Run Development Server

```bash
npm run dev
```

The application will start on `http://localhost:3000`

### 4. Build for Production

```bash
npm run build
```

The built files will be in the `dist` directory.

## Deployment on Render

1. Create a new Static Site on Render
2. Connect your GitHub repository
3. Set build command: `cd Frontend && npm install && npm run build`
4. Set publish directory: `Frontend/dist`
5. Add environment variables:
   - `VITE_API_URL` (your backend URL)
   - `VITE_WS_URL` (your backend WebSocket URL)
6. Deploy!

## Features

- ✅ Real-time message updates via WebSocket
- ✅ Message list with filtering (All, Urgent, Unread)
- ✅ Search functionality
- ✅ Message detail view with customer info
- ✅ Response form with canned messages
- ✅ Dashboard with statistics
- ✅ Customer message simulation form
- ✅ Responsive design

## Project Structure

```
Frontend/
├── src/
│   ├── components/
│   │   ├── Dashboard.jsx
│   │   ├── MessageList.jsx
│   │   ├── MessageDetail.jsx
│   │   └── CustomerMessageForm.jsx
│   ├── services/
│   │   ├── api.js
│   │   └── websocket.js
│   ├── App.jsx
│   ├── App.css
│   └── main.jsx
├── package.json
└── vite.config.js
```
