# Shortly: URL Shortener

A full-stack URL shortener built with **Java 17, Spring Boot, Spring Data JPA and SQL**, with a simple HTML/JavaScript front end. Paste a long link, get a short one, and track how many times it was clicked.

**Live demo:** _add your link here after deploying_

## Features
- Shorten any http/https URL into a 6-character Base62 code (about 56 billion combinations)
- Optional **custom aliases** (for example `/my-resume`)
- **Click tracking** with an atomic SQL update, so simultaneous clicks are counted correctly
- Input validation and proper HTTP status codes (400, 404, 409)
- Blocks non-web schemes such as `javascript:` to prevent abuse
- Runs on **H2** locally and **PostgreSQL** in production, switched by environment variables
- Dockerized for easy deployment

## Tech stack
| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3 (Spring Web, Spring Data JPA) |
| Database | H2 (local), PostgreSQL (production) |
| Front end | HTML, CSS, vanilla JavaScript |
| Build / deploy | Maven, Docker |

## Architecture
    Browser (index.html)
         |  HTTP / JSON
    UrlController     -> HTTP requests and responses
         |
    UrlService        -> validation, code generation, business rules
         |
    UrlMappingRepository (Spring Data JPA)
         |
    H2 / PostgreSQL

## API
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/shorten` | Body `{"url": "...", "alias": "optional"}`. Returns 201 with the short URL |
| GET | `/{code}` | Redirects (HTTP 302) to the original URL and counts the click |
| GET | `/api/stats/{code}` | Returns click count, creation time and original URL |

## Run locally
Requires JDK 17+ and Maven.

    mvn spring-boot:run

Open http://localhost:8080

## Configuration
| Variable | Default | Purpose |
|---|---|---|
| `PORT` | 8080 | Server port |
| `DB_URL` | local H2 file | JDBC URL, for example `jdbc:postgresql://host:5432/dbname` |
| `DB_USER` | sa | Database user |
| `DB_PASSWORD` | empty | Database password |

## Design decisions
- **302 instead of 301 redirects:** browsers cache 301s, so repeat clicks would never reach the server and would not be counted.
- **Atomic click counter:** `UPDATE ... SET click_count = click_count + 1` avoids lost updates under concurrent requests.
- **Unique constraint on the short code:** the database is the final guard against duplicates, even if two requests collide.
- **Layered architecture:** controller, service and repository stay separate, so each is easy to test and change.

## Future improvements
- Link expiry
- QR code generation
- Rate limiting
- Unit and integration tests

## Author
Dharshan H N | [LinkedIn](https://linkedin.com/in/dharshan-h-n-1555aa279)
