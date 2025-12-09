import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

let stompClient = null;

export const connectWebSocket = (onMessageReceived) => {
  const WS_URL = import.meta.env.VITE_WS_URL || 'http://localhost:8080/ws';
  
  try {
    const socket = new SockJS(WS_URL);
    stompClient = new Client({
      webSocketFactory: () => socket,
      reconnectDelay: 5000,
      heartbeatIncoming: 4000,
      heartbeatOutgoing: 4000,
      onConnect: () => {
        console.log('WebSocket Connected');
        stompClient.subscribe('/topic/messages', (message) => {
          try {
            const data = JSON.parse(message.body);
            onMessageReceived(data);
          } catch (error) {
            console.error('Error parsing WebSocket message:', error);
          }
        });
      },
      onStompError: (frame) => {
        console.error('WebSocket Error:', frame);
      },
      onDisconnect: () => {
        console.log('WebSocket Disconnected');
      },
      onWebSocketError: (error) => {
        console.error('WebSocket connection error:', error);
        // Don't break the app if WebSocket fails
      },
    });
    
    stompClient.activate();
    return stompClient;
  } catch (error) {
    console.error('Failed to initialize WebSocket:', error);
    // Return null so app doesn't break
    return null;
  }
};

export const disconnectWebSocket = () => {
  if (stompClient) {
    stompClient.deactivate();
    stompClient = null;
  }
};

export default { connectWebSocket, disconnectWebSocket };

