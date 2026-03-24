# Clinic-Flow: AI Coding Agent Instructions

## Project Overview
Clinic-Flow is a full-stack clinic management system with a Spring Boot 3.5+ backend (Java 17) and React 19 frontend (Vite). It manages multi-role user authentication, provider registration, and admin workflows.

**Architecture:** Spring Boot REST API + React SPA  
**Current branch:** `clinician` (active development)  
**Port:** Backend 9090 (MySQL), Frontend 5173 (Vite dev server)

---

## Critical Architecture Patterns

### 1. Multi-Role User System
The system enforces role-based access control using enums (`com.cts.enums.Role`):
- **ADMIN** → System admin (default: `admin@clinicflow.com` / `admin123`, created by `AdminInitializer`)
- **PATIENT** → Immediate ACTIVE status on registration
- **CLINICIAN** / **CLINIC_MANAGER** / **FRONT_DESK** → Pending approval by admin before ACTIVE

Key file: `UserServiceImpl.register()` implements this logic—patients bypass approval, staff requires admin approval.

### 2. User Status Lifecycle
Enum `Status` defines: `ACTIVE`, `PENDING`, `REJECTED`
- Patients: `ACTIVE` immediately
- Staff: `PENDING` (awaiting admin `POST /admin/approve/{id}`)
- Rejected staff: `Status.REJECTED`

**Data flow:** Registration → `UserServiceImpl.register()` → sets status → stored in DB → Admin retrieves via `GET /admin/pending` → approves/rejects

### 3. Provider Entity (Separate from User)
`Provider` table links to `User` via `userId`:
- Used to store clinician-specific data (specialty, qualifications, session length)
- **Automatic creation on approval:** When admin approves a CLINICIAN or CLINIC_MANAGER user via `PUT /admin/approve/{id}`, `UserServiceImpl.approveUser()` automatically creates a Provider record with basic fields (userId, name, status="ACTIVE")
- **Manual sync endpoint:** `POST /providers/sync` → `UserService.syncExistingCliniciansToPro()` creates Provider records for any existing ACTIVE CLINICIAN/CLINIC_MANAGER users missing Provider entries (idempotent: skips if Provider already exists for that userId)

**When adding provider-related features:**
1. Update `Provider` entity with new fields (e.g., specialty, qualifications)
2. Add methods to `ProviderRepository` for custom queries
3. Update `ProviderServiceImpl` with business logic
4. Update `approveUser()` in `UserServiceImpl` to populate new Provider fields on approval
5. Call `POST /providers/sync` to backfill any missing Provider records

### 4. Frontend Auth State Management
- Auth state stored in `localStorage`: `userRole`, `userEmail`, `isLoggedIn`
- Login component parses server response string to extract role (e.g., "Admin successful" → ADMIN)
- Role-based UI rendering in `App.jsx`: Admin sees admin-panel link, Patient sees patient-portal, etc.
- Navigation: After login, role determines route (`/admin-panel`, `/patient-portal`, `/clinician-dashboard`, `/front-desk-portal`)

---

## Build & Deployment Commands

### Backend (Maven)
```bash
# Full build (from root, uses mvnw.cmd on Windows)
./mvnw.cmd clean install

# Run in dev mode (auto-reloads with spring-boot-devtools)
./mvnw.cmd spring-boot:run

# Run tests
./mvnw.cmd test
```

### Frontend (Vite + React)
```bash
cd clinicflow-frontend

# Install dependencies
npm install

# Dev server (localhost:5173)
npm run dev

# Build production
npm run build

# Lint
npm run lint
```

**Critical:** Backend CORS config (`WebConfig.java`) only allows `http://localhost:5173`. Update `allowedOrigins()` if deploying frontend elsewhere.

---

## Key Files & Their Roles

