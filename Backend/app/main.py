# File: app/main.py

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from app.database.db import engine, Base, get_db
from app.routers import auth, profile, habits, recommendations

from app.models import gamification
from app.models.predefined_habits import PredefinedHabit
from app.services import gamification_service

Base.metadata.create_all(bind=engine)

app = FastAPI(title="AI Smart Habit Tracker API")

@app.on_event("startup")
def on_startup():
    """This function runs once when the server starts up."""
    db = next(get_db())
    
    gamification_service.initialize_badges(db)
    
    if db.query(PredefinedHabit).first() is None:
        print("Predefined habits table is empty, populating with default habits...")
        default_habits = [
            {'name': 'Morning Run', 'goal': 'Run for 15 minutes every morning to boost energy.', 'category': 'Fitness'},
            {'name': 'Read a Chapter', 'goal': 'Read one chapter of a book before bed.', 'category': 'Learning'},
            {'name': 'Meditate for 5 Minutes', 'goal': 'Practice mindfulness meditation for 5 minutes daily.', 'category': 'Mindfulness'},
            {'name': 'Drink 8 Glasses of Water', 'goal': 'Stay hydrated by drinking 8 glasses of water throughout the day.', 'category': 'Health'},
            {'name': 'Evening Walk', 'goal': 'Go for a 20-minute walk after dinner.', 'category': 'Fitness'},
            {'name': 'Journaling', 'goal': 'Write down your thoughts for 10 minutes each day.', 'category': 'Mindfulness'},
            {'name': 'Learn a New Word', 'goal': 'Learn and use one new vocabulary word each day.', 'category': 'Learning'},
            {'name': 'Eat a Healthy Breakfast', 'goal': 'Start the day with a nutritious breakfast.', 'category': 'Health'},
            {'name': 'Practice a Language', 'goal': 'Spend 15 minutes practicing a new language with an app.', 'category': 'Learning'},
            {'name': 'Digital Detox', 'goal': 'No screens for 1 hour before sleeping.', 'category': 'Mindfulness'}
        ]
        
        for habit_data in default_habits:
            db_habit = PredefinedHabit(**habit_data)
            db.add(db_habit)
            
        db.commit()
        print("Default habits have been added.")

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

app.include_router(auth.router)
app.include_router(profile.router)
app.include_router(habits.router)
app.include_router(recommendations.router)

@app.get("/")
def read_root():
    return {"message": "AI Smart Habit Tracker API"}