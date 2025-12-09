import { useState } from 'react';
import Home from './components/Home';
import CustomerView from './components/CustomerView';
import AgentLogin from './components/AgentLogin';
import AgentPortal from './components/AgentPortal';
import './App.css';

function App() {
  const [view, setView] = useState('home'); // 'home', 'customer', 'agent-login', 'agent-portal'
  const [agentName, setAgentName] = useState('');

  const handleSelectRole = (role) => {
    if (role === 'customer') {
      setView('customer');
    } else if (role === 'agent') {
      setView('agent-login');
    }
  };

  const handleAgentLogin = (name) => {
    setAgentName(name);
    setView('agent-portal');
  };

  const handleLogout = () => {
    setView('home');
    setAgentName('');
  };

  const handleBack = () => {
    setView('home');
  };

  return (
    <div className="app">
      {view === 'home' && <Home onSelectRole={handleSelectRole} />}
      {view === 'customer' && <CustomerView onBack={handleBack} />}
      {view === 'agent-login' && <AgentLogin onLogin={handleAgentLogin} />}
      {view === 'agent-portal' && <AgentPortal agentName={agentName} onLogout={handleLogout} />}
    </div>
  );
}

export default App;
