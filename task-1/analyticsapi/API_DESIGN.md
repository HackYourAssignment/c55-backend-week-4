# Analytics API Design

## 1. Overview

This API stores and manages privacy-respecting analytics records.

An analytics record represents one anonymized event from an application, such as a button click, page view, search action, or form submission.

The API stores data in memory using Java collections. No database is used in this version.

The API does not store personal data such as names, emails, raw user IDs, account IDs, or IP addresses.

---

## 2. Base URI

```http
/api/v1/analytics-records
```

---

## 3. Main Resource

The main resource is an **analytics record**.

Each analytics record contains:

| Field               | Type          | Description                                  |
| ------------------- | ------------- | -------------------------------------------- |
| traceId             | String        | Server-generated unique record ID            |
| eventType           | String        | Type of event, for example `BUTTON_CLICK`    |
| eventSource         | String        | Source of the event, for example `HOME_PAGE` |
| anonymizedSessionId | String        | Anonymous session identifier                 |
| timestamp           | LocalDateTime | Time when the event occurred                 |

---

## 4. Example Analytics Record Response

```json
{
  "traceId": "8f5a2d10-91b7-4f7c-8b62-57e8b2e4f100",
  "eventType": "BUTTON_CLICK",
  "eventSource": "HOME_PAGE",
  "anonymizedSessionId": "session-12345",
  "timestamp": "2026-05-28T14:30:00"
}
```

---

# 5. Endpoints

## 5.1 Create Analytics Record

### Method and URI

```http
POST /api/v1/analytics-records
```

### Description

Creates a new analytics record.

The client sends the event type, event source, anonymized session ID, and timestamp.
The server generates the `traceId`.

### Request Body

```json
{
  "eventType": "BUTTON_CLICK",
  "eventSource": "HOME_PAGE",
  "anonymizedSessionId": "session-12345",
  "timestamp": "2026-05-28T14:30:00"
}
```

### Success Response

Status code:

```http
201 Created
```

Response body:

```json
{
  "traceId": "8f5a2d10-91b7-4f7c-8b62-57e8b2e4f100",
  "eventType": "BUTTON_CLICK",
  "eventSource": "HOME_PAGE",
  "anonymizedSessionId": "session-12345",
  "timestamp": "2026-05-28T14:30:00"
}
```

### Validation Rules

| Field               | Rule                        |
| ------------------- | --------------------------- |
| eventType           | Required, must not be blank |
| eventSource         | Required, must not be blank |
| anonymizedSessionId | Required, must not be blank |
| timestamp           | Required                    |

---

## 5.2 List Analytics Records

### Method and URI

```http
GET /api/v1/analytics-records
```

### Description

Returns all stored analytics records.

This endpoint also supports filtering.

### Supported Query Parameters

| Parameter   | Type          | Required | Description                      |
| ----------- | ------------- | -------- | -------------------------------- |
| eventType   | String        | No       | Filters records by event type    |
| eventSource | String        | No       | Filters records by event source  |
| startTime   | LocalDateTime | No       | Includes records from this time  |
| endTime     | LocalDateTime | No       | Includes records until this time |

### Example Request

```http
GET /api/v1/analytics-records?eventType=BUTTON_CLICK&eventSource=HOME_PAGE
```

### Example Time Filter Request

```http
GET /api/v1/analytics-records?startTime=2026-05-28T00:00:00&endTime=2026-05-28T23:59:59
```

### Success Response

Status code:

```http
200 OK
```

Response body:

```json
[
  {
    "traceId": "8f5a2d10-91b7-4f7c-8b62-57e8b2e4f100",
    "eventType": "BUTTON_CLICK",
    "eventSource": "HOME_PAGE",
    "anonymizedSessionId": "session-12345",
    "timestamp": "2026-05-28T14:30:00"
  }
]
```

---

## 5.3 Get Analytics Record By Trace ID

### Method and URI

```http
GET /api/v1/analytics-records/{traceId}
```

