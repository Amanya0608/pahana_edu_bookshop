# Bookshop Web Application

A full-stack bookshop application built with React frontend and Spring Boot backend, featuring user authentication, book management, order processing, and feedback system.

## Features

### 🛍️ **Shopping Experience**
- Browse books by category and search functionality
- Shopping cart with persistent storage
- Secure checkout process with payment and shipping information
- Order confirmation and invoice generation

### 👤 **User Management**
- User registration and authentication (JWT-based)
- User profile management with editable information
- Order history with detailed order information
- Role-based access control (User/Admin)

### 📚 **Book Management**
- Comprehensive book catalog with images and descriptions
- Book categories and search functionality
- Stock management and sales tracking
- Admin book CRUD operations

### 📦 **Order Management**
- Complete order processing workflow
- Order status tracking (pending, processing, shipped, delivered, cancelled)
- Admin order management dashboard
- Order history for users

### 💬 **Feedback System**
- User feedback submission for books and services
- Admin feedback approval system
- Public feedback display on home page
- Rating system (1-5 stars)

### 🔐 **Security Features**
- JWT-based authentication
- Role-based authorization
- Secure password handling
- CORS configuration

## Technology Stack

### Frontend
- **React 18** with Vite build tool
- **Tailwind CSS** for styling
- **React Router** for navigation
- **Lucide React** for icons
- **jsPDF** for invoice generation

### Backend
- **Spring Boot 3** with Java 17
- **Spring Security** with JWT
- **Spring Data JPA** with Hibernate
- **MySQL 8.0** database
- **Maven** for dependency management

## Prerequisites

- **Java 17** or higher
- **Node.js 18** or higher
- **MySQL 8.0** or higher
- **Maven 3.6** or higher

## Installation & Setup

### 1. Clone the Repository
```bash
git clone <repository-url>
cd pahana-web
```

### 2. Database Setup
1. Start MySQL server
2. Create a new database named `bookshop`
3. Run the database setup script:
```bash
cd bookshop-backend
mysql -u root -p < database.sql
```

### 3. Backend Setup
1. Navigate to backend directory:
```bash
cd bookshop-backend
```

2. Update database configuration in `src/main/resources/application.properties`:
```properties
spring.datasource.username=your_mysql_username
spring.datasource.password=your_mysql_password
```

3. Build and run the backend:
```bash
mvn clean install
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

### 4. Frontend Setup
1. Navigate to frontend directory:
```bash
cd bookshop-frontend
```

2. Install dependencies:
```bash
npm install
```

3. Start the development server:
```bash
npm run dev
```

The frontend will start on `http://localhost:5173`

## API Endpoints

### Authentication
- `POST /api/auth/signin` - User login
- `POST /api/auth/signup` - User registration

### Books
- `GET /api/books` - Get all books
- `GET /api/books/{id}` - Get book by ID
- `GET /api/books/search` - Search books
- `GET /api/books/category/{category}` - Get books by category

### Orders
- `POST /api/orders` - Create new order
- `GET /api/orders` - Get user orders
- `GET /api/orders/{id}` - Get order by ID

### User Profile
- `GET /api/user/profile` - Get user profile
- `PUT /api/user/profile` - Update user profile
- `PUT /api/user/change-password` - Change password

### Feedback
- `GET /api/feedback/public` - Get public feedbacks
- `POST /api/feedback` - Submit feedback
- `GET /api/feedback/my-feedback` - Get user feedbacks

### Admin Endpoints
- `GET /api/admin/dashboard` - Admin dashboard stats
- `GET /api/admin/books` - Admin book management
- `GET /api/admin/orders` - Admin order management
- `GET /api/admin/users` - Admin user management
- `GET /api/admin/feedbacks` - Admin feedback management

## Default Users

### Admin User
- **Email:** admin@bookshop.com
- **Password:** admin123
- **Role:** ROLE_ADMIN

### Test User
- **Email:** user@bookshop.com
- **Password:** user123
- **Role:** ROLE_USER

## Project Structure

```
pahana-web/
├── bookshop-backend/          # Spring Boot backend
│   ├── src/main/java/
│   │   ├── com/bookshop/
│   │   │   ├── controller/    # REST controllers
│   │   │   ├── model/         # Entity models
│   │   │   ├── repository/    # Data repositories
│   │   │   ├── security/      # Security configuration
│   │   │   └── payload/       # Request/Response DTOs
│   │   └── resources/
│   │       └── application.properties
│   ├── database.sql           # Database schema
│   └── pom.xml               # Maven dependencies
├── bookshop-frontend/         # React frontend
│   ├── src/
│   │   ├── components/        # Reusable components
│   │   ├── pages/            # Page components
│   │   ├── services/         # API services
│   │   ├── utils/            # Utility functions
│   │   └── App.jsx           # Main application
│   ├── package.json          # Node dependencies
│   └── vite.config.js        # Vite configuration
└── README.md                 # This file
```

## Key Features Implementation

### Order Processing
- Orders are created with unique order numbers
- Stock validation before order creation
- Automatic stock updates and sales tracking
- Tax and shipping calculations
- Order status management

### User Profile Management
- Editable user information
- Order history display
- Feedback submission interface
- Secure profile updates

### Feedback System
- User feedback submission
- Admin approval workflow
- Public feedback display
- Rating system implementation

## Production Deployment

### Backend Deployment
1. Build the JAR file:
```bash
mvn clean package -DskipTests
```

2. Run the JAR file:
```bash
java -jar target/bookshop-backend-0.0.1-SNAPSHOT.jar
```

### Frontend Deployment
1. Build the production bundle:
```bash
npm run build
```

2. Deploy the `dist` folder to your web server

### Environment Variables
Set the following environment variables for production:
```bash
SPRING_PROFILES_ACTIVE=prod
SPRING_DATASOURCE_URL=jdbc:mysql://your-db-host:3306/bookshop
SPRING_DATASOURCE_USERNAME=your-db-username
SPRING_DATASOURCE_PASSWORD=your-db-password
BOOKSHOP_APP_JWT_SECRET=your-secure-jwt-secret
```

## Troubleshooting

### Common Issues

1. **Database Connection Error**
   - Verify MySQL is running
   - Check database credentials in `application.properties`
   - Ensure database `bookshop` exists

2. **Frontend Build Errors**
   - Clear `node_modules` and reinstall: `rm -rf node_modules && npm install`
   - Check for import path issues

3. **CORS Issues**
   - Verify CORS configuration in backend
   - Check frontend URL in `application.properties`

4. **Authentication Issues**
   - Verify JWT secret configuration
   - Check token expiration settings

### Logs
- Backend logs: Check console output or application logs
- Frontend logs: Check browser console and network tab

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## License

This project is licensed under the MIT License.

## Support

For support and questions, please create an issue in the repository or contact the development team.

---

**Note:** This is a production-ready application with proper security measures, error handling, and user experience features. Make sure to update default passwords and JWT secrets before deploying to production.
