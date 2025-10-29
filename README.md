# ExpertEase

A web-based platform where freelancers can register themselves and users can find and hire freelancers based on their skills, experience, and other criteria.

## Tech Stack

- **Backend**: Java Spring Boot
- **Frontend**: HTML, CSS, JavaScript
- **Database**: MySQL
- **Build Tool**: Maven

## Features

- Freelancer Registration: Freelancers can create profiles with skills, experience, and hourly rates
- User Registration: Users can register to hire freelancers
- Search & Filter: Users can search freelancers by skills and minimum years of experience
- Hiring System: Users can hire freelancers for projects
- Project Management: Track projects with status (Pending, In Progress, Completed, Cancelled)

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+
- IDE (IntelliJ IDEA, Eclipse, or VS Code)

## Database Setup

1. Install MySQL and start the MySQL service
2. Update database credentials in `src/main/resources/application.properties`:
   ```
   spring.datasource.username=root
   spring.datasource.password=your_password
   ```
3. The database `freelancer_db` will be created automatically when the application starts

## Running the Application

1. Clone or navigate to the project directory
2. Build the project:
   ```bash
   mvn clean install
   ```
3. Run the Spring Boot application:
   ```bash
   mvn spring-boot:run
   ```
   Or run the `FreelancerPlatformApplication` class directly from your IDE

4. Open your browser and navigate to:
   ```
   http://localhost:8080
   ```

## API Endpoints

### User Endpoints
- `POST /api/users/register` - Register a new user
- `GET /api/users` - Get all users
- `GET /api/users/{id}` - Get user by ID

### Freelancer Endpoints
- `POST /api/freelancers/register` - Register a new freelancer
- `GET /api/freelancers` - Search freelancers (query params: `skill`, `minExperience`)
- `GET /api/freelancers/all` - Get all freelancers
- `GET /api/freelancers/{id}` - Get freelancer by ID

### Project Endpoints
- `POST /api/projects/hire` - Hire a freelancer (create a project)
- `GET /api/projects` - Get all projects
- `GET /api/projects/{id}` - Get project by ID
- `GET /api/projects/user/{userId}` - Get projects by user ID
- `GET /api/projects/freelancer/{freelancerId}` - Get projects by freelancer ID
- `PUT /api/projects/{id}/status` - Update project status

## Usage

1. **Register as Freelancer**: Go to "Become a Freelancer" page and fill in your details, including skills and experience
2. **Register as User**: Go to "Register as User" page to create an account
3. **Search Freelancers**: Use the "Find Freelancers" page to search by skills and experience
4. **Hire Freelancer**: Click "Hire This Freelancer" ICM on any freelancer profile to create a project

## Project Structure

```
src/
├── main/
│   ├── java/com/freelancer/platform/
│   │   ├── model/          # Entity models (User, Freelancer, Skill, Project)
│   │   ├── repository/     # JPA repositories
│   │   ├── service/        # Business logic services
│   │   ├── controller/     # REST controllers
│   │   └── FreelancerPlatformApplication.java
│   └── resources/
│       ├── static/         # HTML/CSS/JS files
│       └── application.properties
└── pom.xml
```

## Notes

- Passwords are stored in plain text (for demo purposes only - use encryption in production)
- CORS is enabled for all origins (modify in production)
- The application uses JPA auto-ddl to create/update database schema

## License

This project is open source and available for educational purposes.

