# OAuth2 + Spring Security — Self-Contained Demo

A hands-on project to **understand OAuth2 with Spring Security** by running the three
OAuth2 roles together on your own machine — no Google/GitHub account or internet needed.

```
┌──────────────┐   1. redirect to log in        ┌────────────────────────┐
│              │ ─────────────────────────────► │  Authorization Server  │
│    Client    │                                │       (port 9000)      │
│  (port 8080) │ ◄───────────────────────────── │  login + consent +     │
│              │   2. redirect back w/ "code"   │  issues JWT tokens     │
│              │                                └────────────────────────┘
│              │   3. exchange code → access token (JWT)   ▲
│              │ ─────────────────────────────────────────┘
│              │
│              │   4. call API with "Authorization: Bearer <JWT>"
│              │ ─────────────────────────────► ┌────────────────────────┐
│              │ ◄───────────────────────────── │    Resource Server     │
└──────────────┘   5. JSON (token was valid)    │      (port 8090)       │
                                                │  validates the JWT     │
                                                └────────────────────────┘
```

## The three roles (the core mental model)

| Module | Port | Role | Responsibility |
|--------|------|------|----------------|
| `authorization-server` | 9000 | **Authorization Server** | Authenticates the user, shows the consent screen, mints & signs JWT access/ID tokens, publishes its public keys (JWKS). |
| `resource-server` | 8090 | **Resource Server** | A protected API. Trusts no passwords — only validates the JWT (signature, issuer, expiry, scope). |
| `client` | 8080 | **Client** | The app the user visits. Delegates login to the auth server, then uses the access token to call the API. |

## The OAuth2 Authorization Code flow, step by step

1. You open `http://localhost:8080`. The client requires login, so Spring redirects your
   browser to the authorization server's `/oauth2/authorize` endpoint.
2. The auth server shows a **login form** → log in as `user` / `password`.
3. It then shows a **consent screen** listing the scopes the client asked for
   (`openid`, `profile`, `read`). You approve.
4. The auth server redirects back to the client's callback
   (`/login/oauth2/code/demo-client`) with a short-lived **authorization code**.
5. Behind the scenes the client calls the auth server's `/oauth2/token` endpoint,
   proving its identity (`demo-client` / `secret`) and swapping the code for an
   **access token (a JWT)** and an **ID token**.
6. You land back on the client's home page, now logged in. Click **GET /messages**.
7. The client attaches `Authorization: Bearer <access token>` and calls the resource
   server. The resource server verifies the JWT against the auth server's public keys,
   checks it has the `read` scope, and returns JSON.

## Prerequisites

- **JDK 21** (`java -version` should show 21)
- **Maven** — either your own `mvn`, or just use the bundled wrapper `./mvnw` (`mvnw.cmd` on Windows)
- That's it. No database, no Docker, no external OAuth provider.

## Build

```bash
mvn clean install          # or: ./mvnw clean install   (mvnw.cmd on Windows)
```

## Run (three terminals — order matters)

Start the **authorization server first**, because the other two fetch its public keys
on startup.

```bash
# Terminal 1 — authorization server (start this FIRST)
cd authorization-server && mvn spring-boot:run

# Terminal 2 — resource server
cd resource-server && mvn spring-boot:run

# Terminal 3 — client
cd client && mvn spring-boot:run
```

Then open **http://localhost:8080** and log in with:

```
username: user
password: password
```

## Things to actually look at (this is where the learning happens)

- **Decode a token.** Add some logging or copy the access token and paste it into
  https://jwt.io to see its claims (`iss`, `sub`, `scope`, `exp`).
- **The discovery document:** open
  http://localhost:9000/.well-known/openid-configuration — this is how the client and
  resource server learn all the endpoint URLs from just the `issuer-uri`.
- **The public keys (JWKS):** http://localhost:9000/oauth2/jwks — the keys the resource
  server uses to verify signatures.
- **Scopes → authorities:** in `resource-server`, change `hasAuthority("SCOPE_read")` to
  require a scope the token doesn't have and watch the call get rejected with `403`.
- **Stateless vs session:** the resource server keeps no session; the client and auth
  server do (with deliberately different cookie names — see the comments in their
  `application.yml`, since cookies on `localhost` are shared across ports).

## Where to look in the code

| Concept | File |
|---------|------|
| Registering a client, signing keys, OIDC, issuer | `authorization-server/.../config/AuthorizationServerConfig.java` |
| The login form + in-memory user | `authorization-server/.../config/DefaultSecurityConfig.java` |
| Validating JWTs + requiring a scope | `resource-server/.../config/ResourceServerSecurityConfig.java` |
| `oauth2Login()` + `oauth2Client()` | `client/.../config/ClientSecurityConfig.java` |
| Using the access token to call the API | `client/.../web/HomeController.java` |
| Client credentials / scopes / provider | `client/src/main/resources/application.yml` |

## ⚠️ Demo shortcuts (do NOT copy to production)

- Plain-text secrets/passwords (`{noop}...`), an in-memory user and client.
- A new signing key is generated on every restart, so tokens don't survive a restart.
- Everything on `http://localhost`. Real deployments must use HTTPS and persisted keys.
