# Course Registration System

A Java Servlet and Maven web application for registering students in courses.

## Features
- Student course registration form
- Input validation for required fields and email
- Course selection from a fixed list
- View all current registrations
- Cancel a registration
- Prevent duplicate registration by the same student for the same course

## Technology
- Java 17
- Jakarta Servlet 6
- Maven
- HTML and CSS
- Apache Tomcat 10.1 or later

## Run in Eclipse
1. Extract the ZIP file.
2. Import the folder as an Existing Maven Project.
3. Make sure JDK 17 and Apache Tomcat 10.1 are configured.
4. Run `mvn clean package` from the project directory.
5. Deploy `target/CourseRegistrationSystem.war` to Tomcat.
6. Open `http://localhost:8080/CourseRegistrationSystem/`.

## Important
This demo does not use a database. Registration data is kept in application memory and is cleared when the web application or Tomcat restarts. It is intended for learning and demonstration.
