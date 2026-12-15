# NIS Frontend

Server-side rendered web interface for the **Network Inventory Backend**.
It provides a login page, a table of network sites with pagination and filters,
and a dashboard that shows all equipment of a selected site
(Router > Shelf > Slot > Card).

The frontend is a standalone Spring Boot application. It has no database and
talks to the backend only through its REST API.

## Technologies

- Java 21, Spring Boot 3.5, Maven
- Spring MVC and Thymeleaf (server-side rendering)
- Spring Security (form login, session-based)
- Spring `RestClient` for calls to the backend API
- Bootstrap 5 (loaded from a CDN)
- JUnit 5, Mockito, MockMvc, `MockRestServiceServer`

## Architecture

```
Browser  ->  NIS Frontend (port 8081)  ->  Network Inventory Backend (port 8080)  ->  Database
```

The browser communicates only with the frontend. For every page the frontend
calls the backend REST API, converts the JSON into DTOs and renders the HTML
with Thymeleaf.

```
controller   handles browser requests and picks the Thymeleaf view
service      frontend logic (paging, filters, building the dashboard)
client       BackendClient: the only class that calls the backend API
dto          response DTOs from the backend and the SiteDashboard view model
security     BackendUser and the authentication provider
config       RestClient and Spring Security configuration
```

## Getting started

### Prerequisites

- JDK 21
- A running instance of the Network Inventory Backend (default: `http://localhost:8080`)

### Run

Start the backend first, then from the project root:

```
./mvnw spring-boot:run
```

On Windows PowerShell use `.\mvnw.cmd spring-boot:run`. Make sure `JAVA_HOME`
points to a JDK 21. The application starts on **http://localhost:8081**.

### Run the tests

```
./mvnw test
```

The tests do not need a running backend.

## Configuration

Settings are in `src/main/resources/application.properties`:

| Property | Default | Description |
|---|---|---|
| `server.port` | `8081` | Port of the frontend (the backend uses 8080) |
| `nis.backend.base-url` | `http://localhost:8080` | Base URL of the backend API |
| `server.servlet.session.timeout` | `30m` | Idle time after which a session expires |

Any property can be overridden with an environment variable, for example
`NIS_BACKEND_BASE_URL` or `SERVER_PORT`.

## Login

Open http://localhost:8081 and sign in with a user of the backend. There are no
separate frontend accounts: the credentials are validated by the backend, so use
the username and password configured for the backend (see its README).
Credentials must never be committed to this repository.


## Features

- **Login** against the backend, with a session on the frontend. Pages other
  than the login page require authentication.
- **Sites table** with Site Code, Name, City, Address and Status, pagination
  and filters by Status and City.
- **Site dashboard** with the site details and all its equipment as a
  collapsible hierarchy: Router > Shelf > Slot > Card. Missing equipment
  (no routers, no shelves, a slot without a card) is shown as an empty state,
  not as an error.
- **Colored status badges** for sites, routers, shelves, slots and cards.
- **Error pages** instead of stack traces: backend not found (404), backend
  unavailable (503), unexpected backend response (502). An expired backend
  login ends the session and returns to the login page.

## Security

The backend uses stateless HTTP Basic authentication and has no login endpoint,
so the frontend works as follows:

1. The login form is validated with a protected backend request
   (`GET /api/v1/sites?size=1`): 200 means valid credentials, 401 means invalid.
2. On success the username and password are kept **only in the server-side
   session**. The browser receives only the `JSESSIONID` cookie and never talks
   to the backend directly.
3. Every backend request is sent with the credentials of the logged-in user.
   There is no shared technical account.

Measures:

- Sessions expire after 30 minutes of inactivity and are not persisted to disk
  (`server.servlet.session.persistent=false`).
- The session id travels only in a cookie that is `HttpOnly` and `SameSite=Lax`.
- CSRF protection is enabled; logout is a POST request.
- Logout invalidates the session (and with it the stored password) and deletes
  the cookie.
- Credentials are never written to logs, HTML or JavaScript.

**HTTPS:** the credentials are sent to the backend on every request, so in a
real environment the connection to the backend (and to this application) must
use HTTPS.

**Possible improvement:** token-based authentication would avoid keeping the
password in the session. It requires support in the backend.

## Notes and limitations

- The City filter is an exact match (not case-sensitive): `sofia` finds `Sofia`,
  but `Sof` does not. The backend has no endpoint that lists cities, so the
  filter is a text field.
- Bootstrap is loaded from a CDN, so the pages need internet access to be styled.
- Roles are out of scope: the backend does not expose them through its API.