### Description

Returns one analytics record by its server-generated trace ID.

### Example Request

```http
GET /api/v1/analytics-records/8f5a2d10-91b7-4f7c-8b62-57e8b2e4f100
```

### Success Response

Status code:

```http
200 OK
```

Response body:

```json
{
  "traceId": "8f5a2d10-91b7-4f7c-8b62-57e8b2e4f100",
  "eventType": "BUTTON_CLICK",
  "eventSource": "HOME_PAGE",
  "anonymizedSessionId": "session-12345",
  "timestamp": "2026-05-28T14:30:00"
}
```

### Error Response

If the record does not exist:

```http
404 Not Found
```

```json
{
  "status": 404,
  "message": "Analytics record not found",
  "path": "/api/v1/analytics-records/8f5a2d10-91b7-4f7c-8b62-57e8b2e4f100"
}
```

---

## 5.4 Replace Analytics Record

### Method and URI

```http
PUT /api/v1/analytics-records/{traceId}
```

### Description

Fully replaces an existing analytics record.

The `traceId` stays the same because it identifies the existing record.

### Request Body

```json
{
  "eventType": "PAGE_VIEW",
  "eventSource": "PRODUCT_PAGE",
  "anonymizedSessionId": "session-99999",
  "timestamp": "2026-05-28T15:00:00"
}
```

### Success Response

Status code:

```http
200 OK
```

Response body:

```json
{
  "traceId": "8f5a2d10-91b7-4f7c-8b62-57e8b2e4f100",
  "eventType": "PAGE_VIEW",
  "eventSource": "PRODUCT_PAGE",
  "anonymizedSessionId": "session-99999",
  "timestamp": "2026-05-28T15:00:00"
}
```

### Validation Rules

| Field               | Rule                        |
| ------------------- | --------------------------- |
| eventType           | Required, must not be blank |
| eventSource         | Required, must not be blank |
| anonymizedSessionId | Required, must not be blank |
| timestamp           | Required                    |

### Error Response

If the record does not exist:

```http
404 Not Found
```

---

## 5.5 Delete Analytics Record

### Method and URI

```http
DELETE /api/v1/analytics-records/{traceId}
```

### Description

Deletes one analytics record by trace ID.

### Success Response

Status code:

```http
204 No Content
```

No response body.

### Error Response

If the record does not exist:

```http
404 Not Found
```

---

## 5.6 Get Analytics Summary

### Method and URI

```http
GET /api/v1/analytics-records/summary
```

### Description

Returns a simple summary of stored analytics records.

The summary includes:

* Total number of records
* Totals grouped by event type
* Number of unique anonymized sessions

### Supported Query Parameters

| Parameter   | Type          | Required | Description                              |
| ----------- | ------------- | -------- | ---------------------------------------- |
| startTime   | LocalDateTime | No       | Includes records from this time          |
| endTime     | LocalDateTime | No       | Includes records until this time         |
| eventSource | String        | No       | Summary only for a specific event source |

### Example Request

```http
GET /api/v1/analytics-records/summary
```

### Example Filtered Request

```http
GET /api/v1/analytics-records/summary?startTime=2026-05-28T00:00:00&endTime=2026-05-28T23:59:59
```

### Success Response

Status code:

```http
200 OK
```

Response body:

```json
{
  "totalRecords": 3,
  "totalsByEventType": {
    "BUTTON_CLICK": 2,
    "PAGE_VIEW": 1
  },
  "uniqueSessions": 2
}
```

---

# 6. Error Handling

The API returns clear error responses for invalid input and missing resources.

## 6.1 Validation Error

Status code:

```http
400 Bad Request
```

Example response:

```json
{
  "status": 400,
  "message": "Validation failed",
  "errors": {
    "eventType": "Event type must not be blank",
    "timestamp": "Timestamp is required"
  }
}
```

---

## 6.2 Resource Not Found Error

Status code:

```http
404 Not Found
```

Example response:

