# Hotel Reservation System

A desktop **Hotel Reservation System** built with **Java Swing** and connected to a **MySQL** database (via **XAMPP**), developed as part of the CodeAlpha internship.

## Features
- Search rooms by category (`Standard`, `Deluxe`, `Suite`) and filter by availability (`Available only`).
- Create new reservations with guest name, number of nights, and payment method (`Card`, `Cash`, `Bank Transfer`).
- View all reservations in a structured table (`ID`, `Room`, `Category`, `Guest`, `Nights`, `Total`, `Payment`, `Status`).
- Cancel an existing reservation (`CANCELLED`) and automatically free up the room.

## Project Structure (MVC)
- `Src/db` – Database connection (`DatabaseConnection.java`)
- `Src/model` – Data models (`Room.java`)
- `Src/service` – Business logic (`PaymentService.java`)
- `Src/dao` – SQL queries and database operations (`HotelDAO.java`)
- `Src/ui` – Graphical user interface (`HotelReservationGUI.java`)
- `Lib` – External JDBC driver (`mysql-connector-j`)

## Prerequisites
- **Java JDK**
- **XAMPP** (MySQL service running)
- **MySQL Connector/J** (`.jar` file inside the `Lib/` folder)

## How to Compile & Run
Open a terminal (CMD) in the project root folder and run:

```cmd
javac -encoding UTF-8 -cp "Lib\*" -d out Src\db\*.java Src\model\*.java Src\service\*.java Src\dao\*.java Src\ui\*.java
java -cp "out;Lib\*" ui.HotelReservationGUI
```
## Screenshot
![Hotel Reservation System](Reservationhotel.png)
[Reservations List](Reservationhotels.png)
