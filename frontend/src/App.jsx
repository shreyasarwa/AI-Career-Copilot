import { useState } from 'react';
import { BrowserRouter, Routes, Route, NavLink, useNavigate } from 'react-router-dom';
import ScannerPage from './pages/ScannerPage';
import JobsPage from './pages/JobsPage';
import TrackerPage from './pages/TrackerPage';
import './App.css';

function Sidebar() {
  return (
    <aside className="sidebar">
      <div className="sidebar-brand">
        <h2><span>◆</span> Copilot</h2>
        <p>Career Intelligence</p>
      </div>
      <nav className="sidebar-nav">
        <NavLink to="/" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`} end>
          <span className="nav-icon">⊕</span>
          Scanner
        </NavLink>
        <NavLink to="/jobs" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
          <span className="nav-icon">◎</span>
          Jobs
        </NavLink>
        <NavLink to="/tracker" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
          <span className="nav-icon">▦</span>
          Tracker
        </NavLink>
      </nav>
      <div style={{ padding: '0 var(--space-4)', marginTop: 'auto' }}>
        <div className="nav-link" style={{ opacity: 0.5, cursor: 'default' }}>
          <span className="nav-icon">⚙</span>
          Settings
        </div>
      </div>
    </aside>
  );
}

function App() {
  return (
    <BrowserRouter>
      <div className="app-shell">
        <Sidebar />
        <main className="main-content">
          <Routes>
            <Route path="/" element={<ScannerPage />} />
            <Route path="/jobs" element={<JobsPage />} />
            <Route path="/tracker" element={<TrackerPage />} />
          </Routes>
        </main>
      </div>
    </BrowserRouter>
  );
}

export default App;
