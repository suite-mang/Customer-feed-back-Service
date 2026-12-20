# Customer Feedback Service

A REST API for collecting and browsing customer feedback about products, built with **Spring Boot** and **MongoDB**.

Clients can submit feedback, fetch one document by its ID, and browse all feedback with **pagination**, **sorting** and **filtering**.

## Tech stack

- Java 17+
- Spring Boot (Web, Data MongoDB, Actuator)
- MongoDB 5, started automatically in Docker via [Testcontainers](https://testcontainers.com/)
- Gradle

## Project structure

```
Customer Feedback Service/task/src/feedbackservice/
├── FeedbackApplication.java   # Entry point; also starts the MongoDB container
├── Feedback.java              # The feedback document (MongoDB collection "feedback")
├── FeedbackRepository.java    # MongoRepository for CRUD, paging and query-by-example
├── FeedbackController.java    # REST endpoints
└── FeedbackPage.java          # Paged response wrapper
```

## Prerequisites

- JDK 17 or newer
- [Docker Desktop](https://www.docker.com/products/docker-desktop/), running. The app starts a `mongo:5` container named `feedback-service` on port `27017`, so MongoDB doesn't need to be installed.

## Running the app

1. Start Docker Desktop and wait until it shows **Engine running**.
2. Open the project in IntelliJ IDEA.
3. Run `FeedbackApplication`.
4. The API is available at `http://localhost:8080`.

When the app stops, the MongoDB container stops too, and stored data is discarded.

## Data model

| Field      | Type    | Required | Description                         |
|------------|---------|----------|-------------------------------------|
| `id`       | string  | auto     | MongoDB ObjectId, set by the server |
| `rating`   | integer | yes      | Rating, e.g. 1–5                    |
| `feedback` | string  | no       | Free-text comment                   |
| `customer` | string  | no       | Customer name                       |
| `product`  | string  | yes      | Product name                        |
| `vendor`   | string  | yes      | Vendor name                         |

## API

### `POST /feedback`

Create a feedback document.

```json
{
  "rating": 4,
  "feedback": "good but expensive",
  "customer": "John Doe",
  "product": "MacBook Air",
  "vendor": "Online Trade LLC"
}
```

**Response:** `201 Created`, with the new document's URL in the `Location` header:

```
Location: /feedback/655e0c5f76a1e10ce2159b88
```

### `GET /feedback/{id}`

Fetch one document by its ID.

- `200 OK` returns the document as JSON. Missing `feedback`/`customer` fields come back as `null`.
- `404 Not Found` means no document has that ID.

### `GET /feedback`

Fetch a page of documents, sorted by ID in **descending** order (newest first).

| Query parameter | Default | Description                                                     |
|-----------------|---------|-----------------------------------------------------------------|
| `page`          | `1`     | Page number. Values below 1 are treated as 1.                   |
| `perPage`       | `10`    | Page size, between 5 and 20. Values outside that range use 10.  |
| `rating`        | –       | Filter: exact rating                                            |
| `customer`      | –       | Filter: exact customer name                                     |
| `product`       | –       | Filter: exact product name                                      |
| `vendor`        | –       | Filter: exact vendor name                                       |

Filters can be combined in any way. Paging is applied to the filtered results.

**Example:** `GET /feedback?page=1&perPage=5&customer=John+Doe&rating=5`

```json
{
  "total_documents": 1,
  "is_first_page": true,
  "is_last_page": true,
  "documents": [
    {
      "id": "655e0c5f76a1e10ce2159b87",
      "rating": 5,
      "feedback": null,
      "customer": "John Doe",
      "product": "Blue duct tape",
      "vendor": "99 Cents & Co."
    }
  ]
}
```

## How it works

- **Storage:** `FeedbackRepository` extends `MongoRepository<Feedback, String>`, so the CRUD, paging and sorting methods come built in.
- **Paging and sorting:** `PageRequest.of(page - 1, perPage, Sort.Direction.DESC, "id")`. Spring counts pages from 0, so the API's 1-based page number is shifted.
- **Filtering:** uses Query by Example. A `Feedback` probe is filled with the given filter values, and fields left `null` are ignored. `repository.findAll(Example.of(probe), pageable)` then filters, sorts and pages in a single query.

## About

Built as the *Customer Feedback Service* project on [Hyperskill (JetBrains Academy)](https://hyperskill.org/). The project has four stages: storing documents, fetching them, pagination, and filtering.
