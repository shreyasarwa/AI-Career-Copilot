# AI Career Copilot

**Live Demo:** [https://ai-career-copilot-tan.vercel.app](https://ai-career-copilot-tan.vercel.app)

AI Career Copilot is an intelligent web application designed to streamline the job search process. It helps users manage their job applications by automating job analysis, evaluating match potential, tailoring resumes using OpenAI, and keeping track of application statuses.

## Tech Stack

The platform is built with a modern full-stack architecture:

### Frontend
- **Framework**: [React](https://react.dev/) (v19)
- **Build Tool**: [Vite](https://vitejs.dev/)
- **Routing**: [React Router](https://reactrouter.com/) (v7)

### Backend
- **Framework**: [Spring Boot](https://spring.io/projects/spring-boot) (v3.4.4)
- **Language**: Java 17
- **Database**: SQLite (via JPA / Hibernate)
- **AI Integration**: OpenAI API for match evaluation and resume tailoring

## Features

- **Job Tracking**: Manage your job applications and track their current status (e.g., Applied, Interviewing, Offered, Rejected).
- **Match Evaluation**: Leverage AI to analyze job descriptions against your profile and provide a match score.
- **Tailored Resumes**: Automatically generate a tailored version of your resume optimized for specific job requirements using OpenAI.
- **Application Flow**: Track the end-to-end user flow from discovering a job to applying.

## Getting Started

### Prerequisites

- [Node.js](https://nodejs.org/) (v18 or higher recommended)
- [Java Development Kit (JDK) 17](https://jdk.java.net/17/)
- [Maven](https://maven.apache.org/) (for backend dependency management)
- An active OpenAI API Key

### Backend Setup

1. Navigate to the `backend` directory:
   ```bash
   cd backend
   ```

2. Configure environment variables. Ensure you have your `OPENAI_API_KEY` set up for the application either in your environment or within the application properties (e.g., `src/main/resources/application.properties`).

3. Run the Spring Boot application using Maven:
   ```bash
   mvn spring-boot:run
   ```
   The backend will typically start on `http://localhost:8080`.

### Frontend Setup

1. Navigate to the `frontend` directory:
   ```bash
   cd frontend
   ```

2. Install the necessary dependencies:
   ```bash
   npm install
   ```

3. Start the development server:
   ```bash
   npm run dev
   ```
   The frontend will be accessible at the port specified by Vite (usually `http://localhost:5173`).

## Project Structure

```
AI Career Copilot/
├── backend/          # Spring Boot application providing REST APIs and AI integration
│   ├── src/          # Java source code and configuration files
│   └── pom.xml       # Maven dependencies
└── frontend/         # React SPA serving the user interface
    ├── src/          # React components, pages, and related assets
    └── package.json  # Node.js dependencies
```

## Contributing
Contributions and suggestions are welcome. Please ensure that all tests pass and your code conforms to the existing project style before submitting a pull request.
