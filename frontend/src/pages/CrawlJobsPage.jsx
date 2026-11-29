import React, { useState, useEffect } from 'react';
import { Compass, Play, RefreshCw, CheckCircle2, Clock, AlertTriangle, Layers, Globe } from 'lucide-react';

export default function CrawlJobsPage() {
  const [jobs, setJobs] = useState([]);
  const [seedUrl, setSeedUrl] = useState('https://quotes.toscrape.com/');
  const [maxDepth, setMaxDepth] = useState(2);
  const [maxPages, setMaxPages] = useState(15);
  const [submitting, setSubmitting] = useState(false);
  const [message, setMessage] = useState('');

  const presets = [
    { name: 'Quotes Sandbox (Fast & Safe)', url: 'https://quotes.toscrape.com/', depth: 2, pages: 15 },
    { name: 'Wikipedia Evolution (Deep)', url: 'https://en.wikipedia.org/wiki/Human_evolution', depth: 2, pages: 20 },
    { name: 'Books to Scrape Sandbox', url: 'https://books.toscrape.com/', depth: 1, pages: 10 }
  ];

  const fetchJobs = () => {
    fetch('/api/crawl-jobs')
      .then((res) => (res.ok ? res.json() : []))
      .then((data) => setJobs(data))
      .catch((err) => console.error('Error fetching jobs:', err));
  };

  useEffect(() => {
    fetchJobs();
    const interval = setInterval(fetchJobs, 3000);
    return () => clearInterval(interval);
  }, []);

  const handleApplyPreset = (preset) => {
    setSeedUrl(preset.url);
    setMaxDepth(preset.depth);
    setMaxPages(preset.pages);
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    if (!seedUrl.trim()) return;

    setSubmitting(true);
    setMessage('');

    fetch('/api/crawl-jobs', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        seedUrl: seedUrl.trim(),
        maxDepth: Number(maxDepth),
        maxPages: Number(maxPages)
      })
    })
      .then((res) => {
        if (!res.ok) throw new Error('Failed to create crawl job');
        return res.json();
      })
      .then((newJob) => {
        setMessage(`Crawl Job #${newJob.id} dispatched to RabbitMQ frontier queue!`);
        fetchJobs();
      })
      .catch((err) => setMessage(`Error: ${err.message}`))
      .finally(() => setSubmitting(false));
  };

  return (
    <div className="crawl-jobs-page">
      <div className="section-header">
        <div>
          <span className="badge-pill">Distributed Crawler Operations</span>
          <h1 className="page-title">Crawl Frontier Controller</h1>
          <p className="page-subtitle">
            Submit seed URLs to RabbitMQ frontier queue. Workers enforce deduplication, robots.txt, and politeness delays.
          </p>
        </div>
      </div>

      {/* Preset Quick Fill Buttons */}
      <div className="presets-bar">
        <span className="presets-label">Quick Seed Templates:</span>
        {presets.map((preset) => (
          <button
            key={preset.name}
            type="button"
            className="preset-chip"
            onClick={() => handleApplyPreset(preset)}
          >
            <Globe size={13} />
            <span>{preset.name}</span>
          </button>
        ))}
      </div>

      {/* Crawl Submission Card */}
      <div className="card crawl-form-card">
        <h2 className="card-title flex-center gap-2">
          <Play size={18} className="text-blue" />
          <span>Dispatch New Crawl Job</span>
        </h2>

        {message && (
          <div className="alert-box">
            <span>{message}</span>
          </div>
        )}

        <form onSubmit={handleSubmit} className="form-grid">
          <div className="form-group span-2">
            <label className="form-label">Seed URL (Starting Web Page)</label>
            <input
              type="url"
              required
              className="form-input"
              value={seedUrl}
              onChange={(e) => setSeedUrl(e.target.value)}
              placeholder="https://example.com"
            />
          </div>

          <div className="form-group">
            <label className="form-label">Max Traversal Depth</label>
            <input
              type="number"
              min="0"
              max="5"
              className="form-input"
              value={maxDepth}
              onChange={(e) => setMaxDepth(e.target.value)}
            />
          </div>

          <div className="form-group">
            <label className="form-label">Max Pages Cap</label>
            <input
              type="number"
              min="1"
              max="200"
              className="form-input"
              value={maxPages}
              onChange={(e) => setMaxPages(e.target.value)}
            />
          </div>

          <div className="form-group span-2">
            <button type="submit" className="btn-primary flex-center gap-2" disabled={submitting}>
              {submitting ? <RefreshCw size={16} className="spin-icon" /> : <Play size={16} />}
              <span>{submitting ? 'Dispatching...' : 'Start Distributed Crawl'}</span>
            </button>
          </div>
        </form>
      </div>

      {/* Live Crawl Jobs Monitor */}
      <div className="jobs-list-section">
        <div className="jobs-header-flex">
          <div>
            <h3 className="card-heading">Active &amp; Completed Crawl Jobs</h3>
            <p className="card-subheading">Live polling status directly from PostgreSQL crawl_jobs</p>
          </div>
          <span className="badge-live">● Polling (3s)</span>
        </div>

        {jobs.length === 0 ? (
          <div className="card text-center p-8">
            <Layers size={36} className="text-muted" />
            <p className="text-muted mt-2">No crawl jobs initiated yet. Submit a seed URL above!</p>
          </div>
        ) : (
          <div className="jobs-cards-grid">
            {jobs.map((job) => {
              const progressPct = job.maxPages > 0 ? Math.min(100, Math.round((job.pagesCrawled / job.maxPages) * 100)) : 0;
              const isDone = job.status === 'COMPLETED';

              return (
                <div key={job.id} className="job-card">
                  <div className="job-card-top">
                    <div className="job-id-group">
                      <span className="job-id-tag">Job #{job.id}</span>
                      <span className={`status-badge-modern ${job.status?.toLowerCase()}`}>
                        {isDone ? <CheckCircle2 size={12} /> : <Clock size={12} className="spin-icon" />}
                        <span>{job.status}</span>
                      </span>
                    </div>
                    <span className="job-depth-badge">Depth: {job.maxDepth}</span>
                  </div>

                  <a href={job.seedUrl} target="_blank" rel="noreferrer" className="job-seed-url">
                    {job.seedUrl}
                  </a>

                  {/* Visual Progress Bar */}
                  <div className="progress-container">
                    <div className="progress-labels">
                      <span>Pages Crawled</span>
                      <span className="progress-stats">
                        <strong>{job.pagesCrawled}</strong> / {job.maxPages} ({progressPct}%)
                      </span>
                    </div>
                    <div className="progress-track">
                      <div
                        className={`progress-fill ${isDone ? 'done' : 'running'}`}
                        style={{ width: `${progressPct}%` }}
                      ></div>
                    </div>
                  </div>

                  <div className="job-meta-footer">
                    <span>Target: {job.maxPages} pages max</span>
                    <span>Safe deduplication active</span>
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </div>
    </div>
  );
}
