import { useState, useEffect } from 'react';
import { messageService } from '../services/api';
import { connectWebSocket, disconnectWebSocket } from '../services/websocket';
import './CustomerView.css';

const CustomerView = ({ onBack }) => {
  const [userId, setUserId] = useState('');
  const [isLoggedIn, setIsLoggedIn] = useState(false);
  const [messageBody, setMessageBody] = useState('');
  const [messages, setMessages] = useState([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (isLoggedIn && userId) {
      loadMessages();
      // Connect WebSocket for real-time updates
      const timer = setTimeout(() => {
        const onMessageReceived = (message) => {
          // Check if message is for this user or if it's an update to existing message
          if (message.userId === parseInt(userId)) {
            setMessages(prev => {
              // Check if message already exists (update case - e.g., when agent responds)
              const existingIndex = prev.findIndex(m => m.id === message.id);
              if (existingIndex !== -1) {
                // Update existing message (important for when agent adds response)
                const updated = [...prev];
                updated[existingIndex] = message;
                // Sort to maintain order
                return updated.sort((a, b) => new Date(b.timestamp) - new Date(a.timestamp));
              } else {
                // New message - add to top
                return [message, ...prev].sort((a, b) => new Date(b.timestamp) - new Date(a.timestamp));
              }
            });
          }
        };
        
        try {
          connectWebSocket(onMessageReceived);
        } catch (error) {
          console.error('WebSocket connection error:', error);
        }
      }, 1000);

      return () => {
        clearTimeout(timer);
        disconnectWebSocket();
      };
    }
  }, [isLoggedIn, userId]);

  const handleLogin = (e) => {
    e.preventDefault();
    if (userId.trim()) {
      setIsLoggedIn(true);
      loadMessages();
    }
  };

  const loadMessages = async () => {
    try {
      const response = await messageService.getMessagesByUserId(parseInt(userId));
      // Backend returns newest first, so use as is
      setMessages(response.data || []);
    } catch (error) {
      console.error('Error loading messages:', error);
    }
  };

  const handleSendMessage = async (e) => {
    e.preventDefault();
    if (!messageBody.trim()) return;

    setLoading(true);
    try {
      const newMessage = await messageService.createMessage(parseInt(userId), messageBody);
      // Don't add immediately - let WebSocket handle it to avoid duplicates
      // Just reload messages to ensure consistency
      setTimeout(() => {
        loadMessages();
      }, 500);
      setMessageBody('');
    } catch (error) {
      console.error('Error sending message:', error);
      alert('Failed to send message. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  if (!isLoggedIn) {
    return (
      <div className="customer-view">
        <div className="customer-header">
          <button onClick={onBack} className="back-button">← Back</button>
          <h1>Customer Portal</h1>
        </div>
        <div className="login-form-container">
          <form onSubmit={handleLogin} className="login-form">
            <h2>Enter Your User ID</h2>
            <input
              type="number"
              placeholder="Enter your User ID"
              value={userId}
              onChange={(e) => setUserId(e.target.value)}
              required
              className="user-id-input"
            />
            <button type="submit" className="login-button">Continue</button>
          </form>
        </div>
      </div>
    );
  }

  return (
    <div className="customer-view">
      <div className="customer-header">
        <button onClick={onBack} className="back-button">← Back</button>
        <h1>Customer Portal - User {userId}</h1>
        <button onClick={() => setIsLoggedIn(false)} className="logout-button">Logout</button>
      </div>

      <div className="customer-content">
        <div className="message-form-section">
          <h2>Send a Message</h2>
          <form onSubmit={handleSendMessage} className="message-form">
            <textarea
              placeholder="Type your message here..."
              value={messageBody}
              onChange={(e) => setMessageBody(e.target.value)}
              rows="4"
              required
              className="message-input"
            />
            <button type="submit" disabled={loading} className="send-button">
              {loading ? 'Sending...' : 'Send Message'}
            </button>
          </form>
        </div>

        <div className="messages-section">
          <h2>Your Messages</h2>
          <div className="messages-list">
            {messages.length === 0 ? (
              <div className="no-messages">No messages yet. Send your first message!</div>
            ) : (
              messages
                .sort((a, b) => new Date(b.timestamp) - new Date(a.timestamp)) // Ensure newest first
                .map((message) => (
                <div key={message.id} className={`message-item ${message.response ? 'has-response' : ''}`}>
                  <div className="message-header">
                    <span className="message-type">You</span>
                    <span className="message-time">
                      {new Date(message.timestamp).toLocaleString()}
                    </span>
                  </div>
                  <div className="message-body">{message.messageBody}</div>
                  
                  {message.response && (
                    <div className="response-item">
                      <div className="message-header">
                        <span className="message-type agent">Agent: {message.respondedBy || 'Support'}</span>
                        <span className="message-time">
                          {new Date(message.respondedAt).toLocaleString()}
                        </span>
                      </div>
                      <div className="response-body">{message.response}</div>
                    </div>
                  )}
                </div>
              ))
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default CustomerView;

