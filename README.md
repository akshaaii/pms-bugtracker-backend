# CSE PMS — Bug Tracker Backend (Spring Boot)

This is the backend for the Bug Tracker module, implementing the API
spec we defined earlier, built on top of the Oracle DB tables you
already created.

## Before you run it

1. **Run the migration** in SQL Developer first:
   `src/main/resources/db/migration_add_version_column.sql`
   This adds a `version_num` column to `bugs`, needed for safe
   concurrent editing (explained below).

2. **Set your DB password.** Open `src/main/resources/application.properties`
   and either:
   - replace `your_password_here` directly, OR (better)
   - set an environment variable before running:
     ```
     set DB_PASSWORD=your_actual_oracle_password
     ```
   Never commit your real password into a file that goes to GitHub.

3. **Run it:**
   ```
   mvn spring-boot:run
   ```
   Or open the project in IntelliJ and run `BugTrackerApplication.java`.

4. The API will be live at `http://localhost:8080/bug_tracker/api/...`

## A note on the session/login piece

You told your mentor login isn't needed here because this module sits
inside the larger ERP, and the logged-in user's identity comes from the
session. `SessionService.java` is written around that assumption — it
reads an `employeeId` from the HTTP session and looks up their role from
the `employees` table on every request.

**The exact session attribute name (`LOGGED_IN_EMPLOYEE_ID`) is a
placeholder.** Once the ERP/SSO team defines how their session actually
exposes the logged-in user, that's the only place you'll need to update
— everything else in the app reads identity through `SessionService`,
never directly.

For local testing without a real SSO in front of it, you can fake a
session in a quick test controller, e.g.:
```java
request.getSession(true).setAttribute("LOGGED_IN_EMPLOYEE_ID", "EMP-101");
```

## How this addresses the problems we talked about

| Problem discussed | Where it's handled |
|---|---|
| SQL Injection | All queries use Spring Data JPA named parameters (`BugRepository`) — never string concatenation |
| XSS | `InputSanitizer.java` HTML-encodes every free-text field before it's stored |
| Unintended status jumps (OPEN → CLOSED) | `BugStatus.java` defines valid transitions; `BugService` rejects anything not in that map |
| Wrong role setting a status | `BugStatus.isAllowedForRole()` — testers and developers each have their own allowed status list |
| Developer seeing other developers' bugs | `BugService.getAllBugs()` force-overrides the assignee filter to the session user's own ID when role is Sr. Developer |
| Editing someone else's bug | `updateBug()` checks `reportedBy` equals the session user |
| Two people editing the same bug | `@Version` field on `Bug` entity + `OptimisticLockingFailureException` handling — second save gets a clear 409 error instead of silently overwriting |
| Double-submission of the same bug | `existsPossibleDuplicate()` check in `createBug()` — blocks identical title+project+module submitted within 60 seconds |
| Reopening a non-resolved bug | `reopenBug()` explicitly checks current status is `RESOLVED` |
| Reassigning to a non-developer / to self | `reassignBug()` validates the new assignee's role and that it isn't the same person |
| Large file uploads | Checked in both `application.properties` (5MB limit) and `FileStorageService` (defense in depth) |
| Wrong file type uploads | `FileStorageService` checks both file extension AND actual content-type |
| Filename collisions overwriting files | Every uploaded file gets a UUID + timestamp prefix |
| Path traversal in uploaded filenames | Filenames are sanitized and the final path is verified to stay inside the upload directory |
| No error messages reaching frontend | `GlobalExceptionHandler` converts every exception into a consistent `{ success, errorCode, message }` JSON response |
| Leaking stack traces / internals | The catch-all handler never returns raw exception details to the client |
| No pagination (loading entire table) | `getAllBugs()` always paginates, page size capped at 100 even if a caller requests more |
| Too many DB round trips per bug | `toFullResponse()` batches comments/activity/screenshots per bug; list view (`BugSummaryResponse`) deliberately excludes heavy fields |
| API abuse / no rate limiting | `RateLimitFilter` caps each session to 100 requests/minute |
| CSRF | Wired up in `SecurityConfig` (currently disabled for local dev — see TODO comment, must be enabled before production) |
| Bug ID collisions | `IdGenerator` uses `AtomicInteger`, safe under concurrent requests on a single instance |
| Audit trail of every change | `bug_activity_log` is written to from the service layer on every create/edit/status-change/reassign/reopen — paired with the DB triggers you already built for defense in depth |

## What's intentionally NOT done yet (flagged, not forgotten)

- **Real authentication/SSO integration** — waiting on the ERP team's session contract, as discussed with your mentor.
- **CSRF fully enabled** — disabled for now so you can test easily with Postman/React dev server; must be turned on before production.
- **Multi-instance deployment concerns** (shared rate-limit store, DB-sequence-based IDs instead of in-memory counters) — only matters once you deploy more than one instance of this app.
- **CI/CD pipeline** — separate task, as discussed conceptually earlier.

## Project structure

```
src/main/java/com/cse/bugtracker/
├── BugTrackerApplication.java       (entry point)
├── entity/                          (JPA entities — map 1:1 to your Oracle tables)
├── repository/                      (Spring Data JPA repositories)
├── dto/                             (request/response objects matching the API spec)
├── service/                         (business logic + all validation)
├── controller/                      (REST endpoints — thin, just call services)
├── security/                        (session resolution)
├── exception/                       (custom exceptions + global handler)
├── util/                            (input sanitizer, ID generator)
└── config/                          (CORS, security, rate limiting)
```
