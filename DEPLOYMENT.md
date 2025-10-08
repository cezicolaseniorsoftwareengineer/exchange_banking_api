# Production Deployment Guide

## Cezi Exchange Banking API - Enterprise Deployment

This guide provides comprehensive deployment instructions for Cezi Exchange Banking systems across enterprise environments with banking-grade security and compliance requirements.

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- Node.js 18 or higher
- Docker (optional)
- External currency API access

## Environment Setup

### Environment Variables

Configure the following environment variables:

```bash
# Backend Configuration
CURRENCY_API_BASE_URL=https://api.exchangerate-api.com/v4/latest
CURRENCY_API_KEY=your_api_key_here
CURRENCY_API_TIMEOUT=5000
CACHE_DURATION=300

# Database (if using persistent storage)
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/currency_db
SPRING_DATASOURCE_USERNAME=currency_user
SPRING_DATASOURCE_PASSWORD=secure_password

# Security
JWT_ISSUER_URI=https://your-auth-provider.com
```

## Local Development

### Backend

```bash
# Build and run
mvn clean spring-boot:run

# Or with specific profile
mvn clean spring-boot:run -Dspring-boot.run.profiles=dev
```

### Frontend

```bash
cd frontend
npm install
npm start
```

The application will be available at:
- Backend: http://localhost:8080
- Frontend: http://localhost:4200

## Production Deployment

### Option 1: Traditional Deployment

#### Backend JAR Deployment

```bash
# Build the application
mvn clean package -DskipTests

# Run the JAR
java -jar target/currency-converter-api-1.0.0.jar \
  --server.port=8080 \
  --spring.profiles.active=prod
```

#### Frontend Static Deployment

```bash
# Build for production
cd frontend
npm run build

# Deploy dist/ folder to web server (Nginx, Apache, etc.)
```

### Option 2: Docker Deployment

#### Backend Dockerfile

```dockerfile
FROM openjdk:17-jre-slim

ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} app.jar

EXPOSE 8080

ENTRYPOINT ["java","-jar","/app.jar"]
```

#### Frontend Dockerfile

```dockerfile
FROM node:18-alpine AS build

WORKDIR /app
COPY frontend/package*.json ./
RUN npm ci

COPY frontend/ .
RUN npm run build

FROM nginx:alpine
COPY --from=build /app/dist/currency-converter /usr/share/nginx/html
COPY nginx.conf /etc/nginx/nginx.conf

EXPOSE 80
```

#### Docker Compose

```yaml
version: '3.8'

services:
  backend:
    build: .
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - CURRENCY_API_BASE_URL=${CURRENCY_API_BASE_URL}
      - CURRENCY_API_KEY=${CURRENCY_API_KEY}
    depends_on:
      - redis

  frontend:
    build:
      context: .
      dockerfile: frontend/Dockerfile
    ports:
      - "80:80"
    depends_on:
      - backend

  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"
```

### Option 3: Cloud Deployment

#### AWS Deployment

**Using AWS Elastic Beanstalk:**

```bash
# Install EB CLI
pip install awsebcli

# Initialize and deploy
eb init currency-converter
eb create production
eb deploy
```

**Using ECS with Fargate:**

1. Push Docker images to ECR
2. Create ECS task definitions
3. Deploy to Fargate service

#### Azure Deployment

**Using Azure App Service:**

```bash
# Login to Azure
az login

# Create resource group
az group create --name currency-converter-rg --location eastus

# Create App Service plan
az appservice plan create --name currency-converter-plan \
  --resource-group currency-converter-rg --sku B1 --is-linux

# Deploy backend
az webapp create --resource-group currency-converter-rg \
  --plan currency-converter-plan --name currency-converter-api \
  --runtime "JAVA|17-java17"

# Deploy frontend
az webapp create --resource-group currency-converter-rg \
  --plan currency-converter-plan --name currency-converter-web \
  --runtime "NODE|18-lts"
```

#### Google Cloud Platform

**Using Google App Engine:**

Create `app.yaml`:

```yaml
runtime: java17
instance_class: F2

env_variables:
  CURRENCY_API_BASE_URL: "https://api.exchangerate-api.com/v4/latest"
  CURRENCY_API_KEY: "your_api_key"

automatic_scaling:
  min_instances: 1
  max_instances: 10
```

Deploy:

```bash
gcloud app deploy
```

## Database Setup (Optional)

If using persistent storage for caching or audit logs:

### PostgreSQL Setup

```sql
-- Create database
CREATE DATABASE currency_converter;

-- Create user
CREATE USER currency_user WITH PASSWORD 'secure_password';
GRANT ALL PRIVILEGES ON DATABASE currency_converter TO currency_user;

-- Create tables (handled by Spring Boot migrations)
```

### Redis Setup (for caching)

```bash
# Docker
docker run -d --name redis -p 6379:6379 redis:7-alpine

# Or install locally
sudo apt-get install redis-server
```

## Monitoring and Logging

### Application Monitoring

The application exposes Actuator endpoints:

- Health: `/actuator/health`
- Metrics: `/actuator/metrics`
- Prometheus: `/actuator/prometheus`

### Log Configuration

Configure logging in `application-prod.yml`:

```yaml
logging:
  level:
    com.cezicola.currencyconverter: INFO
    org.springframework.security: WARN
  pattern:
    file: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level [%X{correlationId}] %logger{36} - %msg%n"
  file:
    name: logs/currency-converter-api.log
    max-size: 100MB
    max-history: 30
```

## Security Considerations

### Production Security Checklist

- [ ] Enable HTTPS/TLS
- [ ] Configure proper CORS origins
- [ ] Use secure API keys management
- [ ] Enable security headers
- [ ] Configure rate limiting
- [ ] Use strong passwords for databases
- [ ] Enable audit logging
- [ ] Regular security scans

### Environment-Specific Configurations

#### Development
```yaml
spring:
  profiles: dev
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8081/auth/realms/dev
```

#### Production
```yaml
spring:
  profiles: prod
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: https://auth.yourcompany.com/realms/prod
```

## Performance Optimization

### Backend Optimizations

- Enable JVM tuning for production
- Configure connection pooling
- Implement caching strategies
- Use async processing for external API calls

### Frontend Optimizations

- Enable gzip compression
- Use CDN for static assets
- Implement lazy loading
- Optimize bundle sizes

## Troubleshooting

### Common Issues

1. **CORS Errors**: Check CORS configuration in backend
2. **API Connection Issues**: Verify external API endpoints and keys
3. **Memory Issues**: Adjust JVM heap settings
4. **Cache Issues**: Check Redis connection and configuration

### Health Checks

```bash
# Backend health
curl http://localhost:8080/actuator/health

# Frontend (verify it's serving)
curl http://localhost:4200

# API endpoint test
curl "http://localhost:8080/api/v1/currency/convert?from=USD&to=BRL&amount=100"
```

## Rollback Procedures

### Blue-Green Deployment

1. Deploy new version to green environment
2. Test thoroughly
3. Switch traffic to green
4. Keep blue as rollback option

### Database Rollback

```bash
# If using database migrations
mvn flyway:info
mvn flyway:undo  # Rollback last migration
```

## Maintenance

### Regular Tasks

- Monitor application logs
- Update dependencies regularly
- Backup configuration and data
- Performance monitoring
- Security patches

### Scaling

- Monitor CPU and memory usage
- Scale horizontally with load balancers
- Use database read replicas if needed
- Implement circuit breakers for external APIs