```json
{
  "status": 404,
  "message": "Analytics record not found",
  "path": "/api/v1/analytics-records/unknown-id"
}
```

---

## 6.3 Invalid Date Range Error

Status code:

```http
400 Bad Request
```

Example response:

```json
{
  "status": 400,
  "message": "startTime must be before endTime"
}
```

---

# 7. Privacy Rules

The API must not store personal information.

The following fields are not allowed:

* Name
* Email address
* Raw user ID
* Account ID
* IP address

The API uses `anonymizedSessionId` to count unique sessions without storing real user identity.

---

# 8. DTOs

## 8.1 CreateAnalyticsRecordRequest

Used for:

```http
POST /api/v1/analytics-records
```

Fields:

| Field               | Type          |
| ------------------- | ------------- |
| eventType           | String        |
| eventSource         | String        |
| anonymizedSessionId | String        |
| timestamp           | LocalDateTime |

---

## 8.2 ReplaceAnalyticsRecordRequest

Used for:

```http
PUT /api/v1/analytics-records/{traceId}
```

Fields:

| Field               | Type          |
| ------------------- | ------------- |
| eventType           | String        |
| eventSource         | String        |
| anonymizedSessionId | String        |
| timestamp           | LocalDateTime |

---

## 8.3 AnalyticsRecordResponse

Used for returning analytics records.

Fields:

| Field               | Type          |
| ------------------- | ------------- |
| traceId             | String        |
| eventType           | String        |
| eventSource         | String        |
| anonymizedSessionId | String        |
| timestamp           | LocalDateTime |

---

## 8.4 AnalyticsSummaryResponse

Used for returning summary data.

Fields:

| Field             | Type                 |
| ----------------- | -------------------- |
| totalRecords      | int                  |
| totalsByEventType | Map<String, Integer> |
| uniqueSessions    | int                  |

---

# 9. Service Layer Responsibilities

The service layer contains the business logic.

The controller should stay thin and only call service methods.

The service should handle:

* Creating records
* Generating trace IDs
* Storing records in memory
* Listing records
* Filtering records
* Finding records by trace ID
* Replacing records
* Deleting records
* Creating summary data
* Throwing exceptions when records are not found

---

# 10. In-Memory Storage

The API stores records in memory using Java collections.

Recommended structure:

```java
Map<String, AnalyticsRecord> records = new HashMap<>();
```

The key is the `traceId`.

This makes finding, replacing, and deleting records by ID easier.

---

# 11. Status Codes Summary

| Action           | Status Code     |
| ---------------- | --------------- |
| Create record    | 201 Created     |
| List records     | 200 OK          |
| Get record by ID | 200 OK          |
| Replace record   | 200 OK          |
| Delete record    | 204 No Content  |
| Validation error | 400 Bad Request |
| Record not found | 404 Not Found   |

---

# 12. Unit Testing Plan

Unit tests will focus on the service layer.

Tests should cover:

* Creating a record generates a trace ID
* Listing records returns stored records
* Filtering by event type works
* Filtering by event source works
* Filtering by time range works
* Getting a record by trace ID works
* Getting a missing record throws an exception
* Replacing a record updates the stored data
* Deleting a record removes it
* Summary returns correct total records
* Summary groups records by event type
* Summary counts unique anonymized sessions correctly

---

# 13. Example API Flow

## Step 1: Create a record

```http
POST /api/v1/analytics-records
```

## Step 2: List all records

```http
GET /api/v1/analytics-records
```

## Step 3: Filter records

```http
GET /api/v1/analytics-records?eventType=BUTTON_CLICK
```

## Step 4: Get one record

```http
GET /api/v1/analytics-records/{traceId}
```

## Step 5: Replace one record

```http
PUT /api/v1/analytics-records/{traceId}
```

## Step 6: Delete one record

```http
DELETE /api/v1/analytics-records/{traceId}
```

## Step 7: Get summary

```http
GET /api/v1/analytics-records/summary
```
