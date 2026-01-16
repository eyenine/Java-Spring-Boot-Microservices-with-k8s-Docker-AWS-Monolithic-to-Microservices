# Postman Testing Guide for Kubernetes Deployment

## Base URLs

**Minikube IP:** `192.168.49.2`

### Main Gateway (Recommended)
- **API Gateway:** `http://192.168.49.2:30084`

### Direct Service Access (Alternative)
- **Eureka Dashboard:** `http://192.168.49.2:30761`
- **Config Server:** `http://192.168.49.2:30080`
- **RabbitMQ Management:** `http://192.168.49.2:31672` (admin/admin)
- **Zipkin Tracing:** `http://192.168.49.2:30411`

---

## Testing Workflow

### Step 1: Verify Services are Running
Before testing, ensure all pods are ready:
```bash
kubectl get pods -n microservices
```

### Step 2: Check Eureka Dashboard
Visit: `http://192.168.49.2:30761`
- Verify all services are registered (companyms, reviewms, jobms, gateway)

---

## API Endpoints via Gateway

All requests should go through the Gateway at: `http://192.168.49.2:30084`

---

## 1. Company Microservice Endpoints

### Base Path: `/companies`

#### 1.1 Get All Companies
- **Method:** `GET`
- **URL:** `http://192.168.49.2:30084/companies`
- **Headers:** None required
- **Body:** None
- **Expected Response:** `200 OK` with array of companies

**Example Response:**
```json
[
  {
    "id": 1,
    "name": "Tech Corp",
    "description": "Technology company",
    "rating": 4.5
  }
]
```

#### 1.2 Get Company by ID
- **Method:** `GET`
- **URL:** `http://192.168.49.2:30084/companies/{id}`
- **Example:** `http://192.168.49.2:30084/companies/1`
- **Headers:** None required
- **Body:** None
- **Expected Response:** `200 OK` with company object or `404 Not Found`

**Example Response:**
```json
{
  "id": 1,
  "name": "Tech Corp",
  "description": "Technology company",
  "rating": 4.5
}
```

#### 1.3 Create Company
- **Method:** `POST`
- **URL:** `http://192.168.49.2:30084/companies`
- **Headers:** 
  - `Content-Type: application/json`
- **Body (JSON):**
```json
{
  "name": "New Tech Company",
  "description": "A new technology startup",
  "rating": 0.0
}
```
- **Expected Response:** `201 Created` with message "Company created successfully"

#### 1.4 Update Company
- **Method:** `PUT`
- **URL:** `http://192.168.49.2:30084/companies/{id}`
- **Example:** `http://192.168.49.2:30084/companies/1`
- **Headers:** 
  - `Content-Type: application/json`
- **Body (JSON):**
```json
{
  "name": "Updated Company Name",
  "description": "Updated description",
  "rating": 4.8
}
```
- **Expected Response:** `200 OK` with message "Updated" or `404 Not Found`

#### 1.5 Delete Company
- **Method:** `DELETE`
- **URL:** `http://192.168.49.2:30084/companies/{id}`
- **Example:** `http://192.168.49.2:30084/companies/1`
- **Headers:** None required
- **Body:** None
- **Expected Response:** `200 OK` with message "Company deleted successfully" or `404 Not Found`

---

## 2. Job Microservice Endpoints

### Base Path: `/jobs`

#### 2.1 Get All Jobs
- **Method:** `GET`
- **URL:** `http://192.168.49.2:30084/jobs`
- **Headers:** None required
- **Body:** None
- **Expected Response:** `200 OK` with array of job DTOs

**Example Response:**
```json
[
  {
    "id": 1,
    "title": "Software Engineer",
    "description": "Develop software applications",
    "minSalary": "50000",
    "maxSalary": "80000",
    "location": "New York",
    "companyId": 1,
    "company": {
      "id": 1,
      "name": "Tech Corp",
      "description": "Technology company",
      "rating": 4.5
    },
    "reviews": []
  }
]
```

