# Biotech Group 6 – Daily Task Plan (Dec 8 – Dec 13, 2026)

**Repository:** `https://github.com/adasbear/Student-Reservation-System`  
**Goal:** Ship one small, clean feature every day with commits from all 6 members ahead of Sunday's progress report.

## Team Git Identities
| Member | Name | Git Name & Email | Owned Files |
| :--- | :--- | :--- | :--- |
| **Member 1 (Leader)** | Adil Befikadu | `Junaid <adilbefikaduararsa@gmail.com>` | `Main.java`, `User*`, `AuthService.java` |
| **Member 2** | Tahir Hasan | `Tahir H. Bedane <new.guysoon@gmail.com>` | `Computer.java`, `ComputerStatus.java` |
| **Member 3** | Nugusa Beriso | `ngusa <nugusaberisogata7@gmail.com>` | `LabService.java` |
| **Member 4** | Kalkidan Teshale | `kalkidan <kalkidan.t.tesfaye16@gmail.com>` | `Reservation.java`, `ReservationService.java` |
| **Member 5** | Moti Shimels | `Moti <moti.s.gizachew@gmail.com>` | `MaintenanceRequest.java`, `MaintenanceStatus.java`, `MaintenanceService.java` |
| **Member 6** | Abraham Abera | `Abraham <abraham.a.sorsa@gmail.com>` | `ConsoleMenu.java` |

---

## Daily Schedule

### Day 1 — Tuesday, Dec 8: Installed Software & Software Search (`HashSet<String>`)
- **Adil:** Add `getUserCount()` in `AuthService.java` and commit `DAILY_TASKS.md`.
- **Tahir:** Add `HashSet<String> installedSoftware`, `addSoftware(String)`, and `hasSoftware(String)` in `Computer.java`.
- **Nugusa:** Pre-load software (`MS Office`, `Java`, `Python`, `MATLAB`) on the 120 PCs and add `searchBySoftware(String)` in `LabService.java`.
- **Kalkidan:** Add `getActiveReservationCount()` in `ReservationService.java`.
- **Moti:** Add `getPendingCount()` in `MaintenanceService.java`.
- **Abraham:** Add `5. Search Computers by Software` to the Student menu and show active reservation / pending issue counts in the Admin summary in `ConsoleMenu.java`.

### Day 2 — Wednesday, Dec 9: Additional User Roles (`Teacher` & `Worker`)
- **Adil:** Add `TEACHER` and `WORKER` to `UserRole.java`, create `Teacher.java` and `Worker.java`, and add demo accounts in `AuthService.java`.
- **Tahir:** Improve `Computer.toString()` to show installed software clearly.
- **Nugusa:** Add `getComputersByRoom(String room)` in `LabService.java`.
- **Kalkidan:** Store `UserRole` on `Reservation.java` and `ReservationService.java`.
- **Moti:** Add `getRequestsByComputer(String computerId)` in `MaintenanceService.java`.
- **Abraham:** Add Teacher and Worker login options in `ConsoleMenu.java`.

### Day 3 — Thursday, Dec 10: Admin Computer & User Management
- **Adil:** Add `getAllUsers()` in `AuthService.java`.
- **Tahir:** Add `setName(String)` and `setRoom(String)` setters in `Computer.java`.
- **Nugusa:** Add `removeComputer(String id)` and `updateComputerStatus(String id, ComputerStatus status)` in `LabService.java`.
- **Kalkidan:** Add `cancelAllForComputer(String computerId)` in `ReservationService.java`.
- **Moti:** Add `getPendingRequests()` in `MaintenanceService.java`.
- **Abraham:** Add Remove Computer, Update Status, and View Registered Users options to the Admin menu in `ConsoleMenu.java`.

### Day 4 — Friday, Dec 11: File Persistence (Save & Load Data)
- **Adil:** Create `FileStorage.java` for saving/loading users and wire startup loading in `Main.java`.
- **Tahir:** Add `toCsvLine()` / `fromCsvLine()` helper in `Computer.java`.
- **Nugusa:** Save and load the lab computers in `LabService.java`.
- **Kalkidan:** Save and load reservations in `ReservationService.java`.
- **Moti:** Save and load maintenance requests in `MaintenanceService.java`.
- **Abraham:** Trigger save on logout/exit in `ConsoleMenu.java`.

### Day 5 — Saturday, Dec 12: Java Swing GUI Foundation
- **Adil:** Create `LoginFrame.java` (Swing login window with role selector).
- **Tahir:** Create `ComputerTableModel.java` for displaying computers in a `JTable`.
- **Nugusa:** Add table-row helper methods in `LabService.java`.
- **Kalkidan:** Create `ReservationPanel.java` for GUI booking and cancelling.
- **Moti:** Create `MaintenancePanel.java` for GUI problem reporting and updates.
- **Abraham:** Create `StudentDashboardFrame.java` and `AdminDashboardFrame.java` and add GUI launch option in `Main.java`.

### Day 6 — Sunday, Dec 13: Testing, Polish & Progress Report #2
- **All 6 Members:** Run end-to-end tests (CLI + GUI + File Persistence), fix any remaining bugs, take 2–4 screenshots, and prepare Progress Report #2.
