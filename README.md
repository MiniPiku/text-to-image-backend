# Text2Image Generation Service

A Spring Boot application that generates images from text prompts using the FLUX.1-Krea-dev model from Hugging Face.

## Features

- **Text-to-Image Generation**: Generate high-quality images from text prompts using FLUX.1-Krea-dev model
- **Asynchronous Processing**: Non-blocking image generation with status tracking
- **Database Storage**: Store generation history and metadata in PostgreSQL (Docker)
- **RESTful API**: Complete REST API for image generation and management
- **Configurable Parameters**: Customizable image dimensions, inference steps, and guidance scale
- **Error Handling**: Comprehensive error handling and status tracking
- **Search & Filter**: Search generations by prompt and filter by status

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- Docker and Docker Compose
- Hugging Face API token

## Setup

1. **Get Hugging Face API Token**:
   - Go to [Hugging Face](https://huggingface.co/settings/tokens)
   - Create a new token with read permissions
   - Set the token as an environment variable:
     ```bash
     export HUGGINGFACE_API_TOKEN=your_token_here
     ```

2. **Start PostgreSQL with Docker**:
   - Ensure `docker` is running
   - From the project root, start the database:
   ```bash
   docker compose up -d
   ```
   The database will be available at `localhost:5332` with:
   - Username: `admin`
   - Password: `1234`
   - Database: `mydb`

3. **Clone and Build**:
   ```bash
   git clone <your-repo>
   cd text2image
   mvn clean install
   ```

4. **Run the Application**:
   ```bash
   mvn spring-boot:run
   ```

The application will start on `http://localhost:8080`

## API Endpoints

### Generate Image
```http
POST /api/v1/images/generate
Content-Type: application/json

{
  "prompt": "A beautiful sunset over mountains",
  "negativePrompt": "blurry, low quality",
  "width": 1024,
  "height": 1024,
  "numInferenceSteps": 20,
  "guidanceScale": 3.5,
  "returnBase64": true
}
```

### Get Generation by ID
```http
GET /api/v1/images/{id}
```

### Get All Generations
```http
GET /api/v1/images?page=0&size=10
```

### Search Generations
```http
GET /api/v1/images/search?prompt=sunset
```

### Get Generations by Status
```http
GET /api/v1/images/status/{status}
```

### Health Check
```http
GET /api/v1/images/health
```

### Cleanup Stale Generations
```http
POST /api/v1/images/cleanup
```

## Request Parameters

| Parameter | Type | Required | Default | Description |
|-----------|------|----------|---------|-------------|
| prompt | String | Yes | - | Text description of the image to generate |
| negativePrompt | String | No | - | What to avoid in the generated image |
| width | Integer | No | 1024 | Image width in pixels |
| height | Integer | No | 1024 | Image height in pixels |
| numInferenceSteps | Integer | No | 20 | Number of denoising steps |
| guidanceScale | Double | No | 3.5 | How closely to follow the prompt |
| returnBase64 | Boolean | No | false | Whether to return image as base64 |

## Response Format

```json
{
  "id": 1,
  "prompt": "A beautiful sunset over mountains",
  "negativePrompt": "blurry, low quality",
  "imageUrl": null,
  "imageBase64": "iVBORw0KGgoAAAANSUhEUgAA...",
  "status": "COMPLETED",
  "errorMessage": null,
  "generationTimeMs": 15420,
  "modelUsed": "black-forest-labs/FLUX.1-Krea-dev",
  "width": 1024,
  "height": 1024,
  "numInferenceSteps": 20,
  "guidanceScale": 3.5,
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:15"
}
```

## Status Values

- `PENDING`: Generation request received
- `PROCESSING`: Image generation in progress
- `COMPLETED`: Image generated successfully
- `FAILED`: Generation failed with error

## Testing

Run the sample API calls:
```bash
chmod +x sample-api-calls.sh
./sample-api-calls.sh
```

## Configuration

Key configuration is defined in `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5332/mydb
    username: admin
    password: 1234
    driver-class-name: org.postgresql.Driver
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate.dialect: org.hibernate.dialect.PostgreSQLDialect

huggingface:
  api:
    token: ${HUGGINGFACE_API_TOKEN:}
  model: black-forest-labs/FLUX.1-Krea-dev
  endpoint: https://api-inference.huggingface.co/models/${huggingface.model}

server:
  port: 8080
```

## Architecture

The application follows a layered architecture:

- **Controller Layer**: REST API endpoints (`ImageGenerationController`)
- **Service Layer**: Business logic and HuggingFace API integration (`ImageGenerationService`)
- **Repository Layer**: Data access (`ImageGenerationRepository`)
- **Entity Layer**: Database entities (`ImageGeneration`)
- **DTO Layer**: Request/Response objects (`ImageGenerationRequest`, `ImageGenerationResponse`)
- **Config Layer**: Configuration classes (`HuggingFaceConfig`)

## Error Handling

The application includes comprehensive error handling:

- API rate limiting and timeout handling
- Invalid request validation
- Database constraint violations
- HuggingFace API errors
- Asynchronous processing errors

## Database Access

The PostgreSQL database runs via Docker Compose.

- Host: `localhost`
- Port: `5332`
- Database: `mydb`
- Username: `admin`
- Password: `1234`

You can connect using any SQL client (e.g., DBeaver, TablePlus, psql). To use `psql` from inside the container:

```bash
docker exec -it image_db psql -U admin -d mydb
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## License

This project is licensed under the MIT License.