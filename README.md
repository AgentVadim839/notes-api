# Note Service API

This is a Spring Boot & MongoDB application allowing user to store its everyday notes.

Built with **Spring Boot 3** and **MongoDB**. Containerized with **Docker**.

## Live demo:
http://152.53.83.62:8181/api/notes

## Tech Stack

* **Java 17**
* **Spring Boot 3.x** (Web, Data MongoDB, Validation)
* **MongoDB** (NoSQL Database)
* **Docker & Docker Compose** 
* **JUnit 5 & Mockito** (Unit & Integration Testing)
* **Lombok**

## Requirements

- Docker & Docker Compose

## How to start:

Execute in root folder:

```bash
docker-compose up --build
```
Note: The application uses a multi-stage Docker build. It will automatically download Maven, build the JAR file, and then start the minimal Java runtime.

The API will be available at: http://localhost:8080/api/notes

## API Endpoints
| Method | Endpoint                | Description                                                         |
|:-------|:------------------------|:--------------------------------------------------------------------|
| GET    | `/api/notes`            | List notes (Summary view). Supports `?page=0&size=10&tags=BUSINESS` |
| POST   | `/api/notes`            | Create a new note                                                   |
| GET    | `/api/notes/{id}`       | Get full note details                                               |
| PUT    | `/api/notes/{id}`       | Update a note                                                       |
| DELETE | `/api/notes/{id}`       | Delete a note                                                       |
| GET    | `/api/notes/{id}/stats` | Get word frequency statistics (sorted desc)                         |

## Create a Note
Create a new note with a title, text, and optional tags.
URL: ``POST /api/notes``
Body:
``` JSON
{
  "title": "Meeting Notes",
  "text": "Discussed the new project timeline and requirements.",
  "tags": ["BUSINESS", "IMPORTANT"]
}
```