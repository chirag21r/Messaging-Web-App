import { useState } from 'react';
import './AgentLogin.css';

const AgentLogin = ({ onLogin }) => {
  const [agentName, setAgentName] = useState('');

  const handleSubmit = (e) => {
    e.preventDefault();
    if (agentName.trim()) {
      onLogin(agentName.trim());
    }
  };

  return (
    <div className="agent-login-container">
      <div className="agent-login-content">
        <div className="login-header">
          <h1>Agent Portal</h1>
          <p>Enter your name to continue</p>
        </div>
        <form onSubmit={handleSubmit} className="agent-login-form">
          <input
            type="text"
            placeholder="Enter your name"
            value={agentName}
            onChange={(e) => setAgentName(e.target.value)}
            required
            className="agent-name-input"
          />
          <button type="submit" className="agent-login-button">
            Login
          </button>
        </form>
      </div>
    </div>
  );
};

export default AgentLogin;

