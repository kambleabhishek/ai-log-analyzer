# AI Log Analyzer

A full-stack SaaS application for AI-powered log analysis using Spring Boot, React, PostgreSQL with PGVector, and OpenAI GPT-4o-mini.

## Features

- **AI-Powered Analysis**: Automatically detect errors, find root causes, and suggest fixes
- **Real-time Streaming**: Watch analysis progress in real-time using Server-Sent Events (SSE)
- **Vector Search**: Find similar errors from past logs using PGVector embeddings
- **User Authentication**: JWT-based authentication with signup and login
- **Usage Limits**: Free tier (20MB/month) and Pro tier (unlimited)
- **Stripe Integration**: Upgrade to Pro plan via Stripe checkout

## Tech Stack

### Backend
- Spring Boot 3.2.0
- Java 17
- PostgreSQL with PGVector extension
- JWT Authentication
- OpenAI GPT-4o-mini API
- Stripe API
- Flyway for database migrations

### Frontend
- React 18
- Vite
- Tailwind CSS
- Axios for API calls
- React Router for navigation

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- Node.js 18+ and npm
- PostgreSQL 14+ with PGVector extension
- OpenAI API key
- Stripe account (for billing)

## Setup Instructions

### 1. Database Setup

```bash
# Install PostgreSQL and PGVector extension
# On Ubuntu/Debian:
sudo apt-get install postgresql postgresql-contrib
sudo apt-get install postgresql-14-pgvector  # Adjust version as needed

# Create database
sudo -u postgres psql
CREATE DATABASE ai_log_analyzer;
CREATE USER your_user WITH PASSWORD 'your_password';
GRANT ALL PRIVILEGES ON DATABASE ai_log_analyzer TO your_user;
\q
```

### 2. Backend Setup

1. Navigate to the project root directory:
```bash
cd ai-log-analyzer
```

2. Configure environment variables in `src/main/resources/application.yml` or set them as environment variables:
```bash
export DB_USERNAME=your_user
export DB_PASSWORD=your_password
export JWT_SECRET=your-secret-key-min-256-bits-change-in-production
export OPENAI_API_KEY=sk-your-openai-key
export STRIPE_SECRET_KEY=sk_test_your-stripe-secret-key
export STRIPE_PUBLIC_KEY=pk_test_your-stripe-public-key
export STRIPE_WEBHOOK_SECRET=whsec_your-webhook-secret
```

3. Build and run the backend:
```bash
mvn clean install
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

### 3. Frontend Setup

1. Navigate to the frontend directory:
```bash
cd frontend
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

## Environment Variables

### Backend (.env or application.yml)

```yaml
DB_USERNAME=postgres
DB_PASSWORD=postgres
JWT_SECRET=your-secret-key-change-in-production-min-256-bits
OPENAI_API_KEY=sk-your-key
STRIPE_SECRET_KEY=sk_test_your-key
STRIPE_PUBLIC_KEY=pk_test_your-key
STRIPE_WEBHOOK_SECRET=whsec_your-secret
```

### Frontend

No environment variables needed - the frontend uses the Vite proxy to connect to the backend.

## API Endpoints

### Authentication
- `POST /api/auth/signup` - Create new account
- `POST /api/auth/login` - Login and get JWT token

### File Upload
- `POST /api/upload` - Upload log file (multipart/form-data)
- `GET /api/upload/files` - Get user's uploaded files

### Analysis
- `POST /api/analyze` - Start analysis job
- `GET /api/analyze/stream/{jobId}` - SSE stream for analysis progress
- `GET /api/analyze/{jobId}` - Get analysis result

### Billing
- `POST /api/billing/checkout` - Create Stripe checkout session
- `POST /api/billing/webhook` - Stripe webhook handler

## Project Structure

```
ai-log-analyzer/
├── src/main/java/com/ai/analyzer/
│   ├── controller/        # REST controllers
│   ├── service/          # Business logic
│   ├── repository/       # Data access layer
│   ├── model/            # JPA entities
│   ├── dto/              # Data transfer objects
│   ├── config/           # Configuration classes
│   ├── filter/           # JWT authentication filter
│   └── utils/            # Utility classes
├── src/main/resources/
│   ├── application.yml   # Application configuration
│   └── db/migration/     # Flyway migrations
├── frontend/
│   ├── src/
│   │   ├── pages/        # React pages
│   │   ├── components/   # React components
│   │   └── utils/        # Utility functions
│   └── package.json
└── pom.xml
```

## Usage Workflow

1. **Sign Up**: Create an account at `/signup`
2. **Upload Log File**: Go to `/upload` and upload a log file
3. **Start Analysis**: Click "Analyze Log File" to start the analysis
4. **View Results**: Watch real-time progress via SSE and view structured results
5. **Upgrade**: Free users can upgrade to Pro for unlimited usage

## Development

### Running Tests
```bash
mvn test
```

### Building for Production

Backend:
```bash
mvn clean package
java -jar target/ai-log-analyzer-1.0.0.jar
```

Frontend:
```bash
cd frontend
npm run build
# Output in frontend/dist/
```

## Stripe Setup

1. Create a Stripe account at https://stripe.com
2. Get your API keys from the Stripe Dashboard
3. Create a product and price in Stripe Dashboard
4. Update the price ID in `BillingService.java` (replace `"price_pro_monthly"`)
5. Set up webhook endpoint in Stripe Dashboard pointing to `/api/billing/webhook`

## Notes

- The JWT secret should be at least 256 bits for production
- OpenAI API key is required for log analysis
- PGVector extension must be installed in PostgreSQL
- Stripe webhook secret is needed for production webhook verification
- Free tier users are limited to 20MB per month
- Pro tier users have unlimited usage

## License

MIT

