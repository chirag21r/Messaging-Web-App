import { useState, useEffect } from 'react';
import MessageList from './MessageList';
import MessageDetail from './MessageDetail';
import { messageService } from '../services/api';
import { connectWebSocket, disconnectWebSocket } from '../services/websocket';
import './AgentPortal.css';

const AgentPortal = ({ agentName, onLogout }) => {
  const [selectedMessage, setSelectedMessage] = useState(null);
  const [filter, setFilter] = useState('all');
  const [refreshKey, setRefreshKey] = useState(0);
  const [stats, setStats] = useState({
    totalMessages: 0,
    unreadMessages: 0,
    urgentMessages: 0,
    unreadUrgentMessages: 0,
  });

  useEffect(() => {
    loadStats();
    const statsInterval = setInterval(loadStats, 10000); // Refresh every 10 seconds

    // Connect WebSocket for real-time updates
    const timer = setTimeout(() => {
      const onMessageReceived = (message) => {
        console.log('New message received:', message);
        // Force refresh to show new message at top
        setRefreshKey(prev => prev + 1);
        loadStats(); // Refresh stats when new message arrives
      };

      try {
        const client = connectWebSocket(onMessageReceived);
        if (!client) {
          console.warn('WebSocket connection failed, continuing without real-time updates');
        }
      } catch (error) {
        console.error('Failed to connect WebSocket:', error);
      }
    }, 1000);

    return () => {
      clearTimeout(timer);
      clearInterval(statsInterval);
      disconnectWebSocket();
    };
  }, []);

  const loadStats = async () => {
    try {
      const response = await messageService.getDashboardStats();
      setStats(response.data);
    } catch (error) {
      console.error('Error loading stats:', error);
    }
  };

  const handleSelectMessage = (message) => {
    setSelectedMessage(message);
  };

  const handleMessageUpdate = () => {
    setRefreshKey(prev => prev + 1);
  };

  return (
    <div className="agent-portal">
      <header className="agent-header">
        <div>
          <h1>Agent Portal</h1>
          <p className="agent-name">Logged in as: {agentName}</p>
        </div>
        <div className="header-actions">
          <button
            className={filter === 'all' ? 'active' : ''}
            onClick={() => setFilter('all')}
          >
            All Messages ({stats.totalMessages})
          </button>
          <button
            className={filter === 'urgent' ? 'active' : ''}
            onClick={() => setFilter('urgent')}
          >
            Urgent ({stats.urgentMessages})
          </button>
          <button
            className={filter === 'unread' ? 'active' : ''}
            onClick={() => setFilter('unread')}
          >
            Unread ({stats.unreadMessages})
          </button>
          <button
            className={filter === 'unread-urgent' ? 'urgent-unread-button active' : 'urgent-unread-button'}
            onClick={() => setFilter('unread-urgent')}
          >
            Urgent Unread ({stats.unreadUrgentMessages})
          </button>
          <button onClick={onLogout} className="logout-button">
            Logout
          </button>
        </div>
      </header>

      <div className="agent-content">
        <div className="messages-panel">
          <MessageList
            key={refreshKey}
            refreshKey={refreshKey}
            onSelectMessage={handleSelectMessage}
            selectedMessageId={selectedMessage?.id}
            filter={filter}
          />
        </div>

        <div className="detail-panel">
          <MessageDetail
            message={selectedMessage}
            onMessageUpdate={handleMessageUpdate}
            agentName={agentName}
          />
        </div>
      </div>
    </div>
  );
};

export default AgentPortal;