#### 2.2 Get Job by ID
- **Method:** `GET`
- **URL:** `http://192.168.49.2:30084/jobs/{id}`
- **Example:** `http://192.168.49.2:30084/jobs/1`
- **Headers:** None required
- **Body:** None
- **Expected Response:** `200 OK` with job DTO or `404 Not Found`

#### 2.3 Create Job
- **Method:** `POST`
- **URL:** `http://192.168.49.2:30084/jobs`
- **Headers:** 
  - `Content-Type: application/json`
- **Body (JSON):**
```json
{
  "title": "Senior Developer",
  "description": "Lead development team",
  "minSalary": "80000",
  "maxSalary": "120000",
  "location": "San Francisco",
  "companyId": 1
}
```
- **Expected Response:** `201 Created` with message "Job created successfully"

#### 2.4 Update Job
- **Method:** `PUT`
- **URL:** `http://192.168.49.2:30084/jobs/{id}`
- **Example:** `http://192.168.49.2:30084/jobs/1`
- **Headers:** 
  - `Content-Type: application/json`
- **Body (JSON):**
```json
{
  "title": "Updated Job Title",
  "description": "Updated job description",
  "minSalary": "90000",
  "maxSalary": "130000",
  "location": "Seattle",
  "companyId": 1
}
```
- **Expected Response:** `200 OK` with message "Job updated successfully" or `404 Not Found`

#### 2.5 Delete Job
- **Method:** `DELETE`
- **URL:** `http://192.168.49.2:30084/jobs/{id}`
- **Example:** `http://192.168.49.2:30084/jobs/1`
- **Headers:** None required
- **Body:** None
- **Expected Response:** `200 OK` with message "Job deleted successfully" or `404 Not Found`

---

## 3. Review Microservice Endpoints

### Base Path: `/reviews`

#### 3.1 Get All Reviews for a Company
- **Method:** `GET`
- **URL:** `http://192.168.49.2:30084/reviews?companyId={companyId}`
- **Example:** `http://192.168.49.2:30084/reviews?companyId=1`
- **Headers:** None required
- **Body:** None
- **Expected Response:** `200 OK` with array of reviews

**Example Response:**
```json
[
  {
    "id": 1,
    "title": "Great Company",
    "description": "Excellent work environment",
    "rating": 5.0,
    "companyId": 1
  }
]
```

#### 3.2 Get Review by ID
- **Method:** `GET`
- **URL:** `http://192.168.49.2:30084/reviews/{reviewId}`
- **Example:** `http://192.168.49.2:30084/reviews/1`
- **Headers:** None required
- **Body:** None
- **Expected Response:** `200 OK` with review object or `404 Not Found`

#### 3.3 Create Review
- **Method:** `POST`
- **URL:** `http://192.168.49.2:30084/reviews?companyId={companyId}`
- **Example:** `http://192.168.49.2:30084/reviews?companyId=1`
- **Headers:** 
  - `Content-Type: application/json`
- **Body (JSON):**
```json
{
  "title": "Amazing Experience",
  "description": "Great company culture and benefits",
  "rating": 4.5
}
```
- **Expected Response:** `201 Created` with message "Review created"

#### 3.4 Update Review
- **Method:** `PUT`
- **URL:** `http://192.168.49.2:30084/reviews/{reviewId}`
- **Example:** `http://192.168.49.2:30084/reviews/1`
- **Headers:** 
  - `Content-Type: application/json`
- **Body (JSON):**
```json
{
  "title": "Updated Review Title",
  "description": "Updated review description",
  "rating": 4.8
}
```
- **Expected Response:** `200 OK` with message "Review updated" or `404 Not Found`

#### 3.5 Delete Review
- **Method:** `DELETE`
- **URL:** `http://192.168.49.2:30084/reviews/{reviewId}`
- **Example:** `http://192.168.49.2:30084/reviews/1`
- **Headers:** None required
- **Body:** None
- **Expected Response:** `200 OK` with message "Review deleted" or `404 Not Found`

#### 3.6 Get Average Rating
- **Method:** `GET`
- **URL:** `http://192.168.49.2:30084/reviews/averageRating?companyId={companyId}`
- **Example:** `http://192.168.49.2:30084/reviews/averageRating?companyId=1`
- **Headers:** None required
- **Body:** None
- **Expected Response:** `200 OK` with average rating number (e.g., `4.5`)

