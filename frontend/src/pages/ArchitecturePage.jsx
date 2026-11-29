import React from 'react';
import { Database, Server, Cpu, Globe, Search, ShieldCheck, Zap, Layers, RefreshCw, BarChart2 } from 'lucide-react';

export default function ArchitecturePage() {
  const layers = [
    {
      step: '01',
      title: 'Frontier & Ingestion',
      icon: <Globe className="text-blue-500" size={24} />,
      color: '#3b82f6',
      badge: 'RabbitMQ AMQP',
      items: [
        'Durable url.queue holding unvisited URLs',
        'DirectExchange minisearch.dlx with dead-letter routing to url.dlq',
        'Automatic 3-attempt exponential backoff retry interceptors'
      ]
    },
    {
      step: '02',
      title: 'Crawler & Safety Guards',
      icon: <ShieldCheck className="text-emerald-500" size={24} />,
      color: '#10b981',
      badge: 'Jsoup + Redis',
      items: [
        'Atomic Redis SADD visited:{jobId} URL deduplication',
        'Robots.txt parser with 1-hour Redis cached rules',
        'Domain politeness guard enforcing 2.0s delay between hits',
        'CrawlerTrapGuard: max 500 chars, <= 3 query params, 50 pages/domain'
      ]
    },
    {
      step: '03',
      title: 'Storage & Document Queue',
      icon: <Database className="text-purple-500" size={24} />,
      color: '#8b5cf6',
      badge: 'PostgreSQL 16',
      items: [
        'Relational pages table storing title, URL, preview, and word count',
        'Crawled body text streamed into RabbitMQ page.queue',
        'Decoupled architecture allowing independent worker scaling'
      ]
    },
    {
      step: '04',
      title: 'Inverted Indexer',
      icon: <Layers className="text-amber-500" size={24} />,
      color: '#f59e0b',
      badge: 'Plain Java (No Lucene)',
      items: [
        'Custom Tokenizer with alphanumeric regex filtering',
        'StopWords removal eliminating 30+ grammatical noise words',
        'Morphological Stemmer reducing suffixes to common word stems',
        'Redis Hashes idx:{term} mapping pageId -> term frequency'
      ]
    },
    {
      step: '05',
      title: 'BM25 Relevance Ranking',
      icon: <Cpu className="text-indigo-500" size={24} />,
      color: '#6366f1',
      badge: 'Information Retrieval',
      items: [
        'Probabilistic Okapi BM25 formula: k1 = 1.2, b = 0.75',
        'Corpus stats tracked via stats:docCount and stats:totalLength',
        'Contextual SnippetBuilder generating 150-char keyword windows',
        'Redis QueryCache with 5-minute TTL & automatic invalidation'
      ]
    },
    {
      step: '06',
      title: 'Telemetry & Search UI',
      icon: <BarChart2 className="text-cyan-500" size={24} />,
      color: '#06b6d4',
      badge: 'React 18 + Prometheus',
      items: [
        'Sub-millisecond autocomplete suggestions via Redis Sorted Sets',
        'Micrometer custom application metrics exposed on /actuator/prometheus',
        'Administrative dead-letter inspection endpoint at /api/admin/dlq'
      ]
    }
  ];

  return (
    <div className="architecture-page">
      <div className="section-header">
        <div>
          <span className="badge-pill">System Topology & Pipeline</span>
          <h1 className="page-title">Distributed Architecture Flow</h1>
          <p className="page-subtitle">
            End-to-end data lifecycle from seed discovery to probabilistic BM25 search ranking.
          </p>
        </div>
      </div>

      {/* Mathematical Model Card */}
      <div className="card math-card">
        <div className="math-header">
          <div className="math-badge">Information Retrieval Mathematical Formula</div>
          <h3 className="math-title">Okapi BM25 Relevance Scoring (Implemented from Scratch)</h3>
        </div>
        <div className="formula-display">
          <code>
            Score(D, Q) = ∑ [ IDF(qᵢ) · (TF(qᵢ, D) · (k₁ + 1)) / (TF(qᵢ, D) + k₁ · (1 - b + b · (|D| / avgDL))) ]
          </code>
        </div>
        <div className="math-params-grid">
          <div className="param-item">
            <strong>k₁ = 1.2</strong>
            <span>Term frequency saturation constant</span>
          </div>
          <div className="param-item">
            <strong>b = 0.75</strong>
            <span>Document length normalization degree</span>
          </div>
          <div className="param-item">
            <strong>IDF = ln(1 + (N - n + 0.5) / (n + 0.5))</strong>
            <span>Inverse document frequency weighting</span>
          </div>
          <div className="param-item">
            <strong>avgDL = totalWords / totalDocs</strong>
            <span>Dynamic average collection document length</span>
          </div>
        </div>
      </div>

      {/* Pipeline Grid */}
      <div className="pipeline-grid">
        {layers.map((layer) => (
          <div key={layer.step} className="pipeline-card" style={{ borderTop: `4px solid ${layer.color}` }}>
            <div className="pipeline-card-header">
              <span className="pipeline-step-badge">{layer.step}</span>
              <span className="pipeline-tech-tag">{layer.badge}</span>
            </div>
            <div className="pipeline-card-title-group">
              <div className="pipeline-icon">{layer.icon}</div>
              <h3 className="pipeline-card-title">{layer.title}</h3>
            </div>
            <ul className="pipeline-feature-list">
              {layer.items.map((item, i) => (
                <li key={i}>{item}</li>
              ))}
            </ul>
          </div>
        ))}
      </div>
    </div>
  );
}
