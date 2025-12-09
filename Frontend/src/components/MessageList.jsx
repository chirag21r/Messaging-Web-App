import { useState, useEffect } from 'react';
import { messageService } from '../services/api';
import './MessageList.css';

const MessageList = ({ onSelectMessage, selectedMessageId, filter = 'all', refreshKey = 0 }) => {
  const [messages, setMessages] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [searchQuery, setSearchQuery] = useState('');

  useEffect(() => {
    loadMessages();
  }, [page, filter, searchQuery, refreshKey]);

  // Reset to page 0 when refreshKey changes (new message arrived)
  useEffect(() => {
    if (refreshKey > 0 && page !== 0) {
      setPage(0);
    }
  }, [refreshKey]);

  const loadMessages = async () => {
    setLoading(true);
    try {
      let response;
      if (searchQuery && searchQuery.trim()) {
        response = await messageService.searchMessages(searchQuery.trim(), page, 20);
      } else if (filter === 'urgent') {
        response = await messageService.getUrgentMessages(page, 20);
      } else if (filter === 'unread') {
        // Get only unread messages that are NOT urgent
        response = await messageService.getUnreadMessages(page, 20);
      } else if (filter === 'unread-urgent') {
        // Get unread messages and filter for urgent
        response = await messageService.getUnreadMessages(page, 50);
        // Filter for urgent on client side
        if (response.data.content) {
          const urgentUnread = response.data.content.filter(m => m.isUrgent);
          response.data.content = urgentUnread;
          response.data.totalElements = urgentUnread.length;
          response.data.totalPages = Math.ceil(urgentUnread.length / 20);
        }
      } else {
        response = await messageService.getAllMessages(page, 20);
      }
      const newMessages = response.data.content || [];
      // Sort by timestamp DESC (newest first) to ensure new messages appear at top
      const sortedMessages = [...newMessages].sort((a, b) => {
        const timeDiff = new Date(b.timestamp) - new Date(a.timestamp);
        return timeDiff;
      });
      setMessages(sortedMessages);
      setTotalPages(response.data.totalPages || 0);
    } catch (error) {
      console.error('Error loading messages:', error);
      setMessages([]);
      setTotalPages(0);
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = (e) => {
    e.preventDefault();
    if (!searchQuery.trim()) {
      return; // Don't search if query is empty
    }
    setPage(0);
    loadMessages();
  };

  const handleClearSearch = () => {
    setSearchQuery('');
    setPage(0);
  };

  return (
    <div className="message-list">
      <div className="message-list-header">
        <h3>Messages {filter !== 'all' && `(${filter})`}</h3>
        <form onSubmit={handleSearch} className="search-form">
          <input
            type="text"
            placeholder="Search messages or user ID..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            className="search-input"
          />
          {searchQuery && (
            <button type="button" onClick={handleClearSearch} className="clear-btn">
              ✕
            </button>
          )}
          <button type="submit" className="search-btn" disabled={!searchQuery.trim()}>
            Search
          </button>
        </form>
      </div>
      
      {loading ? (
        <div className="loading">Loading messages...</div>
      ) : messages.length === 0 ? (
        <div className="no-messages">No messages found</div>
      ) : (
        <>
          <div className="messages">
            {messages.map((message) => (
              <div
                key={message.id}
                className={`message-item ${message.isUrgent ? 'urgent' : ''} ${!message.isRead ? 'unread' : ''} ${selectedMessageId === message.id ? 'selected' : ''}`}
                onClick={() => onSelectMessage(message)}
              >
                <div className="message-header">
                  <div className="header-left">
                    <span className="user-id">User {message.userId}</span>
                    {message.isUrgent && <span className="urgent-badge">URGENT</span>}
                    {!message.isRead && <span className="unread-badge">NEW</span>}
                  </div>
                </div>
                <div className="message-preview">
                  {message.messageBody.substring(0, 100)}
                  {message.messageBody.length > 100 && '...'}
                </div>
                <div className="message-footer">
                  <span className="timestamp">
                    {new Date(message.timestamp).toLocaleString()}
                  </span>
                  {message.urgencyScore > 0 && (
                    <span className="urgency-score">Score: {message.urgencyScore.toFixed(1)}</span>
                  )}
                </div>
              </div>
            ))}
          </div>
          
          <div className="pagination">
            <button
              onClick={() => setPage(p => Math.max(0, p - 1))}
              disabled={page === 0}
            >
              Previous
            </button>
            <span>Page {page + 1} of {totalPages || 1}</span>
            <button
              onClick={() => setPage(p => p + 1)}
              disabled={page >= totalPages - 1}
            >
              Next
            </button>
          </div>
        </>
      )}
    </div>
  );
};

export default MessageList;

