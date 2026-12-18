# GymPro 🏋️

Εφαρμογή διαχείρισης γυμναστηρίου: πακέτα και συνδρομές μελών, πρόγραμμα ομαδικών μαθημάτων,
κρατήσεις θέσεων και σημείωση παρουσιών.

Τελική εργασία του **Coding Factory 10** (ΟΠΑ) · Γρηγόρης Σιριτούδης

---

## Περιεχόμενα

1. [Λειτουργίες ανά ρόλο](#λειτουργίες-ανά-ρόλο)
2. [Τεχνολογίες](#τεχνολογίες)
3. [Αρχιτεκτονική](#αρχιτεκτονική)
4. [Domain model](#domain-model)
5. [Επιχειρησιακοί κανόνες](#επιχειρησιακοί-κανόνες)
6. [Ασφάλεια](#ασφάλεια)
7. [Εγκατάσταση και εκτέλεση (build)](#εγκατάσταση-και-εκτέλεση-build)
8. [Tests](#tests)
9. [Deploy](#deploy)
10. [REST API](#rest-api)

---

## Λειτουργίες ανά ρόλο

| Ρόλος | Τι μπορεί να κάνει |
|---|---|
| **Επισκέπτης** | Βλέπει το πρόγραμμα μαθημάτων και τα πακέτα συνδρομής, κάνει εγγραφή |
| **MEMBER** (μέλος) | Κλείνει και ακυρώνει θέσεις σε μαθήματα, βλέπει τις κρατήσεις και τις συνδρομές του |
| **TRAINER** | Βλέπει τα μαθήματά του και τις κρατήσεις τους, σημειώνει παρουσίες |
| **ADMIN** | Διαχειρίζεται πακέτα, είδη μαθημάτων, πρόγραμμα, συνδρομές μελών και λογαριασμούς trainer |

---

## Τεχνολογίες

| Επίπεδο | Τεχνολογίες |
|---|---|
| Backend | Java 21, Spring Boot 4.2, Spring Web MVC, Spring Data JPA (Hibernate), Bean Validation, Lombok |
| Ασφάλεια | Spring Security, JWT (JJWT 0.13, HS512), BCrypt |
| Βάση δεδομένων | PostgreSQL 18 |
| Τεκμηρίωση API | springdoc-openapi (Swagger UI) |
| Tests | JUnit 5, Mockito, AssertJ, Postman |
| Frontend | React 19, React Router 7, Vite 7 (JavaScript) |
| Build | Maven (backend), npm (frontend) |

---

## Αρχιτεκτονική

Πολυεπίπεδη αρχιτεκτονική (layered architecture). Κάθε επίπεδο μιλά μόνο με το αμέσως επόμενο.

```mermaid
flowchart LR
    Browser["React SPA<br/>(Vite, :5173)"] -- "HTTP + JSON<br/>Authorization: Bearer JWT" --> Filter

    subgraph Backend["Spring Boot (:8080)"]
        Filter["JwtAuthenticationFilter<br/>+ SecurityConfig"] --> Controllers["REST Controllers<br/>(rest)"]
        Controllers --> Services["Services<br/>(service) — κανόνες"]
        Services --> Repos["Repositories<br/>(repository) — Spring Data JPA"]
        Services -. "DTO ⇄ Entity" .- Mapper["Mapper"]
        Controllers -. "σφάλματα" .- Handler["GlobalExceptionHandler"]
    end

    Repos --> DB[("PostgreSQL")]
```

| Πακέτο | Ευθύνη |
|---|---|
| `model` | Entities του domain (JPA). Ο πίνακας κάθε entity παράγεται από το model (`ddl-auto=update`) |
| `repository` | Πρόσβαση στη βάση: derived queries (`findBy…`, `existsBy…`) και JPQL (`@Query`) |
| `service` | Η επιχειρησιακή λογική και οι κανόνες, σε interfaces (`I…Service`) και υλοποιήσεις (`…ServiceImpl`) |
| `rest` | REST controllers: HTTP ⇄ DTOs, κωδικοί απάντησης (201, 204 κ.λπ.) |
| `dto` | Records για είσοδο (`…InsertDTO`, με Bean Validation) και έξοδο (`…ReadOnlyDTO`) |
| `mapper` | Μετατροπή Entity ⇄ DTO (τα entities δεν φεύγουν ποτέ από το API) |
| `security` | JWT (`JwtService`), φίλτρο, `CustomUserDetailsService`, έλεγχος ιδιοκτησίας (`OwnershipGuard`) |
| `core` | Enums, exceptions, `GlobalExceptionHandler`, ρυθμίσεις (`SecurityConfig`, `OpenApiConfig`, `PasswordConfig`, `AdminInitializer`) |

Το frontend (φάκελος `frontend/`) ακολουθεί την ίδια λογική:

| Φάκελος | Ευθύνη |
|---|---|
| `src/api/client.js` | Όλες οι κλήσεις στο API, προσθέτει αυτόματα το JWT, μετατρέπει τα σφάλματα σε `ApiError` |
| `src/context/AuthContext.jsx` | Ο συνδεδεμένος χρήστης (token στο `localStorage`, έλεγχος λήξης) |
| `src/components/` | Επαναχρησιμοποιούμενα components (`Navbar`, `ProtectedRoute`, `Alert`, …) |
| `src/pages/` | Σελίδες ανά ρόλο: δημόσιες, `member/`, `trainer/`, `admin/` |

---

## Domain model

```mermaid
erDiagram
    USER ||--o{ MEMBERSHIP : "έχει (MEMBER)"
    MEMBERSHIP_PLAN ||--o{ MEMBERSHIP : "βάσει"
    CLASS_TYPE ||--o{ CLASS_SESSION : "είδος"
    USER ||--o{ CLASS_SESSION : "διδάσκει (TRAINER)"
    USER ||--o{ BOOKING : "κάνει (MEMBER)"
    CLASS_SESSION ||--o{ BOOKING : "περιέχει"

    USER {
        bigint id
        string username
        string email
        string password_hash
        string role
    }
    MEMBERSHIP_PLAN {
        bigint id
        string name
        int duration_days
        decimal price
        boolean active
    }
    MEMBERSHIP {
        bigint id
        date start_date
        date end_date
        string status
    }
    CLASS_TYPE {
        bigint id
        string name
        int duration_minutes
    }
    CLASS_SESSION {
        bigint id
        datetime start_time
        datetime end_time
        int capacity
        string room
    }
    BOOKING {
        bigint id
        string status
    }
```

Όλα τα entities κληρονομούν από το `AbstractEntity` (`id`, `createdAt`, `updatedAt`).
Οι σχέσεις είναι μονόδρομες `@ManyToOne(fetch = LAZY)`.

Μέρος της λογικής βρίσκεται μέσα στα ίδια τα entities (DDD):
`Membership.coversDate(date)` και `Booking.canBeCancelled(now)`.

---

## Επιχειρησιακοί κανόνες

| # | Κανόνας | Πού ελέγχεται |
|---|---|---|
| 1 | Όχι κράτηση σε μάθημα που έχει ήδη ξεκινήσει | `BookingServiceImpl` |
| 2 | Όχι κράτηση όταν το μάθημα είναι γεμάτο | `BookingServiceImpl` |
| 3 | Μία ενεργή κράτηση ανά μέλος ανά μάθημα | `BookingServiceImpl` |
| 4 | Ακύρωση κράτησης έως 2 ώρες πριν από την έναρξη | `Booking.canBeCancelled()` |
| 5 | Ο trainer δεν έχει μαθήματα που επικαλύπτονται | `ClassSessionServiceImpl` (JPQL `countTrainerOverlapping`) |
| 6 | Για κράτηση χρειάζεται ενεργή συνδρομή που καλύπτει την ημερομηνία του μαθήματος | `Membership.coversDate()` |
| 7 | Ένα μέλος δεν έχει δύο ενεργές συνδρομές που επικαλύπτονται | `MembershipServiceImpl` (JPQL `countOverlapping`) |
| 8 | `endDate = startDate + διάρκεια πακέτου − 1` (υπολογίζεται αυτόματα) | `MembershipServiceImpl` |

Τα σφάλματα επιστρέφονται πάντα σε ενιαία μορφή JSON από τον `GlobalExceptionHandler`:

```json
{ "code": "BookingRuleViolation", "message": "Το μάθημα είναι γεμάτο", "timestamp": "2026-12-18T19:00:00" }
```

| Exception | HTTP |
|---|---|
| `AppObjectNotFoundException` | 404 |
| `AppObjectAlreadyExistsException`, `AppBusinessRuleException` | 409 |
| `AppObjectInvalidArgumentException`, validation (`@Valid`) | 400 |
| Λάθος στοιχεία σύνδεσης / χωρίς token | 401 |
| `AppObjectNotAuthorizedException`, λάθος ρόλος | 403 |

---

## Ασφάλεια

- **Authentication:** `POST /api/auth/login` → JWT (HS512, λήξη σε 24 ώρες). Κάθε επόμενο αίτημα στέλνει
  `Authorization: Bearer <token>`. Ο server είναι **stateless** (καμία session).
- **Κωδικοί:** αποθηκεύονται μόνο ως BCrypt hash.
- **Authorization ανά ρόλο** στο `SecurityConfig` (π.χ. μόνο ADMIN δημιουργεί πακέτα, μόνο MEMBER κλείνει θέση).
- **Ιδιοκτησία δεδομένων:** το μέλος μιας κράτησης προκύπτει από το token και όχι από το σώμα του αιτήματος.
  Ένα μέλος βλέπει και ακυρώνει μόνο τα δικά του (`OwnershipGuard`).
- **Μυστικά εκτός κώδικα:** ο κωδικός της βάσης, το κλειδί του JWT και ο κωδικός του αρχικού admin
  διαβάζονται από μεταβλητές περιβάλλοντος. Το repository δεν περιέχει κανένα μυστικό.
- **Frontend:** το `ProtectedRoute` και τα μενού ανά ρόλο βελτιώνουν την εμπειρία του χρήστη. Η πραγματική
  προστασία είναι πάντα στο backend.

---

## Εγκατάσταση και εκτέλεση (build)

### Προαπαιτούμενα

- JDK 21
- PostgreSQL (δοκιμασμένο με την 18)
- Node.js 20 ή νεότερο (μαζί με το npm)
- (προαιρετικά) IntelliJ IDEA, Postman

### 1. Βάση δεδομένων

Δημιουργήστε μια κενή βάση με όνομα `gympro`, π.χ. στο pgAdmin ή με:

```sql
CREATE DATABASE gympro;
```

Οι πίνακες δημιουργούνται **αυτόματα** από το domain model στην πρώτη εκκίνηση.

### 2. Μεταβλητές περιβάλλοντος

| Μεταβλητή | Υποχρεωτική | Περιγραφή |
|---|---|---|
| `DB_PASSWORD` | ναι | Ο κωδικός του χρήστη `postgres` |
| `JWT_SECRET` | ναι | Κλειδί υπογραφής JWT: τυχαία bytes σε Base64, τουλάχιστον 32 bytes (προτείνονται 64) |
| `ADMIN_PASSWORD` | στην πρώτη εκκίνηση | Κωδικός του αρχικού λογαριασμού `admin` (με κεφαλαίο, πεζό, ψηφίο, ≥ 8 χαρακτήρες) |
| `CORS_ALLOWED_ORIGINS` | όχι | Διευθύνσεις του frontend (προεπιλογή `http://localhost:5173`) |

Στα Windows (PowerShell), ως μεταβλητές χρήστη:

```powershell
# Κωδικός της βάσης (βάλτε τον δικό σας στη θέση του <...>)
[Environment]::SetEnvironmentVariable("DB_PASSWORD", "<κωδικός postgres>", "User")

# Τυχαίο κλειδί 64 bytes για το JWT (δεν εμφανίζεται στην οθόνη)
$bytes = New-Object byte[] 64
[System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
[Environment]::SetEnvironmentVariable("JWT_SECRET", [Convert]::ToBase64String($bytes), "User")

# Κωδικός του αρχικού admin
[Environment]::SetEnvironmentVariable("ADMIN_PASSWORD", "<κωδικός admin>", "User")
```

Στο Linux / macOS:

```bash
export DB_PASSWORD='<κωδικός postgres>'
export JWT_SECRET="$(openssl rand -base64 64 | tr -d '\n')"
export ADMIN_PASSWORD='<κωδικός admin>'
```

> Μετά τον ορισμό τους κλείστε και ξανανοίξτε το τερματικό ή το IntelliJ, ώστε να «δουν» τις νέες μεταβλητές.

### 3. Backend

Από τον κεντρικό φάκελο του project:

```bash
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

ή από το IntelliJ: ▶️ στην κλάση `GymproApplication`.

- API: <http://localhost:8080>
- Swagger UI: <http://localhost:8080/swagger-ui.html> (κουμπί **Authorize** για το JWT)

Στην πρώτη εκκίνηση δημιουργείται ο χρήστης **`admin`** με τον κωδικό του `ADMIN_PASSWORD`.

### 4. Frontend

```bash
cd frontend
npm install
npm run dev
```

Η εφαρμογή ανοίγει στο <http://localhost:5173>. Για άλλη διεύθυνση backend, αντιγράψτε το
`frontend/.env.example` σε `frontend/.env.local` και αλλάξτε το `VITE_API_URL`.

### Γρήγορη δοκιμή

1. Σύνδεση ως `admin` → **Είδη μαθημάτων**, **Πακέτα**, **Μέλη & συνδρομές** (δημιουργία trainer) → **Μαθήματα** (νέο μάθημα)
2. Εγγραφή νέου μέλους από τη σελίδα **Εγγραφή**
3. Ως `admin`: **Μέλη & συνδρομές** → επιλογή του μέλους → νέα συνδρομή
4. Ως μέλος: **Πρόγραμμα** → **Κράτηση**, μετά **Οι κρατήσεις μου** → **Ακύρωση**
5. Ως trainer: **Τα μαθήματά μου** → κρατήσεις και σημείωση παρουσίας (αφού ξεκινήσει το μάθημα)

---

## Tests

### Unit tests (JUnit 5, Mockito, AssertJ)

```bash
./mvnw test
```

| Κλάση | Τι ελέγχει |
|---|---|
| `service/BookingServiceImplTest` | Κανόνες 1, 2, 3, 4, 6, έλεγχος ιδιοκτησίας στην ακύρωση |
| `service/MembershipServiceImplTest` | Κανόνες 7 και 8, ανενεργό πακέτο, ρόλος |
| `service/ClassSessionServiceImplTest` | Κανόνας 5, υπολογισμός `endTime`, ρόλος trainer |
| `model/MembershipTest`, `model/BookingTest` | Οριακές τιμές των domain methods |
| `GymproApplicationTests` | Η εφαρμογή ξεκινά με όλο το context (χρειάζεται βάση και μεταβλητές) |

Τα services ελέγχονται απομονωμένα: τα repositories είναι mocks, άρα δεν χρειάζεται βάση.

### Integration tests (Postman)

Το αρχείο `postman/GymPro.postman_collection.json` περιέχει **26 αιτήματα με 53 ελέγχους**
(authentication, 401/403, όλοι οι κανόνες, ιδιοκτησία δεδομένων).

1. Με το backend σε λειτουργία, στο Postman: **Import** → το αρχείο της collection
2. Στις **Variables** της collection ορίστε το `adminPassword` (κωδικός του admin)
3. **Run** → **Start run**

Κάθε εκτέλεση δημιουργεί δικά της δεδομένα (με μοναδικό `runId`), οπότε μπορεί να τρέξει όσες φορές θέλουμε.
Το token του login αποθηκεύεται αυτόματα σε μεταβλητή και χρησιμοποιείται στα επόμενα αιτήματα.

Εναλλακτικά από τη γραμμή εντολών:

```bash
npx newman run postman/GymPro.postman_collection.json --env-var adminPassword=<κωδικός admin>
```

---

## Deploy

### Backend: εκτελέσιμο JAR

```bash
./mvnw clean package
java -jar target/gympro-0.0.1-SNAPSHOT.jar
```

Στον server ορίζονται οι ίδιες μεταβλητές περιβάλλοντος, μαζί με το `CORS_ALLOWED_ORIGINS` με τη
διεύθυνση του frontend (π.χ. `https://gympro.example.com`). Για άλλη βάση, οι ρυθμίσεις του Spring
αλλάζουν επίσης με μεταβλητές, π.χ. `SPRING_DATASOURCE_URL=jdbc:postgresql://db-host:5432/gympro`.

### Frontend: στατικά αρχεία

```bash
cd frontend
VITE_API_URL=https://api.gympro.example.com npm run build
```

Ο φάκελος `frontend/dist` περιέχει στατικά αρχεία (HTML, JS, CSS) που σερβίρονται από οποιονδήποτε
web server (Nginx, Apache) ή υπηρεσία στατικών sites. Επειδή είναι Single Page Application, ο server
πρέπει να επιστρέφει το `index.html` για κάθε άγνωστη διαδρομή (π.χ. στο Nginx: `try_files $uri /index.html;`).

---

## REST API

Η πλήρης τεκμηρίωση, με δυνατότητα δοκιμής, βρίσκεται στο Swagger UI. Συνοπτικά:

| Μέθοδος | Endpoint | Πρόσβαση |
|---|---|---|
| POST | `/api/auth/register` | δημόσιο |
| POST | `/api/auth/login` | δημόσιο |
| GET | `/api/plans` (`?activeOnly=true`), `/api/plans/{id}` | δημόσιο |
| POST, PUT, PATCH | `/api/plans`, `/api/plans/{id}`, `/api/plans/{id}/deactivate` | ADMIN |
| GET | `/api/class-types`, `/api/class-types/{id}` | δημόσιο |
| POST, PUT, DELETE | `/api/class-types`, `/api/class-types/{id}` | ADMIN |
| GET | `/api/sessions` (`?from=&to=`), `/api/sessions/{id}`, `/api/sessions/trainer/{id}` | δημόσιο |
| POST | `/api/sessions` | ADMIN |
| GET | `/api/users?role=`, `/api/users/{id}` | ADMIN |
| POST | `/api/users/trainers` | ADMIN |
| POST | `/api/memberships` | ADMIN |
| PATCH | `/api/memberships/{id}/cancel` | ADMIN |
| GET | `/api/memberships/me` | συνδεδεμένος |
| GET | `/api/memberships/{id}`, `/api/memberships/member/{id}` | το ίδιο το μέλος ή ADMIN/TRAINER |
| POST | `/api/bookings` | MEMBER |
| PATCH | `/api/bookings/{id}/cancel` | MEMBER (μόνο δικές του) |
| PATCH | `/api/bookings/{id}/attend` | TRAINER, ADMIN |
| GET | `/api/bookings/me` | συνδεδεμένος |
| GET | `/api/bookings/member/{id}` | το ίδιο το μέλος ή ADMIN/TRAINER |
| GET | `/api/bookings/session/{id}` | TRAINER, ADMIN |
