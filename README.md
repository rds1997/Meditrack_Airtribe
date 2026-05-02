# MediTrack — Clinic & Appointment Management System

A modular, object-oriented Clinic & Appointment Management System built in **Core Java**.  
Covers OOP fundamentals, collections, exception handling, file I/O, streams/lambdas, design patterns, and more.

---

## Table of Contents

- [Project Structure](#project-structure)
- [Setup & Compilation](#setup--compilation)
- [Running the Application](#running-the-application)
- [Running the Tests](#running-the-tests)
- [Sample Run Output](#sample-run-output)
- [Features](#features)
- [Design Decisions](#design-decisions)
- [Bonus Features Implemented](#bonus-features-implemented)

---

## Project Structure

```
MediTrack/
├── src/main/java/com/airtribe/meditrack/
│   ├── Main.java
│   ├── constants/
│   │   └── Constants.java
│   ├── entity/
│   │   ├── Person.java         (abstract)
│   │   ├── Doctor.java
│   │   ├── Patient.java        (Cloneable)
│   │   ├── Appointment.java    (Cloneable)
│   │   ├── Bill.java
│   │   ├── BillSummary.java    (immutable)
│   │   ├── Specialization.java (enum)
│   │   └── AppointmentStatus.java (enum)
│   ├── service/
│   │   ├── DoctorService.java
│   │   ├── PatientService.java
│   │   └── AppointmentService.java
│   ├── util/
│   │   ├── Validator.java
│   │   ├── DateUtil.java
│   │   ├── CSVUtil.java
│   │   ├── IdGenerator.java    (Singleton)
│   │   └── DataStore.java      (Generic)
│   ├── exception/
│   │   ├── AppointmentNotFoundException.java
│   │   └── InvalidDataException.java
│   ├── interfaces/
│   │   ├── Searchable.java
│   │   └── Payable.java
│   └── test/
│       └── TestRunner.java
└── docs/
    ├── JVM_Report.md
    ├── Setup_Instructions.md
    └── Design_Decisions.md
```

---

## Setup & Compilation

See `docs/Setup_Instructions.md` for full details. Quick start:

```bash
# Compile all sources
find src -name "*.java" > sources.txt
javac -d out @sources.txt

# Or manually
javac -d out src/main/java/com/airtribe/meditrack/**/*.java \
             src/main/java/com/airtribe/meditrack/*.java
```

---

## Running the Application

```bash
# Normal start
java -cp out com.airtribe.meditrack.Main

# Load existing CSV data on startup
java -cp out com.airtribe.meditrack.Main --loadData
```

---

## Running the Tests

```bash
java -cp out com.airtribe.meditrack.test.TestRunner
```

---

## Sample Run Output

```
[Config] Loading application constants...
[Config] TAX_RATE=0.18, BASE_FEE=500.0
[IdGenerator] Static init — counter class loaded.
=== MediTrack v1.0 ===
Tax Rate: 18%  |  Base Fee: ₹500

╔══════════════════════════╗
║    MEDITRACK — MAIN MENU ║
╠══════════════════════════╣
║ 1. Patient Management    ║
║ 2. Doctor Management     ║
║ 3. Appointments          ║
║ 4. Billing               ║
║ 5. Analytics             ║
║ 6. Save Data (CSV)       ║
║ 0. Exit                  ║
╚══════════════════════════╝
Choice: 5

--- Analytics (Streams) ---
1. Avg Doctor Fee   2. Appointments per Doctor   3. Doctors sorted by Fee
Choice: 1
Average consultation fee: ₹1500.00
```

---

## Features

| Feature | Status |
|---|---|
| Patient CRUD | ✔ |
| Doctor CRUD | ✔ |
| Appointment booking / cancellation | ✔ |
| Billing with 18% GST | ✔ |
| Search by ID / name / age / specialization | ✔ |
| Enums: AppointmentStatus, Specialization | ✔ |
| Deep copy: Patient, Appointment | ✔ |
| Immutable BillSummary | ✔ |
| Generic DataStore<T> | ✔ |
| Custom exceptions | ✔ |
| Singleton IdGenerator | ✔ |
| Static initialization blocks | ✔ |
| CSV save/load (--loadData) | ✔ Bonus A |
| Streams + Lambdas analytics | ✔ Bonus D |

---

## Bonus Features Implemented

**Bonus A — File I/O & Persistence**  
`CSVUtil` saves/loads Patients and Doctors via `BufferedReader`/`BufferedWriter` with `try-with-resources`.  
Start the app with `--loadData` to restore persisted data.

**Bonus D — Streams & Lambdas**  
`DoctorService.averageConsultationFee()`, `sortedByFee()`, `searchBySpecialization()` all use Stream API.  
`AppointmentService.appointmentsPerDoctor()` uses `Collectors.groupingBy`.

---

## Design Decisions

See `docs/Design_Decisions.md` for full rationale.
