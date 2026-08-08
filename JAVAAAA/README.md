# Online Code Judge

A comprehensive Java-based Online Code Judge platform with user authentication, problem solving, leaderboard, and analytics features. Built with core Java (no frameworks) and MySQL database.

## Features

### Core Features
- **User Authentication**: Secure login/registration with BCrypt-like password hashing
- **Problem Solving**: Dynamic question fetching from MySQL with difficulty levels
- **Code Execution**: Real-time Java code compilation and execution
- **Video Hints**: Video URL support for problem hints
- **Leaderboard**: Competitive ranking system with score tracking
- **User Dashboard**: Personal analytics and submission history
- **Session Management**: Token-based authentication system

### Additional Features
- Difficulty filtering (Easy, Medium, Hard)
- Real-time verdict display (Accepted, Wrong Answer, Compilation Error, etc.)
- Submission history tracking
- Performance metrics (execution time, success rate)
- Responsive frontend design

## Technology Stack

### Backend
- **Java**: Core Java (no frameworks like Spring Boot)
- **MySQL**: Database for storing users, questions, submissions, leaderboard
- **JDBC**: Database connectivity
- **HttpServer**: Built-in Java HTTP server (com.sun.net.httpserver)

### Frontend
- **HTML5/CSS3**: Responsive UI design
- **JavaScript**: Client-side logic and API communication
- **Fetch API**: AJAX requests to backend endpoints

### Security
- **Password Hashing**: Custom salted SHA-256 implementation (BCrypt-like)
- **Session Tokens**: Simple token-based authentication
- **Input Validation**: Client and server-side validation

## Project Structure

```
JAVAAAA/
├── src/
│   └── com/
│       └── judge/
│           ├── config/
│           │   ├── DBConnection.java       # MySQL database connection
│           │   └── PasswordHasher.java      # Password hashing utility
│           ├── controller/
│           │   ├── ApiServer.java           # HTTP server setup
│           │   ├── AuthHandler.java         # Login/Logout/Register endpoints
│           │   ├── QuestionHandler.java     # Question API endpoints
│           │   ├── LeaderboardHandler.java  # Leaderboard API endpoints
│           │   ├── UserStatsHandler.java    # User statistics endpoints
│           │   └── JudgeController.java     # Legacy submission controller
│           ├── dao/
│           │   ├── UserDAO.java            # User database operations
│           │   ├── QuestionDAO.java        # Question database operations
│           │   ├── SubmissionDAO.java      # Submission database operations
│           │   ├── TestCaseDAO.java        # Test case database operations
│           │   └── LeaderboardDAO.java     # Leaderboard database operations
│           ├── engine/
│           │   └── ExecutionEngine.java     # Code compilation and execution
│           ├── model/
│           │   ├── User.java               # User entity
│           │   ├── Question.java           # Question entity
│           │   ├── Submission.java         # Submission entity
│           │   ├── TestCase.java           # Test case entity
│           │   ├── Leaderboard.java        # Leaderboard entity
│           │   └── ExecutionResult.java    # Execution result entity
│           ├── service/
│           │   ├── AuthService.java        # Authentication business logic
│           │   ├── QuestionService.java    # Question business logic
│           │   ├── SubmissionService.java  # Submission business logic
│           │   ├── LeaderboardService.java # Leaderboard business logic
│           │   └── UserStatsService.java   # User statistics business logic
│           └── main/
│               └── Main.java               # Application entry point
├── index.html                              # Main problem solving page
├── login.html                              # User login page
├── register.html                           # User registration page
├── dashboard.html                           # User dashboard
├── leaderboard.html                        # Leaderboard page
├── style.css                               # Global styles
├── script.js                               # Frontend JavaScript
├── Database_Schema_Updates.sql             # Database schema updates
└── Updated_DB_Questions.sql                # Initial database setup
```

## Setup Instructions

### Prerequisites
- Java JDK 8 or higher
- MySQL Server 5.7 or higher
- Text editor or IDE (VS Code, IntelliJ IDEA, etc.)

### Database Setup

1. **Create the database:**
```sql
CREATE DATABASE online_judge;
USE online_judge;
```

2. **Run the initial schema:**
```bash
mysql -u root -p < Updated_DB_Questions.sql
```

3. **Run the schema updates for new features:**
```bash
mysql -u root -p < Database_Schema_Updates.sql
```

4. **Update database credentials:**
Edit `src/com/judge/config/DBConnection.java`:
```java
private static final String URL = "jdbc:mysql://localhost:3306/online_judge";
private static final String USERNAME = "root";
private static final String PASSWORD = "your_password";
```

### Compilation

