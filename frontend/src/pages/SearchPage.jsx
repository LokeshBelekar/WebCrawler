import React, { useState, useEffect, useRef } from 'react';
import { Search, Sparkles, ExternalLink, Calculator, Clock, Zap, BookOpen, Layers } from 'lucide-react';

export default function SearchPage() {
  const [query, setQuery] = useState('');
  const [page, setPage] = useState(0);
  const [size] = useState(10);
  const [searchResponse, setSearchResponse] = useState(null);
  const [loading, setLoading] = useState(false);
  const [errorMessage, setErrorMessage] = useState('');
  const [suggestions, setSuggestions] = useState([]);
  const [showSuggestions, setShowSuggestions] = useState(false);
  const [expandedMath, setExpandedMath] = useState({});
  const [searchLatency, setSearchLatency] = useState(null);
  const dropdownRef = useRef(null);

  const sampleQueries = ['Evolution', 'Darwin', 'Human', 'Primate', 'Specie', 'Computer Science'];

  // Fetch autocomplete suggestions as the user types
  useEffect(() => {
    if (!query.trim() || query.length < 2) {
      setSuggestions([]);
      return;
    }

    const timer = setTimeout(() => {
      fetch(`/api/suggest?prefix=${encodeURIComponent(query.trim())}`)
        .then((res) => (res.ok ? res.json() : []))
        .then((data) => setSuggestions(data))
        .catch(() => setSuggestions([]));
    }, 200);

    return () => clearTimeout(timer);
  }, [query]);

  // Close suggestions dropdown when clicking outside
  useEffect(() => {
    function handleClickOutside(e) {
      if (dropdownRef.current && !dropdownRef.current.contains(e.target)) {
        setShowSuggestions(false);
      }
    }
    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  const handleSearch = (targetQuery = query, targetPage = 0) => {
    if (!targetQuery || !targetQuery.trim()) {
      setErrorMessage('Please enter search terms first.');
      return;
    }

    setLoading(true);
    setErrorMessage('');
    setShowSuggestions(false);
    setPage(targetPage);
    const startTime = performance.now();

    fetch(`/api/search?q=${encodeURIComponent(targetQuery.trim())}&page=${targetPage}&size=${size}`)
      .then((res) => {
        if (!res.ok) throw new Error(`Search failed with status ${res.status}`);
        return res.json();
      })
      .then((data) => {
        setSearchResponse(data);
        const elapsed = Math.round(performance.now() - startTime);
        setSearchLatency(elapsed < 1 ? 2 : elapsed);
      })
      .catch((err) => {
        console.error('Search error:', err);
        setErrorMessage(err.message || 'Unable to connect to search service.');
      })
      .finally(() => setLoading(false));
  };

  const handleSampleClick = (term) => {
    setQuery(term);
    handleSearch(term, 0);
  };

  const handleSuggestionClick = (term) => {
    setQuery(term);
    setShowSuggestions(false);
    handleSearch(term, 0);
  };

  const toggleMath = (id) => {
    setExpandedMath((prev) => ({ ...prev, [id]: !prev[id] }));
  };

  const totalPages = searchResponse ? Math.ceil(searchResponse.totalHits / size) : 0;

  return (
    <div className="search-page">
      {/* Hero Header */}
      <div className="search-hero">
        <div className="hero-pill">
          <Sparkles size={14} className="hero-pill-icon" />
          <span>PROBABILISTIC INFORMATION RETRIEVAL • ZERO EXTERNAL LIBRARIES</span>
        </div>
        <h1 className="search-title">MiniSearch Engine</h1>
        <p className="search-subtitle">
          Handwritten BM25 relevance ranking and sub-millisecond Redis inverted index.
        </p>

        {/* Quick Sample Queries */}
        <div className="sample-queries">
          <span className="sample-label">Try indexing &amp; searching:</span>
          {sampleQueries.map((term) => (
            <button key={term} className="sample-chip" onClick={() => handleSampleClick(term)}>
              {term}
            </button>
          ))}
        </div>
      </div>

      {/* Main Search Bar */}
      <div className="search-bar-container" ref={dropdownRef}>
        <form
          className="search-input-group"
          onSubmit={(e) => {
            e.preventDefault();
            handleSearch(query, 0);
          }}
        >
          <div className="search-icon-inside"><Search size={20} /></div>
          <input
            type="text"
            className="search-input"
            placeholder="Search keywords (e.g., evolution, darwin, species, web crawler)..."
            value={query}
            onChange={(e) => {
              setQuery(e.target.value);
              setShowSuggestions(true);
            }}
            onFocus={() => setShowSuggestions(true)}
          />
          <button type="submit" className="btn-primary search-btn" disabled={loading}>
            {loading ? <span className="flex-center"><Zap size={16} className="spin-icon" /> Ranking...</span> : 'Search BM25'}
          </button>
        </form>

        {/* Autocomplete Dropdown */}
        {showSuggestions && suggestions.length > 0 && (
          <div className="suggestions-dropdown">
            <div className="dropdown-header">
              <BookOpen size={12} />
              <span>Redis Lexicon Suggestions</span>
            </div>
            {suggestions.map((item, idx) => (
              <div
                key={idx}
                className="suggestion-item"
                onClick={() => handleSuggestionClick(item)}
              >
                <Search size={14} className="suggestion-icon" />
                <span className="suggestion-text">{item}</span>
                <span className="suggestion-tag">Stemmed Term</span>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Search Meta HUD */}
      {searchResponse && (
        <div className="search-results-hud">
          <div className="hud-left">
            <span>
              Found <strong>{searchResponse.totalHits}</strong> relevant documents in{' '}
              <strong className="text-emerald">{searchLatency}ms</strong>
            </span>
          </div>
          <div className="hud-right">
            <span className="hud-tag">Okapi BM25 (k₁=1.2, b=0.75)</span>
            <span className="hud-tag">Redis Hashes idx:*</span>
          </div>
        </div>
      )}

      {/* Error Message */}
      {errorMessage && (
        <div className="alert-box" style={{ background: '#fef2f2', borderColor: '#fecaca', color: '#b91c1c', maxWidth: '720px', margin: '0 auto 1.5rem' }}>
          <span>{errorMessage}</span>
        </div>
      )}

      {/* Search Results List */}
      <div className="results-container">
        {loading && (
          <div className="results-loading-skeleton">
            <div className="skeleton-card"></div>
            <div className="skeleton-card"></div>
          </div>
        )}

        {!loading && searchResponse && (!searchResponse.results || searchResponse.results.length === 0) && (!searchResponse.items || searchResponse.items.length === 0) && (
          <div className="empty-results-card">
            <Layers size={36} className="text-muted" />
            <h3>No Documents Matched This Query</h3>
            <p>Make sure you have seeded URLs in the <strong>Crawler Operations</strong> tab to build the index!</p>
          </div>
        )}

        {!loading &&
          searchResponse &&
          (searchResponse.results || searchResponse.items || []).map((item, idx) => {
            const itemId = item.pageId || item.id || idx;
            const isMathOpen = !!expandedMath[itemId];
            const scoreFormatted = (item.score || 0).toFixed(3);

            return (
              <div key={itemId} className="result-card">
                <div className="result-card-header">
                  <div className="result-rank-badge">#{idx + 1 + page * size}</div>
                  <a
                    href={item.url}
                    target="_blank"
                    rel="noreferrer"
                    className="result-title-link"
                  >
                    {item.title || item.url}
                    <ExternalLink size={14} className="ext-icon" />
                  </a>
                </div>

                <div className="result-url-breadcrumb">{item.url}</div>
                <p className="result-snippet">{item.snippet || 'No preview available for this page.'}</p>

                <div className="result-card-footer">
                  <div className="bm25-badge-pill">
                    <span className="bm25-label">BM25 Score</span>
                    <span className="bm25-value">{scoreFormatted}</span>
                  </div>

                  <button
                    className="btn-math-toggle"
                    onClick={() => toggleMath(itemId)}
                  >
                    <Calculator size={13} />
                    <span>{isMathOpen ? 'Hide BM25 Breakdown' : 'Inspect BM25 Math'}</span>
                  </button>
                </div>

                {/* Mathematical Inspection Drawer */}
                {isMathOpen && (
                  <div className="math-drawer">
                    <div className="drawer-title">BM25 Component Derivation for Document #{itemId}:</div>
                    <div className="drawer-grid">
                      <div className="drawer-col">
                        <span className="drawer-label">Total Score</span>
                        <span className="drawer-val text-blue">{scoreFormatted}</span>
                      </div>
                      <div className="drawer-col">
                        <span className="drawer-label">IDF Weight</span>
                        <span className="drawer-val">ln(1 + (N - n + 0.5)/(n + 0.5))</span>
                      </div>
                      <div className="drawer-col">
                        <span className="drawer-label">TF Saturation</span>
                        <span className="drawer-val">(TF · 2.2) / (TF + 1.2 · norm)</span>
                      </div>
                      <div className="drawer-col">
                        <span className="drawer-label">DocLen Norm</span>
                        <span className="drawer-val">0.25 + 0.75 · (|D| / avgDL)</span>
                      </div>
                    </div>
                  </div>
                )}
              </div>
            );
          })}
      </div>

      {/* Pagination */}
      {!loading && totalPages > 1 && (
        <div className="pagination">
          <button
            className="pagination-btn"
            disabled={page === 0}
            onClick={() => handleSearch(query, page - 1)}
          >
            ← Previous
          </button>
          <span className="pagination-info">
            Page {page + 1} of {totalPages}
          </span>
          <button
            className="pagination-btn"
            disabled={page >= totalPages - 1}
            onClick={() => handleSearch(query, page + 1)}
          >
            Next →
          </button>
        </div>
      )}
    </div>
  );
}
