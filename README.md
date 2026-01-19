# AI Smart Habit Tracker

AI Smart Habit Tracker is a mobile application that helps users create, maintain, and visualize healthy habits tailored to their needs and preferences. The app uses artificial intelligence to give personalized suggestions for habit creation and adjustment, track progress over time, and motivate users through reminders, rewards, and social features.

Built with a Kotlin frontend (Android), a Python backend, and PostgreSQL as the DBMS, this project aims to empower individuals — busy professionals, students, and health enthusiasts — to build consistent, productive routines and achieve personal growth.

---

## Key Features

- Create and manage multiple habits (exercise, hydration, reading, prayer, etc.)
- Habit details: name, goal, frequency, start/end dates, customizable reminders
- Daily or frequency-based habit logging
- Progress visualization via charts, graphs, calendars, and progress bars
- Real-time push notifications and reminders
- Points, virtual rewards, and achievement badges for milestones
- User profiles and basic preferences
- Optional integration with external fitness trackers

---

## AI-based Features

- Behavioral analysis (habit logs, completion patterns, preferences) to generate personalized recommendations
- Machine learning models analyze:
  - Completion rates and frequency
  - Times of day habits are performed
  - Habit adherence trends
- Recommendation system suggests new habits or adjustments to existing ones (e.g., change schedule, adapt goal)
- The system continuously learns from user behavior to improve suggestions and increase long-term adherence

---

## Functional Requirements

1. Allow users to sign up via email, social accounts, or phone number.
2. Secure user login with registered credentials.
3. Password reset flow for forgotten passwords.
4. Create and edit user profile (name, age, preferences).
5. Create multiple habits simultaneously with full details.
6. Habit detail fields:
   - Habit name
   - Goal setting (e.g., 30 minutes exercise, 2L water)
   - Frequency (daily, weekly, x times/day)
   - Start and end dates
   - Customizable reminders
7. Edit and delete user-created habits.
8. Maintain a log for each habit according to its frequency.
9. Provide data visualization (charts, graphs, progress bars).
10. Allow users to set notifications for habit reminders.
11. Send real-time push notifications for encouragement and pending tasks.
12. Award points/virtual rewards for completed tasks and milestones.
13. Award badges for significant achievements (e.g., 30-day streak).
14. Use ML models and recommendation systems to analyze behavior and suggest habit changes.

---

## Technology Stack

- Frontend: Kotlin (Android)
- Backend: Python (FastAPI) 
- Database: PostgreSQL
- Integrations: Push notifications, optional external fitness trackers
- Others: Git / GitHub, RESTful APIs

Note: The repository language breakdown is approximately Kotlin 82.6% and Python 17.4%.

---

## Architecture Overview

- Mobile (Kotlin / Android) — user interface, local reminders, and interaction
- Backend (Python) — RESTful APIs, authentication, business logic, ML services
- Database (PostgreSQL) — user profiles, habits, logs, rewards, analytics
- Optional ML pipeline — training and inference for habit recommendations
- Push notification service — for real-time reminders and encouragement

---

## Installation & Setup

Prerequisites
- Android Studio (for building the Kotlin app) or a suitable Kotlin/Gradle toolchain
- Python 3.8+
- PostgreSQL
- pip (or poetry/poetry)
- (Optional) A push notification provider setup (Firebase Cloud Messaging etc.)

Basic steps (adapt for your repo layout):

1. Clone the repository
   git clone https://github.com/muhammadnosha/Ai-Smart-Habit-Tracker.git
   cd Ai-Smart-Habit-Tracker

2. Backend setup (from repository root or backend directory)
   - Create a virtual environment:
     python -m venv venv
     source venv/bin/activate  # macOS/Linux
     venv\Scripts\activate     # Windows
   - Install dependencies:
     pip install -r requirements.txt
   - Configure environment variables (example):
     - DATABASE_URL or POSTGRES_URI
     - SECRET_KEY or JWT_SECRET
     - OTHER ML / SERVICE KEYS
   - Initialize the database (migrations or SQL scripts):
     # Example (if using Alembic/Django/Flask-Migrate)
     alembic upgrade head
     # or follow project's migration instructions
   - Start the backend server:
     npm run server  # if a script is provided, or
     python run.py / uvicorn app:app --reload

3. Mobile (Kotlin / Android) setup
   - Open the Android project in Android Studio
   - Configure API endpoints in the mobile config (e.g., base API URL)
   - Build and run on an emulator or device

4. Push/notifications
   - Configure Firebase Cloud Messaging or another provider
   - Add provider credentials to backend and mobile configuration

Adjust the commands above to match scripts and structure used in this repository.

---

## Usage

- Sign up or log in.
- Create habits with goals and reminders.
- Log habit completion daily or per frequency.
- View progress on charts, graphs, calendar heatmaps, and streaks.
- Earn points and badges to stay motivated.
- Check personalized AI suggestions to refine or add habits.

---

## Future Improvements

- Advanced analytics and visualizations
- Enhanced AI recommendations and personalization
- Live classes / coaching integration
- Deeper integration with wearable and fitness trackers
- Mobile cross-platform support (iOS) and companion web dashboard
- Gamification and social features (leaderboards, groups)

---

