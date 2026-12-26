# Computer Lab Seat Reservation System

A desktop app for reserving computers in the SIT computer labs. Students log in to book a computer, and the admin manages computers, student accounts and maintenance requests.

## Team (Group 6)

- Adil Befikadu (leader) - User, Student, Administrator, UserRole, AuthService
- Tahir Hasan Bedane - Computer, ComputerStatus
- Nugusa Beriso Gata - LabService
- Kalkidan Teshale Tesfaye - Reservation, ReservationService
- Moti Shimelis - MaintenanceRequest, MaintenanceStatus, MaintenanceService
- Abraham Abera - ConsoleMenu

## Features

Student side:
- Login as a student or as an admin.
- View available computers and search them by software.
- Reserve a computer by choosing start and end time from drop-down boxes.
- Overlap check: a computer cannot be booked for two clashing times.
- One active reservation per student.
- Cancel a reservation.
- Report a problem on a computer with a written description.

Admin side:
- Add a computer.
- Edit a computer name and room.
- Remove a computer.
- Change a computer status from the list.
- Add and remove software on a computer.
- Update maintenance requests.
- Manage student accounts: disable, enable, delete, reset password.
- View all reservations and registered users.

Data:
- Data is saved to Supabase (Postgres) and to a local backup file. If Supabase is not reachable, the app loads the local file.

## How to run

Needs Java (JDK 17 or newer).

Compile:
```
mkdir -p out
javac -d out $(find src -name "*.java")
```

Run the GUI:
```
java -cp out app.GuiMain
```

Run the console version:
```
java -cp out app.Main
```

On Adil's machine you can also start the GUI with the launcher `computer-lab-app`. This is not required.

The database settings are read from `supabase.properties` in the repo root. It needs two lines:
```
supabase.url=your url
supabase.anonKey=your anon key
```
Without this file the app uses the local file `reservation-data.dat`.

## Test accounts

- student1 / 1234
- student2 / 1234
- admin1 / admin123

## Project structure

```
src/model     classes for users, computers, reservations and maintenance requests
src/service   logic for login, computers, reservations, maintenance and data saving
src/ui        Swing windows, table model and the console menu
src/app       main classes: GuiMain for the GUI and Main for the console
```

## Database

Five tables in Supabase:

- `lab_users`: user accounts (students and admins).
- `lab_computers`: computers with name, room and status.
- `lab_computer_software`: software installed on each computer.
- `lab_reservations`: reservations with computer, student, time slot and active flag.
- `lab_maintenance_requests`: problem reports with status.

The app talks to these tables through the Supabase REST API.
