#!/bin/bash

# Sample API calls for the Text2Image service using FLUX.1-Krea-dev model

echo "=== Text2Image API Sample Calls ==="
echo "Make sure your HuggingFace API token is set in the HUGGINGFACE_API_TOKEN environment variable"
echo ""

# Generate an image
echo "1. Generating an image..."
curl -X POST http://localhost:8080/api/v1/images/generate \
  -H "Content-Type: application/json" \
  -d '{
    "prompt": "A beautiful sunset over mountains with vibrant colors",
    "negativePrompt": "blurry, low quality, distorted",
    "width": 1024,
    "height": 1024,
    "numInferenceSteps": 20,
    "guidanceScale": 3.5,
    "returnBase64": true
  }' | jq '.'

echo -e "\n"

# Generate another image with different parameters
echo "2. Generating another image with different parameters..."
curl -X POST http://localhost:8080/api/v1/images/generate \
  -H "Content-Type: application/json" \
  -d '{
    "prompt": "A futuristic cityscape at night with neon lights",
    "negativePrompt": "daytime, old buildings",
    "width": 1024,
    "height": 1024,
    "numInferenceSteps": 25,
    "guidanceScale": 4.0,
    "returnBase64": false
  }' | jq '.'

echo -e "\n"

# Get generation by ID (replace 1 with actual ID from previous response)
echo "3. Getting generation by ID..."
curl -X GET http://localhost:8080/api/v1/images/1 | jq '.'

echo -e "\n"

# Get all generations with pagination
echo "4. Getting all generations (first page)..."
curl -X GET "http://localhost:8080/api/v1/images?page=0&size=10" | jq '.'

echo -e "\n"

# Search generations by prompt
echo "5. Searching generations by prompt..."
curl -X GET "http://localhost:8080/api/v1/images/search?prompt=sunset" | jq '.'

echo -e "\n"

# Get generations by status
echo "6. Getting completed generations..."
curl -X GET http://localhost:8080/api/v1/images/status/COMPLETED | jq '.'

echo -e "\n"

# Health check
echo "7. Health check..."
curl -X GET http://localhost:8080/api/v1/images/health | jq '.'

echo -e "\n"

# Cleanup stale generations
echo "8. Cleaning up stale generations..."
curl -X POST http://localhost:8080/api/v1/images/cleanup | jq '.'

echo -e "\n"
echo "=== Sample calls completed ==="