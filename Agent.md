# AGENT.md — Clinic Management System

This document guides the AI Coding Agent to work consistently, safely, and in accordance with business rules across the entire **Clinic Management System** project written in **Java**[cite: 1, 2, 3].

---

## 1. Project Overview & System Architecture

The Clinic Management System consists of the following core subsystems:
- **Accounts, Authorization & Security:** `roles`, `users`, `user_sessions`, `auth_audit_logs`
- **Catalogs & Profiles:** `specialties`, `examination_rooms`, `time_slots`, `patient_profiles`, `doctor_profiles`, `medical_services`
- **Schedules, Appointments & Payments:** `doctor_schedules`, `appointments`, `appointment_logs`, `payments`
- **Medical Supplies & Inventory:** `supply_categories`, `suppliers`, `medical_supplies`, `supply_batches`, `inventory_transactions`[cite: 1, 3]

### 4-Phase Roadmap & 18-Module Implementation Order
The Agent must always implement features following the data dependency order and business workflow below (do not code arbitrarily according to table order in the DB):

- **Phase 1 – System Foundation**
  1. `roles` — CRUD roles, list roles (Dependencies: None)
  2. `users` — CRUD accounts, search, lock/unlock accounts (Dependencies: `roles`)
  3. `auth` — Register, login, refresh, logout, session management (Dependencies: `users`)
  4. `specialties` — CRUD specialties, search, toggle status (Dependencies: None)
  5. `examination-rooms` — CRUD examination rooms, room status (Dependencies: None)
  6. `time-slots` — CRUD examination time slots (Dependencies: None)

- **Phase 2 – Personnel & Examination Schedule Management**
  7. `patient-profiles` — Create, update, view patient profiles (Dependencies: `users`)
  8. `doctor-profiles` — Create doctor profiles, update specialty info (Dependencies: `users`, `specialties`)
  9. `medical-services` — CRUD services, pricing, estimated duration (Dependencies: `specialties`)
  10. `doctor-schedules` — Create schedules, update schedules, set off-days, query available slots (Dependencies: `doctor-profiles`, `examination-rooms`, `time-slots`)

- **Phase 3 – Examination Operations & Payments**
  11. `appointments` — Book, confirm, cancel, complete appointments, assign queue numbers (Dependencies: `patient-profiles`, `doctor-profiles`, `doctor-schedules`, `medical-services`)
  12. `appointment-logs` — View appointment status change history (Dependencies: `appointments`, `users`)
  13. `payments` — Create payments, confirm payments, process refunds (Dependencies: `appointments`)

- **Phase 4 – Medical Inventory Management**
  14. `supply-categories` — CRUD supply categories, parent/child hierarchy (Dependencies: None)
  15. `suppliers` — CRUD suppliers (Dependencies: None)
  16. `medical-supplies` — CRUD supplies, SKU, units, stock thresholds (Dependencies: `supply-categories`)
  17. `supply-batches` — Import batches, update quantities, expiration dates (Dependencies: `medical-supplies`, `suppliers`)
  18. `inventory-transactions` — Stock-in, stock-out, returns, stocktaking, supply consumption (Dependencies: inventory modules, `users`, `examination-rooms`; `appointments` when recording consumption)[cite: 1, 2, 3]

---

## 2. Mandatory Rules (Guardrails)

The Agent **must strictly follow** these rules before creating or modifying any file:

1. **Survey the codebase before coding:** Always inspect the project's folder structure and existing conventions (packages, `ApiResponse`, `GlobalExceptionHandler`, Mapper style, Flyway/Liquibase migrations, `SecurityFilterChain`, and how the currently authenticated user is retrieved) before adding new code.
2. **Maintain architectural consistency:** Inherit the exact naming conventions, DTO/Entity/Service/Repository/Controller layout, and exception-handling patterns used in existing modules.
3. **Never hardcode `role_id`:** Always check permissions and roles using role codes (`roles.code`: `ADMIN`, `STAFF`, `DOCTOR`, `PATIENT`).
4. **Standard monetary type (`BigDecimal`):**