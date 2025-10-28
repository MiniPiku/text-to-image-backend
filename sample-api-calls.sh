# Sample API calls for testing the Text-to-Image Generation API

# 1. Health Check
curl -X GET http://localhost:8080/api/images/health

# 2. Generate Image (Basic)
curl -X POST http://localhost:8080/api/images/generate \
  -H "Content-Type: application/json" \
  -d '{
    "prompt": "A beautiful sunset over mountains"
  }'

# 3. Generate Image (Advanced)
curl -X POST http://localhost:8080/api/images/generate \
  -H "Content-Type: application/json" \
  -d '{
    "prompt": "A futuristic city with flying cars",
    "size": "1024x1024",
    "quality": "hd",
    "style": "vivid",
    "n": 1
  }'

# 4. Get All Generations
curl -X GET http://localhost:8080/api/images

# 5. Get Generation by ID (replace {id} with actual ID)
curl -X GET http://localhost:8080/api/images/1

# 6. Get Generations by Status
curl -X GET http://localhost:8080/api/images/status/SUCCESS

# 7. Test Validation Error
curl -X POST http://localhost:8080/api/images/generate \
  -H "Content-Type: application/json" \
  -d '{
    "prompt": ""
  }'
