#!/bin/bash

# Script to start both Backend and Frontend
# Usage: ./start.sh

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

# Colors for output
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}Starting Branch Messaging Application${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

# Check if Java 17 is available
if [ -d "/usr/lib/jvm/java-17-openjdk-amd64" ]; then
    export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
    export PATH=$JAVA_HOME/bin:$PATH
    echo -e "${GREEN}✓ Using Java 17${NC}"
else
    echo -e "${YELLOW}⚠ Warning: Java 17 not found. Using system Java.${NC}"
fi

# Create logs directory
mkdir -p logs

# Start Backend
echo -e "${BLUE}Starting Backend...${NC}"
cd Backend
nohup mvn spring-boot:run > ../logs/backend.log 2>&1 &
BACKEND_PID=$!
echo $BACKEND_PID > ../logs/backend.pid
cd ..
echo -e "${GREEN}✓ Backend started (PID: $BACKEND_PID)${NC}"
echo "  Logs: logs/backend.log"
echo ""

# Wait for backend to start
echo -e "${YELLOW}Waiting for backend to start...${NC}"
sleep 5
for i in {1..30}; do
    if curl -s http://localhost:8080/api/messages/stats > /dev/null 2>&1; then
        echo -e "${GREEN}✓ Backend is ready!${NC}"
        break
    fi
    if [ $i -eq 30 ]; then
        echo -e "${YELLOW}⚠ Backend is taking longer than expected. Check logs/backend.log${NC}"
    fi
    sleep 1
done
echo ""

# Start Frontend
echo -e "${BLUE}Starting Frontend...${NC}"
cd Frontend
nohup npm run dev > ../logs/frontend.log 2>&1 &
FRONTEND_PID=$!
echo $FRONTEND_PID > ../logs/frontend.pid
cd ..
echo -e "${GREEN}✓ Frontend started (PID: $FRONTEND_PID)${NC}"
echo "  Logs: logs/frontend.log"
echo ""

# Wait for frontend to start
echo -e "${YELLOW}Waiting for frontend to start...${NC}"
sleep 3
for i in {1..20}; do
    if curl -s http://localhost:3000 > /dev/null 2>&1; then
        echo -e "${GREEN}✓ Frontend is ready!${NC}"
        break
    fi
    sleep 1
done
echo ""

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}Application Started Successfully!${NC}"
echo -e "${GREEN}========================================${NC}"
echo ""
echo -e "Frontend: ${BLUE}http://localhost:3000${NC}"
echo -e "Backend API: ${BLUE}http://localhost:8080/api${NC}"
echo -e "Swagger UI: ${BLUE}http://localhost:8080/swagger-ui.html${NC}"
echo ""
echo -e "To stop the application, run: ${YELLOW}./stop.sh${NC}"
echo ""

