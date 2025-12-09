import { useState } from 'react';
import './Home.css';

const Home = ({ onSelectRole }) => {
  return (
    <div className="home-container">
      <div className="home-content">
        <div className="home-header">
          <h1>Branch Messaging System</h1>
          <p>Welcome! Please select your role</p>
        </div>
        
        <div className="role-selection">
          <button 
            className="role-button agent-button"
            onClick={() => onSelectRole('agent')}
          >
            <div className="role-icon">👤</div>
            <h2>Agent</h2>
            <p>Respond to customer messages</p>
          </button>
          
          <button 
            className="role-button customer-button"
            onClick={() => onSelectRole('customer')}
          >
            <div className="role-icon">💬</div>
            <h2>Customer</h2>
            <p>Send messages and get support</p>
          </button>
        </div>
      </div>
    </div>
  );
};

export default Home;

