# Walmart Logistics & Data Pipeline Suite

A comprehensive engineering suite developed for the **Walmart USA Advanced Software Engineering Job Simulation** on Forage. This repository brings together four core software engineering deliverables spanning algorithmic optimization, system architecture, relational database modeling, and automated data munging (ETL).

**Simulation Result:** Completed December 30, 2026 | Quiz Score: **100% (10/10)**

---

## Table of Contents
- [Overview](#overview)
- [Project Modules](#project-modules)
  - [1. Advanced Data Structures — Power-of-Two Max Heap (Java)](#1-advanced-data-structures--power-of-two-max-heap-java)
  - [2. Software Architecture — Data Processor Pipeline (UML)](#2-software-architecture--data-processor-pipeline-uml)
  - [3. Relational Database Design — Pet Department Schema (ERD)](#3-relational-database-design--pet-department-schema-erd)
  - [4. Data Munging — Multi-Source Shipment ETL (Python & SQLite)](#4-data-munging--multi-source-shipment-etl-python--sqlite)
- [Tech Stack & Skills](#tech-stack--skills)
- [How to Run](#how-to-run)

---

## Overview

| Task | Domain | Key Deliverable | Tech / Notation |
| :--- | :--- | :--- | :--- |
| **Task 1** | Advanced Data Structures | `PowerOfTwoMaxHeap.java` | Java |
| **Task 2** | Software Architecture | UML Class Diagram (PDF/PNG) | UML, Strategy Pattern |
| **Task 3** | Relational Database Design | Normalized ERD (PDF/PNG) | SQL, 3NF Modeling |
| **Task 4** | Data Munging | `populate_db.py` | Python, `csv`, `sqlite3` |

---

## Project Modules

### 1. Advanced Data Structures — Power-of-Two Max Heap (Java)
Designed and implemented a performant max heap where every parent node has up to $2^{\text{childExponent}}$ children, evaluated as a priority-queue option for Walmart's shipping system.
- **Performance optimizations:** Uses a primitive `int[]` backing array to avoid boxing overhead and improve CPU cache locality, along with bit-shifting (`<<` and `>>>`) for fast parent/child index calculations.
- **Edge-case safety:** Validates exponent bounds to prevent 32-bit integer overflow, uses `long` arithmetic during `siftDown`, and supports dynamic array resizing.
- **Core methods:** `insert(int value)`, `popMax()`, `peekMax()`, `size()`, `isEmpty()`.

### 2. Software Architecture — Data Processor Pipeline (UML)
Drafted a high-level UML class diagram describing a decoupled data processor pipeline built with the **Strategy Pattern** so new operating modes and database backends can be added without modifying core logic.
- **Operating Modes (`ProcessingMode` interface):**
  - `DumpMode`: Drops incoming `Datapoint` objects.
  - `PassthroughMode`: Inserts data directly into the configured database.
  - `ValidateMode`: Validates data before inserting it into the configured database.
- **Database Backends (`Database` interface):** `PostgresDatabase`, `RedisDatabase`, and `ElasticDatabase`, each implementing `connect()`, `insert()`, and `validate()`.
- **Core API:** `DataProcessor.configure(ModeIdentifier, DatabaseIdentifier)` and `DataProcessor.process(Datapoint)`.

### 3. Relational Database Design — Pet Department Schema (ERD)
Created a normalized (3NF) Entity Relationship Diagram to model Walmart's pet department catalog, customer transactions, and inter-store shipment logistics.
- **Class Table Inheritance:** `PRODUCT` holds shared fields (`name`, `manufacturer_id`), while `PET_FOOD`, `PET_TOY`, and `PET_APPAREL` store type-specific attributes cleanly without sparse `NULL` columns.
- **Relationships:** Models `1:N` manufacturer links, `M:N` product-to-animal mappings (`PRODUCT_ANIMAL`), customer purchases (`TRANSACTION_PRODUCT`), and origin/destination store shipments (`SHIPMENT`, `SHIPMENT_PRODUCT`).

### 4. Data Munging — Multi-Source Shipment ETL (Python & SQLite)
Built a transactional Python script (`populate_db.py`) to extract, transform, aggregate, and load shipping data from three CSV spreadsheets into a relational SQLite database (`shipment_database.db`).
- **Spreadsheet 0:** Self-contained rows inserted directly after resolving product IDs.
- **Spreadsheets 1 & 2:** Joins `shipment_identifier` metadata from Spreadsheet 2 (origin/destination) with line-item records in Spreadsheet 1, aggregating product quantities per shipment before inserting.
- **Reliability:** Uses parameterized SQL queries and wraps writes in a transaction with automatic rollback on failure.

---

## Tech Stack & Skills
- **Languages:** Java, Python, SQL
- **Database:** SQLite (`sqlite3` DB-API 2.0)
- **Design & Modeling:** UML Class Diagrams, Entity Relationship Diagrams (ERD / 3NF), Strategy Pattern
- **Core Competencies:** Algorithms & Data Structures, Data Preparation & ETL, Software Architecture, Process Improvement

---

## How to Run

### 1. Run the Java Max Heap
```bash
javac PowerOfTwoMaxHeap.java
java PowerOfTwoMaxHeap
