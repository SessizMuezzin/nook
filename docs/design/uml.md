# UML models

Diagrams are written in Mermaid so they are versioned as text next to the code and rendered by GitHub.
Each diagram lists the requirements it explains and how it changed when the design evolved.
They do **not** replace the written rules in the SRS (e.g. the decision table §6.2).

---

## 1. Use case diagram – system boundary and actors
*Explains:* UR-01…UR-08, SR-15. *Changed:* CR-02 added "Decide lab booking"; CR-01 added the quota
check inside "Book a room" (an «include», not a separate use case).

```mermaid
flowchart LR
  student(["👤 Student"])
  staff(["👤 Desk staff"])
  admin(["👤 Library administrator"])
  cleaning(["👤 Cleaning / lab staff<br/>(affected, not a user)"])

  subgraph Nook["Nook system"]
    UC1(("See free rooms"))
    UC2(("Book a room"))
    UC2a(("Check rules + daily quota"))
    UC3(("Cancel booking"))
    UC4(("End booking now"))
    UC5(("See my bookings"))
    UC6(("See the day"))
    UC7(("Block / unblock a room"))
    UC8(("Decide lab booking<br/>approve / reject"))
    UC9(("Sign in"))
  end

  student --- UC1
  student --- UC2
  student --- UC3
  student --- UC4
  student --- UC5
  staff --- UC2
  staff --- UC3
  staff --- UC4
  staff --- UC6
  staff --- UC7
  staff --- UC8
  UC2 -. "«include»" .-> UC2a
  UC1 -. "«include»" .-> UC9
  UC6 -. "«include»" .-> UC9
  admin -. "sets rules (configuration),<br/>role-played client" .- Nook
  cleaning -. "needs rooms empty → blocks" .- UC7
```

---

## 2. Class diagram – core domain
*Explains:* SR-03…SR-19 (where each rule lives). Only domain classes; no framework classes.
*Changed:* CR-01 added `dailyQuotaMinutes` and `checkDailyQuota`; CR-02 added the statuses
`PENDING_APPROVAL`/`REJECTED`, `approve`, `reject`, `decidedBy`, `decidedAt`.

```mermaid
classDiagram
  direction LR
  class Room {
    +String code
    +String name
    +RoomType type
    +int capacity
    +boolean active
  }
  class AppUser {
    +String username
    +String displayName
    +Role role
    +isStaff() boolean
  }
  class Reservation {
    +LocalDateTime startTime
    +LocalDateTime endTime
    +ReservationStatus status
    +LocalDateTime createdAt
    +String closedBy
    +String decidedBy
    +book(Room, AppUser, TimeSlot, now) Reservation
    +cancel(AppUser actor, now)
    +endNow(AppUser actor, now)
    +approve(AppUser staff, now)
    +reject(AppUser staff, now)
    +cancel(AppUser actor, now, reason)
    +holdsRoom() boolean
    +holdsRoomAt(now) boolean
    +countsTowardsQuotaAt(now) boolean
    +slot() TimeSlot
  }
  class RoomBlock {
    +LocalDateTime startTime
    +LocalDateTime endTime
    +String reason
    +String createdBy
  }
  class TimeSlot {
    <<record>>
    +LocalDateTime start
    +LocalDateTime end
    +overlaps(TimeSlot) boolean
  }
  class BookingPolicy {
    +checkTimeRules(TimeSlot)
    +checkTiming(TimeSlot, now)
    +checkDailyQuota(AppUser, TimeSlot, minutesHeld)
    +checkBlockRules(TimeSlot)
    +checkCapacity(Room, groupSize)
    +checkRoomOpen(Room)
    +checkNoOwnOverlap(AppUser, boolean)
  }
  class BookingRules {
    <<record>>
    +LocalTime opening
    +LocalTime closing
    +int minMinutes
    +int maxMinutes
    +int stepMinutes
    +int horizonDays
    +int dailyQuotaMinutes
  }
  class ReservationStatus {
    <<enumeration>>
    PENDING_APPROVAL
    ACTIVE
    REJECTED
    CANCELLED
    ENDED_EARLY
  }
  class RoomType {
    <<enumeration>>
    STUDY_ROOM
    COMPUTER_LAB
  }
  class Role {
    <<enumeration>>
    STUDENT
    STAFF
  }
  class BookingRuleViolation {
    +ViolationCode code
  }

  Room "1" <-- "0..*" Reservation : room
  AppUser "1" <-- "0..*" Reservation : owner
  Room "1" <-- "0..*" RoomBlock : room
  Reservation ..> TimeSlot : slot()
  Reservation --> ReservationStatus
  Room --> RoomType
  AppUser --> Role
  BookingPolicy --> BookingRules
  BookingPolicy ..> BookingRuleViolation : throws
  Reservation ..> BookingRuleViolation : throws
```