| File | Purpose | Critical Details |
|------|---------|-------------------|
| `src/main/java/com/cts/Service/UserServiceImpl.java` | Auth logic, role handling, approval workflow | `register()` method sets initial status; `approveUser()` / `rejectUser()` manage admin actions |
| `src/main/java/com/cts/Controller/AuthController.java` | Registration endpoint | `POST /auth/register` (no login endpoint here; see `UserController`) |
| `src/main/java/com/cts/Controller/AdminController.java` | Admin approval endpoints | `GET /admin/pending`, `PUT /admin/approve/{id}`, `PUT /admin/reject/{id}` |
| `src/main/java/com/cts/Controller/ProviderController.java` | Provider endpoints | `GET /providers`, `POST /providers/sync`, `PUT /providers/{providerId}`, `GET /providers/user/{userId}` for updates |
| `src/main/java/com/cts/util/AdminInitializer.java` | Bootstrap admin user on startup | Runs once; idempotent via email check |
| `src/main/java/com/cts/exception/GlobalExceptionHandler.java` | Global exception handling (NEW) | Maps custom exceptions to HTTP responses with proper status codes |
| `clinicflow-frontend/src/components/ClinicianDashboard.jsx` | Clinician profile & edit form (NEW) | Displays provider info, "Edit Clinician Information" button with modal form |
| `clinicflow-frontend/src/components/Login.jsx` | Auth UI + localStorage sync | Now returns/stores userId along with role; enables provider data retrieval |
| `application.properties` | DB config (MySQL localhost:3306) | Default creds: `root`/`root`; `spring.jpa.hibernate.ddl-auto=update` |

---

## Recent Improvements (Implemented)

### 1. Enhanced Error Handling
- **Custom Exception Classes:** Created `ResourceNotFoundException` (404), `DuplicateResourceException` (409), `UnauthorizedException` (401)
- **Global Exception Handler:** `GlobalExceptionHandler.java` maps exceptions to proper HTTP status codes and JSON error responses
- **Updated Services:** All service methods now throw specific exceptions instead of generic `RuntimeException`
- **Benefits:** Clients receive proper HTTP status codes and structured error messages for better error handling

### 2. Provider Update Endpoint
- **New endpoint:** `PUT /providers/{providerId}` allows updating specialty, qualifications, and defaultSessionLength
- **New DTO:** `ProviderUpdateRequest` handles update requests with null-safe field validation
- **Service method:** `ProviderServiceImpl.updateProvider()` applies partial updates (ignores null fields)
- **Example request:**
  ```json
  {
    "specialty": "Cardiology",
    "qualifications": "MD, Board Certified",
    "defaultSessionLength": 60
  }
  ```

### 3. Provider Sync Logging
- **SLF4J Integration:** Added logger to `UserServiceImpl`
- **Detailed logging:** `syncExistingCliniciansToPro()` now logs:
  - Summary: "Provider sync started" and "Provider sync completed. Created: X, Skipped: Y"
  - Details: Each provider creation/skip with userId, name, role
- **Example log output:**
  ```
  INFO UserServiceImpl - Starting Provider sync for existing ACTIVE CLINICIAN/CLINIC_MANAGER users
  DEBUG UserServiceImpl - Created Provider record for userId: 5, name: Dr. Smith, role: CLINICIAN
  DEBUG UserServiceImpl - Provider already exists for userId: 7, skipping
  INFO UserServiceImpl - Provider sync completed. Created: 1, Skipped: 1
  ```

### 4. Clinician Dashboard with Profile Editing
- **New Frontend Component:** `ClinicianDashboard.jsx` displays logged-in clinician's profile
- **Display existing info:** Shows name, specialty, qualifications, default session length, status
- **Edit button:** "Edit Clinician Information" opens modal form
- **Form validation:** Requires specialty and qualifications (session length optional)
- **Backend endpoint:** `GET /providers/user/{userId}` retrieves provider data by userId
- **Update endpoint:** `PUT /providers/{providerId}` saves updated information
- **Workflow:**
  1. Clinician logs in → userId stored in localStorage
  2. Dashboard fetches provider data via GET endpoint
  3. Clinician clicks "Edit" → modal form appears
  4. Enters specialty, qualifications, session length
  5. Submits → PUT request updates provider table
- **Enhanced Login Response:** New `LoginResponse` DTO returns userId, email, name, role for frontend storage

---

### Add New Role-Based Feature
1. Add endpoint to appropriate controller (e.g., `UserController`, `ProviderController`)
2. Implement logic in service layer (`UserServiceImpl`, `ProviderServiceImpl`)
3. Update frontend navigation in `App.jsx` to conditionally show link (check `userRole` from localStorage)
4. Add component for the new page in `clinicflow-frontend/src/components/`

**Example:** Adding a "Reports" feature for admins would involve:
- `ReportController.java` with `GET /reports/...`
- `ReportService.java` with business logic
- Frontend: Add link to `App.jsx` (only if `userRole === 'ADMIN'`)

