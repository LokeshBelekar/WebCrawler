import React from 'react';
import { Search, Compass, BarChart3, Network, Activity } from 'lucide-react';

export default function Navbar({ activeTab, setActiveTab }) {
  return (
    <nav className="navbar">
      <div className="nav-brand-container">
        <div className="nav-logo-mark">
          <Activity size={20} className="pulse-icon" />
        </div>
        <div className="nav-brand">
          <span className="brand-name">MiniSearch</span>
          <span className="brand-badge">Distributed v2.4</span>
        </div>
        <div className="cluster-status-pill">
          <span className="status-dot-pulse"></span>
          <span>Cluster Active</span>
        </div>
      </div>

      <div className="nav-links">
        <button
          className={`nav-btn ${activeTab === 'search' ? 'active' : ''}`}
          onClick={() => setActiveTab('search')}
        >
          <Search size={16} />
          <span>BM25 Search</span>
        </button>
        <button
          className={`nav-btn ${activeTab === 'jobs' ? 'active' : ''}`}
          onClick={() => setActiveTab('jobs')}
        >
          <Compass size={16} />
          <span>Crawler Operations</span>
        </button>
        <button
          className={`nav-btn ${activeTab === 'stats' ? 'active' : ''}`}
          onClick={() => setActiveTab('stats')}
        >
          <BarChart3 size={16} />
          <span>Analytics & Telemetry</span>
        </button>
        <button
          className={`nav-btn ${activeTab === 'architecture' ? 'active' : ''}`}
          onClick={() => setActiveTab('architecture')}
        >
          <Network size={16} />
          <span>System Topology</span>
        </button>
      </div>
    </nav>
  );
}