Multiplicities that matter: a reservation has exactly one room and one owner; a room has many
reservations over time but **at most one that holds any given instant** – that invariant is not
expressible in the class diagram and is enforced by SR-03/SR-09 (ADR-002).

---

## 3. Sequence diagram – booking a room (normal flow)
*Explains:* F-1, SR-03…SR-10, SR-16.

```mermaid
sequenceDiagram
  autonumber
  actor S as Student (browser)
  participant C as ReservationController
  participant RS as ReservationService
  participant RR as RoomRepository
  participant P as BookingPolicy
  participant RES as ReservationRepository
  participant DB as Database

  S->>C: POST /api/reservations {A-1, 14:00, 16:00} + Basic auth
  C->>RS: book("zeynep", "A-1", 14:00, 16:00)
  RS->>DB: SELECT … FROM app_user WHERE username='zeynep' FOR UPDATE (CR-04: per-person rules)
  RS->>RR: findByCodeForUpdate("A-1")
  RR->>DB: SELECT … FROM room WHERE code='A-1' FOR UPDATE
  DB-->>RR: room row (locked until commit)
  RS->>P: checkTimeRules(slot)
  RS->>P: checkTiming(slot, now)
  RS->>RES: findOwnedStartingBetween(owner, day) → minutes held
  RS->>P: checkDailyQuota(owner, slot, minutesHeld)
  RS->>RES: findOverlapping(room, 14:00, 16:00, HOLDING)
  RES-->>RS: [] (free)
  RS->>RES: save(Reservation.book(…)) → ACTIVE
  RS-->>C: ReservationView
  C-->>S: 201 Created, Location /api/reservations/42
  Note over DB: commit releases the lock
```

---

## 4. Sequence diagram – two students want the last slot (failure path)
*Explains:* SR-09, NFR-02, the proposal scenario ("Emre is told it was just taken"), FI-01.

```mermaid
sequenceDiagram
  autonumber
  actor Z as Zeynep
  actor E as Emre
  participant RS as ReservationService
  participant DB as Database

  par at the same moment
    Z->>RS: book A-1 14:00–16:00
  and
    E->>RS: book A-1 14:00–16:00
  end
  RS->>DB: [Zeynep] SELECT room A-1 FOR UPDATE
  DB-->>RS: lock granted to Zeynep
  RS->>DB: [Emre] SELECT room A-1 FOR UPDATE
  Note over RS,DB: Emre's transaction waits for the lock
  RS->>DB: [Zeynep] overlap check → none, INSERT, COMMIT
  DB-->>RS: lock granted to Emre
  RS->>DB: [Emre] overlap check → Zeynep's booking found
  RS-->>E: BookingRuleViolation(ROOM_NOT_AVAILABLE)
  Note over E: HTTP 409 "Room A-1 is not available in this interval."<br/>Emre sees the grid with A-1 now BOOKED
  RS-->>Z: 201 Created
```

Without the lock (FI-01) both transactions pass the overlap check and both insert – the test
recorded 3–8 bookings for the same interval.

---

## 5. State diagram – reservation lifecycle
*Explains:* SR-10…SR-12, SR-17, SR-18. *Changed by CR-02:* the initial state used to be only `ACTIVE`;
`PENDING_APPROVAL` and `REJECTED` were added, and "cancel" now also leaves `PENDING_APPROVAL` (withdraw).

```mermaid
stateDiagram-v2
  [*] --> ACTIVE : book() study room, or any room by staff
  [*] --> PENDING_APPROVAL : book() computer lab by a student (CR-02)
  PENDING_APPROVAL --> ACTIVE : approve by staff, now ≤ start
  PENDING_APPROVAL --> REJECTED : reject by staff, now ≤ start
  PENDING_APPROVAL --> CANCELLED : withdraw by owner or staff, now ≤ start
  ACTIVE --> CANCELLED : cancel by owner or staff, now ≤ start
  ACTIVE --> ENDED_EARLY : endNow by owner or staff, start < now < end, end = now
  REJECTED --> [*]
  CANCELLED --> [*]
  ENDED_EARLY --> [*]
  ACTIVE --> [*] : end time passes
  PENDING_APPROVAL --> [*] : start passes undecided, lapses (SR-22, CR-04)
```

States that **hold the room** (block the interval for others and count towards the quota):
`ACTIVE`, and `PENDING_APPROVAL` only while now ≤ start (CR-04). `ENDED_EARLY` no longer holds the room but
its used part still counts towards the quota. Every other transition attempt raises `INVALID_STATE`, `NOT_ALLOWED`,
`ALREADY_STARTED` or `NOT_IN_PROGRESS` (tested in `ReservationCancelTest`, `ReservationEndNowTest`,
`ReservationApprovalTest`).
