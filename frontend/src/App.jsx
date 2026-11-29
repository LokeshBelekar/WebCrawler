import React, { useState } from 'react';
import Navbar from './components/Navbar.jsx';
import SearchPage from './pages/SearchPage.jsx';
import CrawlJobsPage from './pages/CrawlJobsPage.jsx';
import StatsPage from './pages/StatsPage.jsx';
import ArchitecturePage from './pages/ArchitecturePage.jsx';
import './App.css';

export default function App() {
  const [activeTab, setActiveTab] = useState('search');

  return (
    <div className="app-container">
      <Navbar activeTab={activeTab} setActiveTab={setActiveTab} />
      <main className="main-content">
        {activeTab === 'search' && <SearchPage />}
        {activeTab === 'jobs' && <CrawlJobsPage />}
        {activeTab === 'stats' && <StatsPage />}
        {activeTab === 'architecture' && <ArchitecturePage />}
      </main>
    </div>
  );
}
