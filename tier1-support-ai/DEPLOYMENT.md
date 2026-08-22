# Tier-1 Support AI - Deployment Guide

This guide provides instructions for building and deploying the Tier-1 Support AI application using Docker and Docker Compose.

## Prerequisites

- Docker 20.10+
- Docker Compose 2.0+
- OpenAI API Key

## Quick Start with Docker Compose

### 1. Clone and Configure

```bash
cd tier1-support-ai
cp .env.example .env
```

### 2. Edit `.env` file

Add your OpenAI API key:
```env
OPENAI_API_KEY=sk-xxxxxxxxxxxxxxxxxxxx
SERVER_PORT=8080
JAVA_OPTS=-Xmx512m -Xms256m
```

### 3. Build and Start the Application

```bash
docker-compose up -d
```

This command will:
- Build the Docker image
- Start the container
- Expose the application on port 8080
- Create a Docker network for the service
- Set up health checks

### 4. Verify Deployment

```bash
# Check if the container is running
docker-compose ps

# View logs
docker-compose logs -f tier1-support-ai

# Test the health endpoint
curl http://localhost:8080/actuator/health
```

### 5. Access the Application

Open your browser and navigate to: **http://localhost:8080**

## Docker Commands Reference

### Start the Application
```bash
docker-compose up -d
```

### Stop the Application
```bash
docker-compose down
```

### Restart the Application
```bash
docker-compose restart
```

### View Logs
```bash
docker-compose logs -f tier1-support-ai
```

### Rebuild the Image (after code changes)
```bash
docker-compose up -d --build
```

### Remove Everything (containers, volumes, networks)
```bash
docker-compose down -v
```

## Standalone Docker Usage

### Build the Image
```bash
docker build -t tier1-support-ai:latest .
```

### Run the Container
```bash
docker run -d \
  --name tier1-support-ai \
  -p 8080:8080 \
  -e OPENAI_API_KEY="your-api-key" \
  tier1-support-ai:latest
```

### Stop and Remove
```bash
docker stop tier1-support-ai
docker rm tier1-support-ai
```

## Production Deployment

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `OPENAI_API_KEY` | Your OpenAI API key (required) | - |
| `SERVER_PORT` | Port on which the app runs | 8080 |
| `JAVA_OPTS` | Java runtime options | -Xmx512m -Xms256m |

### Resource Limits

For production, consider adjusting the Docker Compose configuration:

```yaml
services:
  tier1-support-ai:
    # ... other config
    deploy:
      resources:
        limits:
          cpus: '1'
          memory: 1G
        reservations:
          cpus: '0.5'
          memory: 512M
```

### Network Configuration

For production, you may want to:
- Use a reverse proxy (Nginx, Traefik)
- Configure SSL/TLS certificates
- Use environment-specific configurations

### Monitoring

The application includes Spring Boot Actuator health checks:
```bash
curl http://localhost:8080/actuator/health
```

## Troubleshooting

### Container fails to start
```bash
docker-compose logs tier1-support-ai
```

### Port already in use
Change the port mapping in `docker-compose.yml`:
```yaml
ports:
  - "8081:8080"  # Map to a different port
```

### OpenAI API Key not recognized
Ensure the `.env` file is properly configured and the container is restarted:
```bash
docker-compose down
docker-compose up -d
```

### Memory issues
Increase the `JAVA_OPTS` in `.env`:
```env
JAVA_OPTS=-Xmx1024m -Xms512m
```

## Support

For issues or questions, refer to:
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [LangChain4j Documentation](https://github.com/langchain4j/langchain4j)
- [Docker Documentation](https://docs.docker.com/)
