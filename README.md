# Parallel Web Crawler

## Overview
The **Parallel Web Crawler** is a Java-based application that crawls websites, counts popular words, and records profiling data. It demonstrates parallel programming, functional Java, and JSON handling.

---

## Project Structure
```
parallel-web-crawler/
├── pom.xml
├── README.md
├── src/
│   ├── main/
│   │   ├── java/com/udacity/webcrawler/
│   │   │   ├── json/ (ConfigurationLoader, CrawlResultWriter)
│   │   │   ├── parser/ (PageParser, Factory, Impl)
│   │   │   ├── profiler/ (ProfilerImpl, Interceptor, State)
│   │   │   ├── main/WebCrawlerMain.java
│   │   │   ├── ParallelWebCrawler.java
│   │   │   ├── SequentialWebCrawler.java
│   │   │   └── WordCounts.java
│   └── config/sample_config.json
└── target/ (build output)
```

---

## Requirements
- Java JDK 17+
- Maven 3.6.3+
- IntelliJ IDEA or any IDE with Maven support

Check setup:
```bash
java -version
mvn -version
```

---

## Run Instructions
### 1️⃣ Build the Project
```bash
mvn package
```

### 2️⃣ Run Sequential Crawler
```bash
java -cp target/udacity-webcrawler-1.0.jar \
  com.udacity.webcrawler.main.WebCrawlerMain \
  src/main/config/sample_config_sequential.json
```

### 3️⃣ Run Parallel Crawler
```bash
java -cp target/udacity-webcrawler-1.0.jar \
  com.udacity.webcrawler.main.WebCrawlerMain \
  src/main/config/sample_config.json
```

---

## Key Components
- **ConfigurationLoader:** Reads JSON config
- **CrawlResultWriter:** Writes output JSON
- **ParallelWebCrawler:** Multi-threaded crawler using ForkJoinPool
- **WordCounts:** Functional sorting using Streams
- **Profiler:** Measures method execution time via dynamic proxy

---

## Technologies
| Tool | Purpose |
|------|----------|
| Java | Core logic |
| Maven | Build system |
| Jsoup | HTML parsing |
| Jackson | JSON handling |
| Guice | Dependency Injection |
| JUnit 5 | Testing |

---

## Checklist
✅ All TODOs completed  
✅ All tests passing  
✅ Parallelism and profiling working  
✅ Output and performance data written successfully  