---

## Complete Testing Scenario

### Step-by-Step Test Flow

1. **Create a Company**
   ```
   POST http://192.168.49.2:30084/companies
   Body: {
     "name": "Test Company",
     "description": "Test Description",
     "rating": 0.0
   }
   ```
   - Note the `id` from response (e.g., `1`)

2. **Get All Companies**
   ```
   GET http://192.168.49.2:30084/companies
   ```

3. **Get Company by ID**
   ```
   GET http://192.168.49.2:30084/companies/1
   ```

4. **Create a Job for the Company**
   ```
   POST http://192.168.49.2:30084/jobs
   Body: {
     "title": "Software Engineer",
     "description": "Develop applications",
     "minSalary": "60000",
     "maxSalary": "90000",
     "location": "Remote",
     "companyId": 1
   }
   ```

5. **Get All Jobs**
   ```
   GET http://192.168.49.2:30084/jobs
   ```

6. **Get Job by ID**
   ```
   GET http://192.168.49.2:30084/jobs/1
   ```

7. **Create a Review for the Company**
   ```
   POST http://192.168.49.2:30084/reviews?companyId=1
   Body: {
     "title": "Great Place to Work",
     "description": "Excellent benefits",
     "rating": 4.5
   }
   ```

8. **Get Reviews for Company**
   ```
   GET http://192.168.49.2:30084/reviews?companyId=1
   ```

9. **Get Average Rating**
   ```
   GET http://192.168.49.2:30084/reviews/averageRating?companyId=1
   ```

10. **Update Company Rating** (using average from step 9)
    ```
    PUT http://192.168.49.2:30084/companies/1
    Body: {
      "name": "Test Company",
      "description": "Test Description",
      "rating": 4.5
    }
    ```

11. **Get Job with Updated Company Info**
    ```
    GET http://192.168.49.2:30084/jobs/1
    ```
    - Should show updated company rating

---

## Troubleshooting

### Service Not Available (503/502)
- Check if pods are running: `kubectl get pods -n microservices`
- Check pod logs: `kubectl logs <pod-name> -n microservices`
- Verify Eureka registration: Visit `http://192.168.49.2:30761`

### Connection Refused
- Verify minikube is running: `minikube status`
- Check service NodePort: `kubectl get services -n microservices`
- Try accessing from browser first

### 404 Not Found
- Verify the endpoint path is correct
- Check if the resource exists (e.g., company/job/review ID)
- Verify gateway routing is working

### 500 Internal Server Error
- Check application logs: `kubectl logs <pod-name> -n microservices`
- Verify database connection: `kubectl logs postgres-<pod-id> -n microservices`
- Check Eureka service discovery

---

## Postman Collection Setup

### Environment Variables
Create a Postman environment with:
- `base_url`: `http://192.168.49.2:30084`
- `minikube_ip`: `192.168.49.2`

### Collection Structure
```
Microservices API
├── Company Service
│   ├── Get All Companies
│   ├── Get Company by ID
│   ├── Create Company
│   ├── Update Company
│   └── Delete Company
├── Job Service
│   ├── Get All Jobs
│   ├── Get Job by ID
│   ├── Create Job
│   ├── Update Job
│   └── Delete Job
└── Review Service
    ├── Get Reviews by Company
    ├── Get Review by ID
    ├── Create Review
    ├── Update Review
    ├── Delete Review
    └── Get Average Rating
```

---

## Quick Health Check

Test if services are responding:

1. **Eureka Dashboard:** `http://192.168.49.2:30761`
2. **Gateway Health:** Check if gateway pod is ready
3. **Test Simple GET:** `GET http://192.168.49.2:30084/companies`

---

## Notes

- All requests should go through the Gateway (`http://192.168.49.2:30084`)
- The Gateway routes requests to appropriate microservices using Eureka service discovery
- Services are registered in Eureka with their service names
- Database is PostgreSQL, data persists in a PersistentVolume
- RabbitMQ is used for messaging (review creation triggers messages)
- Zipkin is available for distributed tracing
