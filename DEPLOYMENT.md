# Deployment Guide - Render

## Prerequisites
- Render account
- PostgreSQL database (Neon DB or Render PostgreSQL)
- Git repository (GitHub/GitLab)

## Backend Deployment

### Step 1: Create Web Service
1. Go to Render Dashboard → New → Web Service
2. Connect your Git repository
3. Configure:
   - **Name**: `branch-messaging-backend`
   - **Environment**: Java
   - **Build Command**: `mvn clean install -DskipTests`
   - **Start Command**: `java -jar target/messaging-app-1.0.0.jar`
   - **Root Directory**: `Backend`

### Step 2: Set Environment Variables
```
DATABASE_URL=<your-postgresql-connection-string>
DATABASE_USER=<your-db-username>
DATABASE_PASSWORD=<your-db-password>
CORS_ORIGINS=https://your-frontend.onrender.com
PORT=8080
JAVA_VERSION=17
SPRING_PROFILES_ACTIVE=render
```

### Step 3: Deploy
- Click "Create Web Service"
- Wait for build to complete
- Note the backend URL (e.g., `https://branch-messaging-backend.onrender.com`)

## Frontend Deployment

### Step 1: Create Static Site
1. Go to Render Dashboard → New → Static Site
2. Connect your Git repository
3. Configure:
   - **Name**: `branch-messaging-frontend`
   - **Build Command**: `cd Frontend && npm install && npm run build`
   - **Publish Directory**: `Frontend/dist`
   - **Root Directory**: `Frontend`

### Step 2: Set Environment Variables
```
VITE_API_URL=https://your-backend.onrender.com/api
VITE_WS_URL=https://your-backend.onrender.com/ws
```

**Important**: Replace `your-backend.onrender.com` with your actual backend URL from Step 3 above.

### Step 3: Deploy
- Click "Create Static Site"
- Wait for build to complete
- Note the frontend URL

### Step 4: Update Backend CORS
1. Go back to Backend service
2. Update `CORS_ORIGINS` environment variable:
   ```
   CORS_ORIGINS=https://your-frontend.onrender.com
   ```
3. Redeploy backend

## Post-Deployment

### Import CSV Data
1. Use Postman or curl to call:
   ```
   POST https://your-backend.onrender.com/api/import/csv/path
   Content-Type: application/json
   
   {
     "path": "/path/to/GeneralistRails_Project_MessageData.csv"
   }
   ```

   **Note**: For Render, you'll need to upload CSV via API endpoint that accepts file uploads, or use the Postman collection.

### Verify Deployment
1. Open frontend URL
2. Test customer message sending
3. Test agent login and message viewing
4. Test real-time updates
5. Check Swagger docs: `https://your-backend.onrender.com/swagger-ui.html`

## Troubleshooting

### Backend Issues
- **Build fails**: Check Java version (should be 17)
- **Database connection fails**: Verify DATABASE_URL format
- **CORS errors**: Update CORS_ORIGINS with frontend URL

### Frontend Issues
- **API calls fail**: Verify VITE_API_URL is correct
- **WebSocket fails**: Verify VITE_WS_URL uses `wss://` (not `ws://`)
- **Build fails**: Check Node version (should be 18+)

### WebSocket Issues
- Render supports WebSocket, but ensure:
  - Frontend uses `wss://` (secure WebSocket)
  - Backend CORS allows frontend origin
  - WebSocket endpoint is `/ws`

## Environment Variables Reference

### Backend
| Variable | Description | Example |
|----------|-------------|---------|
| DATABASE_URL | PostgreSQL connection string | `jdbc:postgresql://...` |
| DATABASE_USER | Database username | `neondb_owner` |
| DATABASE_PASSWORD | Database password | `your-password` |
| CORS_ORIGINS | Allowed frontend origins | `https://app.onrender.com` |
| PORT | Server port | `8080` |
| SPRING_PROFILES_ACTIVE | Spring profile | `render` |

### Frontend
| Variable | Description | Example |
|----------|-------------|---------|
| VITE_API_URL | Backend API URL | `https://backend.onrender.com/api` |
| VITE_WS_URL | WebSocket URL | `https://backend.onrender.com/ws` |

## Notes
- Render free tier has limitations (sleeps after inactivity)
- For production, consider paid tier
- Database should be persistent (not ephemeral)
- WebSocket connections may timeout on free tier