### Approve/Reject Staff Registration Workflow
1. Admin logs in (sees admin-panel)
2. `GET /admin/pending` fetches users with `Status.PENDING`
3. Admin clicks approve → `PUT /admin/approve/{id}` → status changes to `ACTIVE`
4. **For CLINICIAN/CLINIC_MANAGER:** `approveUser()` automatically creates a Provider record (userId, name, status="ACTIVE")
5. Approved user can now log in; their Provider record is ready for specialty/qualification updates

### Provider Sync Workflow
**Use case:** Backfill Provider records for existing CLINICIAN/CLINIC_MANAGER users (e.g., after schema update)
1. Call `POST /providers/sync` endpoint
2. `syncExistingCliniciansToPro()` iterates all ACTIVE CLINICIAN/CLINIC_MANAGER users
3. For each user, checks if Provider record exists via `providerRepository.findByUserId(userId)`
4. Creates Provider record if missing (skips if exists - idempotent)
5. Returns success; logs progress to understand coverage

**Note:** This is a batch operation; typically run once after env setup or schema changes, not per-request.

### Provider Table Lifecycle
**When is the table created?**
- **Automatically on first backend startup** via Hibernate DDL (Spring Data JPA)
- Configuration: `spring.jpa.hibernate.ddl-auto=update` in `application.properties`
- No manual SQL scripts needed

**Table structure (auto-generated from `Provider.java` entity):**
```sql
CREATE TABLE provider (
  provider_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL UNIQUE,
  name VARCHAR(50) NOT NULL,
  specialty VARCHAR(100),          -- nullable, populated via PUT endpoint
  qualifications VARCHAR(100),     -- nullable, populated via PUT endpoint
  default_session_length INT,      -- nullable, populated via PUT endpoint
  status VARCHAR(50) NOT NULL,
  FOREIGN KEY (user_id) REFERENCES users(id)
);
```

**Field population timeline:**
1. **On clinician/manager approval:** `provider_id`, `user_id`, `name`, `status` auto-filled by `approveUser()`
2. **On manual update:** `specialty`, `qualifications`, `defaultSessionLength` filled via `PUT /providers/{providerId}`
3. **Sync operation:** `POST /providers/sync` backfills missing Provider records (same as approval)

### Debug Auth Issues
- Check `application.properties`: DB must be running, credentials correct
- `AdminInitializer` logs default admin credentials to console on startup
- Frontend: Inspect `localStorage` in browser DevTools to see stored role/email
- Login response parsing: Update Login component if server response format changes

---

## Testing & Validation

**Unit Tests:** `src/test/java/com/cts/ClinicflowApplicationTests.java`  
Run: `./mvnw.cmd test`

**Integration Testing (Manual):**
1. Start MySQL, backend (`./mvnw.cmd spring-boot:run`), frontend (`npm run dev`)
2. Register as patient → should be ACTIVE immediately
3. Register as clinician → should be PENDING
4. Admin approves clinician → status changes to ACTIVE, Provider record auto-created
5. Clinician can now log in

### Database Schema Creation (Automatic)
The `provider` table is **automatically created on first backend startup** via Hibernate DDL:
- **Configuration:** `spring.jpa.hibernate.ddl-auto=update` in `application.properties`
- **Behavior:** Hibernate scans `@Entity` classes and creates/updates tables on application start
- **Table structure:** Generated from `Provider.java` entity with columns: `provider_id`, `user_id`, `name`, `specialty`, `qualifications`, `default_session_length`, `status`
- **Nullable fields:** `specialty`, `qualifications`, `defaultSessionLength` are nullable (populated on first use or via `PUT /providers/{providerId}`)
- **No manual SQL needed:** Just start the app and the table appears in MySQL `clinicflow` database

---

## Project-Specific Conventions

- **DTOs:** Minimal; only `RegisterRequest.java` exists. Use Entity directly in responses (may need improvement for larger features).
- **Enums:** Store as strings in DB (`@Enumerated(EnumType.STRING)`).
- **Repositories:** Extend `JpaRepository`; custom queries use method names (e.g., `findByEmail()`, `findByStatus()`).
- **CORS:** Hardcoded to localhost:5173. Update `WebConfig.addCorsMappings()` for new origins.
- **Frontend routing:** All routes defined in `App.jsx` `<Routes>`. Add new routes there with conditional role checks.

---

## Known Gaps & Future Considerations

- **No password hashing:** `AdminInitializer` and `UserServiceImpl` store passwords in plaintext. Integrate BCrypt before production.
- **No JWT/session tokens:** Auth relies on response string parsing + localStorage. Implement token-based auth for security.
