# MiniSearch

A distributed web crawler and full-text search engine built from scratch in Java 17 and Spring Boot 3 without external search libraries (no Lucene, Solr, or Elasticsearch).

---

## 1. System Architecture

```text
[ Seed URL ]
     │
     ▼
[ RabbitMQ url.queue ] ◄── (Child links pushed back up to maxDepth)
     │
     ▼
[ Crawler Worker ]
  ├── 1. Robots.txt evaluation (cached in Redis, 1h TTL)
  ├── 2. Politeness rate limiting (2-second domain lock in Redis)
  ├── 3. Visited deduplication (Redis SADD visited:{jobId})
  ├── 4. Crawler trap guards (URL length < 500, <= 3 query params, 50-page domain cap)
  └── 5. HTML parsing & link extraction (Jsoup)
     │
     ├──► Save page metadata to [ PostgreSQL pages ]
     └──► Publish raw text to [ RabbitMQ page.queue ]
               │
               ▼
         [ Indexer Worker ]
           ├── 1. Tokenization & alphanumeric filtering
           ├── 2. Stop words removal (custom set)
           ├── 3. Morphological Stemming (plain Java suffix rules)
           └── 4. Inverted index update in [ Redis idx:{term} ]
                     │
                     ▼
         [ Search Engine & React UI ]
           ├── Autocomplete suggestions via Redis Sorted Sets (terms:autocomplete)
           ├── BM25 probabilistic relevance scoring (plain Java)
           ├── Snippet extraction around matched terms
           ├── Redis query result caching (5-minute TTL)
           └── Real-time observability (Prometheus Actuator & DLQ admin)
```

---

## 2. Key Technical Decisions

* **Custom Inverted Index in Redis:** Stored as Redis hashes under key `idx:{term}` mapping `pageId -> term frequency`. Document lengths are tracked in `doclen:{pageId}`, enabling sub-millisecond term posting lookups without an external search engine daemon.
* **Handwritten BM25 Scoring:** Implemented directly in Java using the probabilistic BM25 formula ($k_1=1.2$, $b=0.75$) with inverse document frequency computed from document collection statistics (`stats:docCount`, `stats:totalLength`).
* **Decoupled Asynchronous Workers:** Message queues (`url.queue`, `page.queue`) allow independent horizontal scaling of crawler and indexer workers using Spring profiles (`crawler`, `indexer`).
* **Production Reliability & Dead-Letter Routing:** RabbitMQ retry interceptors apply 3 attempts with exponential backoff (`1000ms`, `2.0` multiplier). Terminal failures are routed via `minisearch.dlx` to `url.dlq` and `page.dlq`.
* **Crawler Trap Defenses:** Prevents crawler loops and infinite parameters by rejecting URLs over 500 characters, pruning URLs with $>3$ query parameters, and enforcing a 50-page limit per domain per crawl job.

---

## 3. Technology Stack

* **Backend:** Java 17, Spring Boot 3.3.5, Spring Data JPA, Spring AMQP, Spring Data Redis, Jsoup
* **Databases & Messaging:** PostgreSQL 16, Redis 7, RabbitMQ 3
* **Metrics:** Micrometer, Prometheus Actuator
* **Frontend:** React 18, Vite 5, plain responsive CSS

---

## 4. Getting Started

### Prerequisites
* Java 17+
* Maven 3.9+
* Docker & Docker Compose
* Node.js 18+

### Step 1: Start Infrastructure Containers
```powershell
docker-compose up -d
```
Starts:
* PostgreSQL on `localhost:5433`
* Redis on `localhost:6379`
* RabbitMQ on `localhost:5672` (Management UI at `http://localhost:15672`)

### Step 2: Run the Spring Boot Application
```powershell
mvn spring-boot:run -Dspring-boot.run.profiles=crawler,indexer
```
Runs the REST API, crawler worker, and indexer worker on `http://localhost:8080`.

### Step 3: Run the React UI
```powershell
cd frontend
npm install
npm run dev
```
Open `http://localhost:5173` in your browser.

---

## 5. REST API Reference

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/crawl-jobs` | Submits a new crawl job (`seedUrl`, `maxDepth`, `maxPages`) |
| `GET` | `/api/crawl-jobs` | Lists all crawl jobs and their real-time progress |
| `GET` | `/api/search?q=&page=&size=` | Executes a BM25 ranked keyword search |
| `GET` | `/api/suggest?prefix=` | Returns autocomplete suggestions based on term frequency |
| `GET` | `/api/stats` | Returns total indexed pages, indexed terms, and queue sizes |
| `GET` | `/api/admin/dlq` | Returns current dead-letter queue counts (`url.dlq`, `page.dlq`) |
| `GET` | `/actuator/prometheus` | Exposes Prometheus metrics including `minisearch.*` counters |
| `GET` | `/api/health` | Service health status |

---

## 6. Multi-Worker Docker Deployment

To launch the complete distributed stack with multiple independent crawler and indexer workers:
```powershell
docker-compose -f docker-compose.prod.yml up -d --build
```
This boots:
* 1 API instance (`minisearch-api`)
* 2 independent crawler workers (`minisearch-crawler-1`, `minisearch-crawler-2`)
* 1 indexer worker (`minisearch-indexer-1`)
* PostgreSQL, Redis, and RabbitMQ
