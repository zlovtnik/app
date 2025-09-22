# Java 25 Camel Demo with MinIO

This Spring Boot application demonstrates Java 25 features with Apache Camel integration and uses MinIO as the object storage database.

## 🐳 Docker Setup

### Prerequisites
- Docker and Docker Compose installed
- Java 21+ (for local development)

### Quick Start

1. **Start the entire stack:**
   ```bash
   docker-compose up -d
   ```

2. **View logs:**
   ```bash
   # All services
   docker-compose logs -f
   
   # Specific service
   docker-compose logs -f app
   docker-compose logs -f minio
   ```

3. **Stop the stack:**
   ```bash
   docker-compose down
   ```

### Services

#### Spring Boot Application
- **URL**: http://localhost:8080
- **Health Check**: http://localhost:8080/actuator/health
- **Metrics**: http://localhost:8080/actuator/metrics

#### MinIO (Object Storage Database)
- **API**: http://localhost:9000
- **Web Console**: http://localhost:9001
- **Credentials**: minioadmin / minioadmin

### Environment Profiles

- **Local development**: Uses `application.yml` (MinIO at localhost:9000)
- **Docker environment**: Uses `application-docker.yml` (MinIO at minio:9000)

### Data Storage

- MinIO data is persisted in a Docker volume: `minio_data`
- Two buckets are automatically created:
  - `articles` - stores NewsArticle objects
  - `events` - stores NewsEvent objects

### Development Workflow

1. **Local development:**
   ```bash
   # Start only MinIO
   docker-compose up -d minio
   
   # Run app locally
   ./gradlew bootRun
   ```

2. **Full Docker development:**
   ```bash
   # Build and run everything
   docker-compose up --build
   ```

3. **Rebuild after changes:**
   ```bash
   docker-compose build app
   docker-compose up -d app
   ```

### Troubleshooting

1. **Check container status:**
   ```bash
   docker-compose ps
   ```

2. **View MinIO logs:**
   ```bash
   docker-compose logs minio
   ```

3. **Reset everything:**
   ```bash
   docker-compose down -v  # Removes volumes too
   docker-compose up --build
   ```

### API Endpoints

- `GET /actuator/health` - Application health status
- `GET /actuator/metrics` - Application metrics
- MinIO Console - Manage buckets and objects visually

### Technology Stack

- **Java 25** with modern features (records, sealed classes, pattern matching)
- **Spring Boot 3.5** with WebMVC and Actuator
- **Apache Camel 4.14** for integration patterns
- **MinIO** as object storage database
- **Docker Compose** for orchestration