1. **Compile the Java source files:**
```bash
javac -d bin -cp "src" src/com/judge/config/*.java src/com/judge/controller/*.java src/com/judge/dao/*.java src/com/judge/engine/*.java src/com/judge/main/*.java src/com/judge/model/*.java src/com/judge/service/*.java
```

### Running the Application

1. **Start the server:**
```bash
java -cp bin com.judge.main.Main
```

2. **Access the application:**
Open your browser and navigate to: `http://localhost:8080`

## API Endpoints

### Authentication
- `POST /api/register` - User registration
- `POST /api/login` - User login
- `POST /api/logout` - User logout

### Questions
- `GET /api/questions` - Get all questions
- `GET /api/questions/{id}` - Get specific question
- `GET /api/questions/difficulty/{level}` - Get questions by difficulty
- `GET /api/hint/{questionId}` - Get video hint for question

### Leaderboard
- `GET /api/leaderboard` - Get full leaderboard
- `GET /api/leaderboard/top/{limit}` - Get top N entries
- `GET /api/leaderboard/user/{userId}` - Get user's leaderboard entry
- `GET /api/leaderboard/stats` - Get leaderboard statistics

### User Statistics
- `GET /api/user/stats/{userId}` - Get user statistics
- `GET /api/user/recent/{userId}` - Get recent submissions

### Submissions
- `POST /api/submit` - Submit code for judging

## Frontend Pages

1. **index.html** - Main problem solving interface
   - Question selector dropdown
   - Problem description display
   - Code editor
   - Submit button and output display

2. **login.html** - User login page
   - Username/email and password fields
   - Form validation
   - Redirect to dashboard on success

3. **register.html** - User registration page
   - Username, email, password fields
   - Password strength indicator
   - Form validation

4. **dashboard.html** - User dashboard
   - User statistics display
   - Recent submissions
   - Quick action buttons
   - Navigation to other pages

5. **leaderboard.html** - Leaderboard page
   - Full leaderboard display
   - User ranking highlight
   - Statistics cards
   - Filter options

## Architecture

### Layered Architecture
```
Controller Layer → Service Layer → DAO Layer → Database
     ↓                ↓              ↓
   HTTP Handlers   Business Logic   Data Access
```

### Key Components

1. **Controller Layer**: Handles HTTP requests and responses
2. **Service Layer**: Contains business logic and validation
3. **DAO Layer**: Manages database operations
4. **Model Layer**: Data entities
5. **Engine Layer**: Code compilation and execution

### Authentication Flow
1. User registers → Password hashed → Stored in database
2. User logs in → Password verified → Session token generated
3. Token stored in localStorage → Used for subsequent requests
4. Token validated on protected endpoints

### Submission Flow
1. User submits code → Code sent to server
2. Code compiled using javac → Compilation errors checked
3. Code executed using java → Output captured
4. Output compared with expected results → Verdict determined
5. Submission stored in database → Leaderboard updated

## Database Schema

### Tables
- **users**: User accounts and credentials
- **user_sessions**: Session tokens for authentication
- **questions**: Programming problems with video hints
- **test_cases**: Test cases for each question
- **submissions**: User code submissions with results
- **leaderboard**: User rankings and statistics

## Security Features

- **Password Hashing**: Salted SHA-256 with multiple iterations
- **Session Management**: Token-based authentication
- **Input Validation**: Client and server-side validation
- **SQL Injection Prevention**: Prepared statements
- **XSS Prevention**: HTML escaping in frontend

## Development Notes

### Adding New Questions
1. Insert into `questions` table with title, description, difficulty, and video_url
2. Add test cases to `test_cases` table
3. Questions will automatically appear in the dropdown

### Customizing Difficulty Levels
- Supported levels: Easy, Medium, Hard
- Add new levels by updating QuestionService validation

### Extending the Platform
- Follow the layered architecture pattern
- Add new DAOs for database operations
- Add new Services for business logic
- Add new Handlers for HTTP endpoints

## Troubleshooting

### Server won't start
- Check if port 8080 is available
- Verify MySQL is running
- Check database credentials in DBConnection.java

### Database connection errors
- Verify MySQL service is running
- Check database credentials
- Ensure database `online_judge` exists

### Compilation errors
- Ensure all Java files are in correct package structure
- Check for missing imports
- Verify JDK version compatibility

## Future Enhancements

### Planned Features
- JWT authentication for enhanced security
- Submission history page
- Problem difficulty filtering in frontend
- Multi-language support (Python, C++)
- Code editor with syntax highlighting
- Real-time collaboration features
- Problem discussion forums

### Performance Improvements
- Connection pooling
- Caching layer
- Async code execution
- Database indexing optimization

## License

This project is for educational purposes.

## Contributors

- Online Code Judge Development Team

## Support

For issues or questions, please refer to the code comments or contact the development team.
