import { useState, useEffect } from 'react';
import { messageService, customerService, cannedMessageService } from '../services/api';
import { connectWebSocket, disconnectWebSocket } from '../services/websocket';
import './MessageDetail.css';

const MessageDetail = ({ message, onMessageUpdate, agentName: propAgentName }) => {
  const [currentMessage, setCurrentMessage] = useState(message);
  const [response, setResponse] = useState('');
  const [agentName, setAgentName] = useState(propAgentName || 'Agent 1');
  
  // Update agentName if prop changes
  useEffect(() => {
    if (propAgentName) {
      setAgentName(propAgentName);
    }
  }, [propAgentName]);

  // Update currentMessage when message prop changes
  useEffect(() => {
    setCurrentMessage(message);
  }, [message]);

  const [customer, setCustomer] = useState(null);
  const [cannedMessages, setCannedMessages] = useState([]);
  const [showCannedMessages, setShowCannedMessages] = useState(false);
  const [showBreakdown, setShowBreakdown] = useState(false);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (currentMessage) {
      loadCustomerInfo();
      loadCannedMessages();
      if (!currentMessage.isRead) {
        markAsRead();
      }
    }
  }, [currentMessage]);

  // WebSocket listener for real-time updates
  useEffect(() => {
    if (!currentMessage) return;

    const onMessageReceived = (updatedMessage) => {
      // If this is an update to the currently displayed message
      if (updatedMessage.id === currentMessage.id) {
        setCurrentMessage(updatedMessage);
        if (onMessageUpdate) {
          onMessageUpdate();
        }
      }
    };

    const timer = setTimeout(() => {
      try {
        connectWebSocket(onMessageReceived);
      } catch (error) {
        console.error('WebSocket connection error:', error);
      }
    }, 500);

    return () => {
      clearTimeout(timer);
      // Don't disconnect here as it might be used by other components
    };
  }, [currentMessage?.id]);

  const loadCustomerInfo = async () => {
    if (!currentMessage) return;
    try {
      const response = await customerService.getByUserId(currentMessage.userId);
      setCustomer(response.data);
    } catch (error) {
      console.error('Error loading customer info:', error);
    }
  };

  const loadCannedMessages = async () => {
    try {
      const response = await cannedMessageService.getAll();
      setCannedMessages(response.data);
    } catch (error) {
      console.error('Error loading canned messages:', error);
    }
  };

  const markAsRead = async () => {
    if (!currentMessage) return;
    try {
      await messageService.markAsRead(currentMessage.id);
      if (onMessageUpdate) onMessageUpdate();
    } catch (error) {
      console.error('Error marking as read:', error);
    }
  };

  const handleRespond = async (e) => {
    e.preventDefault();
    if (!response.trim() || !currentMessage) return;

    setLoading(true);
    try {
      const updatedMessage = await messageService.respondToMessage(currentMessage.id, response, agentName);
      setCurrentMessage(updatedMessage.data); // Update immediately
      setResponse('');
      if (onMessageUpdate) onMessageUpdate();
      // Don't show alert, let WebSocket handle the update
    } catch (error) {
      console.error('Error sending response:', error);
      alert('Error sending response');
    } finally {
      setLoading(false);
    }
  };

  const useCannedMessage = (cannedMessage) => {
    setResponse(cannedMessage.content);
    setShowCannedMessages(false);
  };

  if (!currentMessage) {
    return <div className="message-detail empty">Select a message to view details</div>;
  }

  return (
    <div className="message-detail">
      <div className="message-detail-header">
        <h3>Message Details</h3>
        {currentMessage.isUrgent && <span className="urgent-badge">URGENT</span>}
      </div>

      <div className="customer-info-section">
        <h4>Customer Information</h4>
        <div className="customer-info">
          <p><strong>User ID:</strong> {currentMessage.userId}</p>
          {customer && (
            <>
              {customer.phoneNumber && <p><strong>Phone:</strong> {customer.phoneNumber}</p>}
              {customer.email && <p><strong>Email:</strong> {customer.email}</p>}
              {customer.externalProfile && (
                <p><strong>External Profile:</strong> {customer.externalProfile}</p>
              )}
              {customer.internalInfo && (
                <p><strong>Internal Info:</strong> {customer.internalInfo}</p>
              )}
              <p><strong>Total Messages:</strong> {customer.totalMessages}</p>
              <p><strong>Total Responses:</strong> {customer.totalResponses}</p>
            </>
          )}
        </div>
      </div>

      <div className="message-content-section">
        <h4>Original Message</h4>
        <div className="message-content">
          <p>{currentMessage.messageBody}</p>
          <div className="message-meta">
            <span>Received: {new Date(currentMessage.timestamp).toLocaleString()}</span>
            <span>Urgency Score: {currentMessage.urgencyScore.toFixed(1)}</span>
          </div>
          {currentMessage.urgencyBreakdown && (
            <div className="urgency-breakdown">
              <div className="breakdown-header">
                <span className="breakdown-title">Why urgent?</span>
                <span className="breakdown-toggle" onClick={() => setShowBreakdown(!showBreakdown)}>
                  {showBreakdown ? '▼' : '▶'}
                </span>
              </div>
              {showBreakdown && (
                <div className="breakdown-content">
                  {(() => {
                    try {
                      const breakdown = JSON.parse(currentMessage.urgencyBreakdown);
                      return (
                        <>
                          {breakdown.reason && (
                            <div className="breakdown-reason">{breakdown.reason}</div>
                          )}
                          <div className="breakdown-scores">
                            <div className="score-item">
                              <span className="score-label">Keywords:</span>
                              <span className="score-value">{breakdown.keywordScore?.toFixed(1) || '0.0'}</span>
                            </div>
                            {breakdown.regexScore > 0 && (
                              <div className="score-item">
                                <span className="score-label">Patterns:</span>
                                <span className="score-value">+{breakdown.regexScore.toFixed(1)}</span>
                              </div>
                            )}
                            {breakdown.followUpBoost && (
                              <div className="score-item highlight">
                                <span className="score-label">Follow-up:</span>
                                <span className="score-value">+{breakdown.followUpScore?.toFixed(1) || '2.0'}</span>
                              </div>
                            )}
                            <div className="score-item total">
                              <span className="score-label">Total:</span>
                              <span className="score-value">{breakdown.finalScore?.toFixed(1) || '0.0'}</span>
                            </div>
                          </div>
                          {breakdown.matchedKeywords && breakdown.matchedKeywords.length > 0 && (
                            <div className="breakdown-list">
                              <strong>Matched Keywords:</strong>
                              <ul>
                                {breakdown.matchedKeywords.slice(0, 5).map((kw, idx) => (
                                  <li key={idx}>{kw}</li>
                                ))}
                              </ul>
                            </div>
                          )}
                          {breakdown.matchedRegex && breakdown.matchedRegex.length > 0 && (
                            <div className="breakdown-list">
                              <strong>Matched Patterns:</strong>
                              <ul>
                                {breakdown.matchedRegex.map((r, idx) => (
                                  <li key={idx}>{r}</li>
                                ))}
                              </ul>
                            </div>
                          )}
                        </>
                      );
                    } catch (e) {
                      return <div className="breakdown-error">Unable to parse breakdown</div>;
                    }
                  })()}
                </div>
              )}
            </div>
          )}
        </div>
      </div>

      {currentMessage.response && (
        <div className="response-section">
          <h4>Previous Response</h4>
          <div className="response-content">
            <p>{currentMessage.response}</p>
            <div className="response-meta">
              <span>By: {currentMessage.respondedBy}</span>
              <span>At: {new Date(currentMessage.respondedAt).toLocaleString()}</span>
            </div>
          </div>
        </div>
      )}

      <div className="response-form-section">
        <h4>Send Response</h4>
        <div className="canned-messages-control">
          <button
            type="button"
            onClick={() => setShowCannedMessages(!showCannedMessages)}
            className="canned-btn"
          >
            {showCannedMessages ? 'Hide' : 'Show'} Canned Messages
          </button>
        </div>

        {showCannedMessages && (
          <div className="canned-messages-list">
            {cannedMessages.map((canned) => (
              <div
                key={canned.id}
                className="canned-message-item"
                onClick={() => useCannedMessage(canned)}
              >
                <strong>{canned.title}</strong>
                <p>{canned.content.substring(0, 100)}...</p>
                {canned.category && <span className="category">{canned.category}</span>}
              </div>
            ))}
          </div>
        )}

        <form onSubmit={handleRespond} className="response-form">
          <div className="form-group">
            <label>Agent Name:</label>
            <input
              type="text"
              value={agentName}
              onChange={(e) => setAgentName(e.target.value)}
              required
            />
          </div>
          <div className="form-group">
            <label>Response:</label>
            <textarea
              value={response}
              onChange={(e) => setResponse(e.target.value)}
              rows="6"
              required
              placeholder="Type your response here..."
            />
          </div>
          <button type="submit" disabled={loading} className="submit-btn">
            {loading ? 'Sending...' : 'Send Response'}
          </button>
        </form>
      </div>
    </div>
  );
};

export default MessageDetail;

