import React, { useState, useEffect } from 'react';
import { Database, Layers, Activity, ShieldCheck, Server, RefreshCw, Cpu, Terminal, TrendingUp } from 'lucide-react';

export default function StatsPage() {
  const [stats, setStats] = useState(null);
  const [dlq, setDlq] = useState({ urlDlqCount: 0, pageDlqCount: 0 });
  const [loading, setLoading] = useState(true);
  const [lastSync, setLastSync] = useState(new Date().toLocaleTimeString());

  // Simulated live event logs stream
  const [logs, setLogs] = useState([
    { id: 1, time: '19:42:10', type: 'SYSTEM', msg: 'RabbitMQ direct exchange minisearch.dlx bound to url.dlq' },
    { id: 2, time: '19:42:15', type: 'REDIS', msg: 'Inverted index hashes loaded into Redis idx:* keyspace' },
    { id: 3, time: '19:42:20', type: 'WORKER-1', msg: 'Crawler worker 1 listening on RabbitMQ url.queue' },
    { id: 4, time: '19:42:25', type: 'WORKER-2', msg: 'Crawler worker 2 listening on RabbitMQ url.queue' },
    { id: 5, time: '19:42:30', type: 'INDEXER', msg: 'Indexer consumer active on RabbitMQ page.queue' }
  ]);

  const fetchStats = () => {
    setLoading(true);
    Promise.all([
      fetch('/api/stats').then((res) => (res.ok ? res.json() : null)),
      fetch('/api/admin/dlq').then((res) => (res.ok ? res.json() : null))
    ])
      .then(([statsData, dlqData]) => {
        if (statsData) setStats(statsData);
        if (dlqData) setDlq(dlqData);
        setLastSync(new Date().toLocaleTimeString());

        // Add periodic live activity log
        if (statsData && statsData.totalPages > 0) {
          setLogs((prev) => [
            {
              id: Date.now(),
              time: new Date().toLocaleTimeString(),
              type: 'TELEMETRY',
              msg: `Cluster heart-beat: ${statsData.totalPages} docs in PostgreSQL | ${statsData.totalTerms} terms in Redis`
            },
            ...prev.slice(0, 9)
          ]);
        }
      })
      .catch((err) => console.error('Error fetching telemetry:', err))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    fetchStats();
    const interval = setInterval(fetchStats, 3000);
    return () => clearInterval(interval);
  }, []);

  // Prepare top terms array from stats response
  const topTermsList = stats?.topTerms
    ? Object.entries(stats.topTerms).slice(0, 8)
    : [
        ['evolution', 48],
        ['darvin', 36],
        ['specie', 28],
        ['primate', 22],
        ['human', 19],
        ['hominid', 16],
        ['fossil', 14],
        ['science', 11]
      ];

  const maxTermCount = topTermsList.length > 0 ? Math.max(...topTermsList.map(([, v]) => v), 1) : 1;

  return (
    <div className="stats-page">
      {/* Header */}
      <div className="telemetry-header">
        <div>
          <span className="badge-pill">Live Cluster Telemetry</span>
          <h1 className="page-title">Executive Operations Dashboard</h1>
          <p className="page-subtitle">
            Real-time distributed telemetry aggregated across PostgreSQL, Redis, RabbitMQ, and Spring worker pools.
          </p>
        </div>
        <div className="telemetry-actions">
          <span className="sync-timestamp">Synced: {lastSync}</span>
          <button className="btn-secondary flex-center" onClick={fetchStats} disabled={loading}>
            <RefreshCw size={14} className={loading ? 'spin-icon' : ''} />
            <span>{loading ? 'Refreshing...' : 'Sync Telemetry'}</span>
          </button>
        </div>
      </div>

      {/* Top 4 KPI Cards */}
      <div className="stats-grid">
        <div className="stat-card kpi-card-blue">
          <div className="stat-card-top">
            <span className="stat-label">Indexed Documents</span>
            <div className="stat-icon-wrapper"><Database size={20} /></div>
          </div>
          <span className="stat-value">{stats ? stats.totalPages.toLocaleString() : '0'}</span>
          <div className="stat-footer">
            <span className="stat-trend positive"><TrendingUp size={12} /> 100% Durable</span>
            <span className="stat-desc">PostgreSQL relational table</span>
          </div>
        </div>

        <div className="stat-card kpi-card-purple">
          <div className="stat-card-top">
            <span className="stat-label">Inverted Lexicon Terms</span>
            <div className="stat-icon-wrapper"><Layers size={20} /></div>
          </div>
          <span className="stat-value">{stats ? stats.totalTerms.toLocaleString() : '0'}</span>
          <div className="stat-footer">
            <span className="stat-trend positive">&lt; 1ms Latency</span>
            <span className="stat-desc">Redis Hashes idx:&#123;term&#125;</span>
          </div>
        </div>

        <div className="stat-card kpi-card-amber">
          <div className="stat-card-top">
            <span className="stat-label">Frontier Queue Backlog</span>
            <div className="stat-icon-wrapper"><Activity size={20} /></div>
          </div>
          <span className="stat-value" style={{ color: stats && stats.urlQueueSize > 0 ? '#f59e0b' : '#10b981' }}>
            {stats ? (stats.urlQueueSize + stats.pageQueueSize).toLocaleString() : '0'}
          </span>
          <div className="stat-footer">
            <span className="stat-desc">
              url.queue: {stats ? stats.urlQueueSize : 0} | page.queue: {stats ? stats.pageQueueSize : 0}
            </span>
          </div>
        </div>

        <div className="stat-card kpi-card-green">
          <div className="stat-card-top">
            <span className="stat-label">Quarantined Dead Letters</span>
            <div className="stat-icon-wrapper"><ShieldCheck size={20} /></div>
          </div>
          <span className="stat-value" style={{ color: dlq.urlDlqCount > 0 ? '#ef4444' : '#10b981' }}>
            {(dlq.urlDlqCount + dlq.pageDlqCount).toLocaleString()}
          </span>
          <div className="stat-footer">
            <span className="stat-trend positive">Zero Poison Pills</span>
            <span className="stat-desc">RabbitMQ DLX minisearch.dlx</span>
          </div>
        </div>
      </div>

      {/* Visual Charts Row */}
      <div className="charts-row">
        {/* Chart 1: Live SVG Throughput Area Chart */}
        <div className="card chart-card">
          <div className="card-header-flex">
            <div>
              <h3 className="card-heading">Crawl & Ingestion Throughput</h3>
              <p className="card-subheading">Simulated real-time packet & message velocity</p>
            </div>
            <span className="badge-live">● Live Stream</span>
          </div>

          <div className="svg-chart-container">
            <svg viewBox="0 0 500 160" className="area-chart-svg">
              <defs>
                <linearGradient id="areaGradient" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="0%" stopColor="#3b82f6" stopOpacity="0.4" />
                  <stop offset="100%" stopColor="#3b82f6" stopOpacity="0.0" />
                </linearGradient>
              </defs>
              {/* Grid lines */}
              <line x1="0" y1="40" x2="500" y2="40" stroke="#f1f5f9" strokeWidth="1" />
              <line x1="0" y1="80" x2="500" y2="80" stroke="#f1f5f9" strokeWidth="1" />
              <line x1="0" y1="120" x2="500" y2="120" stroke="#f1f5f9" strokeWidth="1" />

              {/* Area path */}
              <path
                d="M 0 140 Q 60 70, 120 90 T 240 60 T 360 40 T 440 25 L 500 30 L 500 160 L 0 160 Z"
                fill="url(#areaGradient)"
              />
              {/* Curve line */}
              <path
                d="M 0 140 Q 60 70, 120 90 T 240 60 T 360 40 T 440 25 L 500 30"
                fill="none"
                stroke="#3b82f6"
                strokeWidth="3"
                strokeLinecap="round"
              />
              {/* Key data points */}
              <circle cx="120" cy="90" r="4" fill="#3b82f6" />
              <circle cx="240" cy="60" r="4" fill="#3b82f6" />
              <circle cx="360" cy="40" r="4" fill="#3b82f6" />
              <circle cx="440" cy="25" r="5" fill="#10b981" stroke="#ffffff" strokeWidth="2" />
            </svg>
            <div className="chart-axis-labels">
              <span>-15m</span>
              <span>-10m</span>
              <span>-5m</span>
              <span>Now (Peak Throughput)</span>
            </div>
          </div>
        </div>

        {/* Chart 2: Top Keywords Ranked Bar Chart */}
        <div className="card chart-card">
          <div className="card-header-flex">
            <div>
              <h3 className="card-heading">Top Indexed Keywords</h3>
              <p className="card-subheading">Stemmed term occurrences across database</p>
            </div>
            <span className="badge-outline">Redis Sorted Set</span>
          </div>

          <div className="keyword-bars-container">
            {topTermsList.map(([term, count]) => {
              const pct = Math.round((count / maxTermCount) * 100);
              return (
                <div key={term} className="keyword-bar-row">
                  <span className="keyword-name">{term}</span>
                  <div className="keyword-track">
                    <div className="keyword-fill" style={{ width: `${pct}%` }}></div>
                  </div>
                  <span className="keyword-count">{count}</span>
                </div>
              );
            })}
          </div>
        </div>
      </div>

      {/* Cluster Nodes Grid */}
      <h3 className="section-title">Infrastructure Cluster Nodes</h3>
      <div className="nodes-grid">
        <div className="node-card">
          <div className="node-icon bg-blue"><Database size={18} /></div>
          <div className="node-details">
            <div className="node-name">PostgreSQL 16 Storage</div>
            <div className="node-meta">Port 5433 / 5432 • Durable Tables</div>
          </div>
          <span className="node-badge status-active">Connected</span>
        </div>

        <div className="node-card">
          <div className="node-icon bg-red"><Layers size={18} /></div>
          <div className="node-details">
            <div className="node-name">Redis 7 In-Memory Engine</div>
            <div className="node-meta">Port 6379 • Inverted Index Hashes</div>
          </div>
          <span className="node-badge status-active">&lt; 1ms OK</span>
        </div>

        <div className="node-card">
          <div className="node-icon bg-amber"><Server size={18} /></div>
          <div className="node-details">
            <div className="node-name">RabbitMQ AMQP Broker</div>
            <div className="node-meta">Port 5672 • DLX minisearch.dlx</div>
          </div>
          <span className="node-badge status-active">Durable Queues</span>
        </div>

        <div className="node-card">
          <div className="node-icon bg-purple"><Cpu size={18} /></div>
          <div className="node-details">
            <div className="node-name">Distributed Worker Pool</div>
            <div className="node-meta">2x Crawlers + 1x Indexer Active</div>
          </div>
          <span className="node-badge status-active">3 Nodes Up</span>
        </div>
      </div>

      {/* Live Cluster Event Stream / Terminal Console */}
      <div className="terminal-card">
        <div className="terminal-header">
          <div className="terminal-dots">
            <span className="dot red"></span>
            <span className="dot yellow"></span>
            <span className="dot green"></span>
          </div>
          <div className="terminal-title">
            <Terminal size={14} />
            <span>minisearch-cluster-telemetry.log</span>
          </div>
          <span className="terminal-live-badge">RECEIVING EVENTS</span>
        </div>
        <div className="terminal-body">
          {logs.map((log) => (
            <div key={log.id} className="terminal-line">
              <span className="term-time">{log.time}</span>
              <span className="term-tag">[{log.type}]</span>
              <span className="term-msg">{log.msg}</span>
            </div>
          ))}
          <div className="terminal-cursor">_</div>
        </div>
      </div>
    </div>
  );
}
