#!/bin/bash

# Script to stop both Backend and Frontend
# Usage: ./stop.sh

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

# Colors for output
RED='\033[0;31m'
YELLOW='\033[1;33m'
GREEN='\033[0;32m'
NC='\033[0m' # No Color

echo -e "${YELLOW}Stopping Branch Messaging Application...${NC}"
echo ""

# Stop Backend
if [ -f "logs/backend.pid" ]; then
    BACKEND_PID=$(cat logs/backend.pid)
    if ps -p $BACKEND_PID > /dev/null 2>&1; then
        kill $BACKEND_PID 2>/dev/null
        echo -e "${GREEN}✓ Backend stopped (PID: $BACKEND_PID)${NC}"
    else
        echo -e "${YELLOW}⚠ Backend process not found${NC}"
    fi
    rm -f logs/backend.pid
else
    # Try to find and kill by process name
    pkill -f "spring-boot:run" 2>/dev/null
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✓ Backend stopped${NC}"
    else
        echo -e "${YELLOW}⚠ Backend was not running${NC}"
    fi
fi

# Stop Frontend
if [ -f "logs/frontend.pid" ]; then
    FRONTEND_PID=$(cat logs/frontend.pid)
    if ps -p $FRONTEND_PID > /dev/null 2>&1; then
        kill $FRONTEND_PID 2>/dev/null
        echo -e "${GREEN}✓ Frontend stopped (PID: $FRONTEND_PID)${NC}"
    else
        echo -e "${YELLOW}⚠ Frontend process not found${NC}"
    fi
    rm -f logs/frontend.pid
else
    # Try to find and kill by process name
    pkill -f "vite" 2>/dev/null
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✓ Frontend stopped${NC}"
    else
        echo -e "${YELLOW}⚠ Frontend was not running${NC}"
    fi
fi

# Clean up any remaining processes
pkill -f "mvn spring-boot:run" 2>/dev/null
pkill -f "node.*vite" 2>/dev/null

echo ""
echo -e "${GREEN}Application stopped successfully!${NC}"

