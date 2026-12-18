# BiteMate

BiteMate is a food-planning and budget-tracking web application that helps users plan meals, track nutrition, set goals and manage food expenses.

## Features

- User registration and login.
- Personal food database with nutritional information.
- Daily meal planner with automatic nutrition calculations.
- Daily nutrition goals and monthly planning targets.
- Food expense and monthly budget tracking.
- Grocery expiry tracking.
- Monthly reports.
- Profile settings and password updates.

## Technology Stack

- Java 25
- Spring Boot
- Spring MVC and Thymeleaf
- Spring Data JPA
- MySQL
- Maven

## Requirements

- JDK 25
- MySQL Server
- IntelliJ IDEA

## Setup and Run

1. Clone or download this repository from GitHub.

2. Open the project in IntelliJ IDEA.

3. Make sure MySQL Server is running.

4. Create the application database in MySQL:

   ```sql
   CREATE DATABASE bitemate;
   ```

5. Open `src/main/resources/application.properties` and configure your local MySQL username and password:

   ```properties
spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/bitemate}
spring.datasource.username=your_database_username
spring.datasource.password=your_database_password
   ```

   Replace `your_mysql_password` with your own MySQL password.

6. Allow IntelliJ to load the Maven dependencies.

7. Open `BitemateApplication.java` and click the Run button.

8. Open the application in your browser:

   [http://localhost:8080](http://localhost:8080)

9. Register an account and log in.


