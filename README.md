# Hotel Reservation Management System

A Java desktop application built for **IT214 Object Oriented Programming** that manages hotel rooms, guest records, reservations, check-in/check-out, and billing records with MySQL database integration.

## Technologies Used
- **Java** (JDK)
- **Java Swing** (Desktop GUI)
- **MySQL** (via XAMPP / MySQL Server)
- **JDBC** (`mysql-connector-j-26.10.0.jar`)
- **VS Code**
- **Git & GitHub**

## Main Modules
1. **Login** — Authenticates users against the MySQL `users` table using `PreparedStatement`.
2. **Dashboard** — Central navigation hub for all system modules.
3. **Room Management** — Add, view, search, update, and delete hotel rooms and availability status.
4. **Guest Management** — Manage guest profiles and contact information.
5. **Reservation Management** — Book rooms with date-conflict checking to prevent double-booking.
6. **Check-in & Check-out** — Update guest reservation status and room occupancy.
7. **Billing Records** — Track computed totals and payment status.

## Group 4 Members
- **Cabusas** (Leader) — Login, Dashboard, Database Setup, Base Model (`Person`), Documentation
- **Homillada** — Room Management Module (`RoomsFrame`, `Room`)
- **Egas** — Guest Management & Check-in/Check-out Modules (`GuestsFrame`, `CheckInOutFrame`, `Guest`)
- **Jumangpang** — Reservation Management & Billing Records Modules (`ReservationsFrame`, `BillingFrame`, `Reservation`)

## Setup Instructions
1. Clone this repository and open the folder in **VS Code**.
2. Start **MySQL** (and **Apache** for phpMyAdmin) in **XAMPP**.
3. Open `http://localhost/phpmyadmin` and import `sql/hotel_reservations.sql`.
4. Run `src/Main.java` in VS Code.
5. Default login accounts:
   - Admin: `admin` / `admin123`
   - Staff: `staff1` / `staff123`