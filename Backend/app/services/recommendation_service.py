
import pandas as pd
from sqlalchemy.orm import Session
from typing import List, Dict

from app.models import users, habits, predefined_habits, habit_logs

def get_recommendations_for_user(db: Session, user: users.User) -> List[predefined_habits.PredefinedHabit]:
    """
    Analyzes user's habit performance and recommends new habits.
    """
    user_habits = db.query(habits.Habit).filter(habits.Habit.user_id == user.id).all()

    if not user_habits:
        return db.query(predefined_habits.PredefinedHabit).limit(2).all()

    log_data = []
    for habit in user_habits:
        for log in habit.logs:
            log_data.append({
                "category": habit.category,
                "status": log.status,
                "log_date": log.log_date
            })
    
    if not log_data:
        return db.query(predefined_habits.PredefinedHabit).filter(
            predefined_habits.PredefinedHabit.category == 'Mindfulness'
        ).limit(1).all()

    df = pd.DataFrame(log_data)
    
    category_performance = {}
    for category in df['category'].unique():
        category_df = df[df['category'] == category]
        completed_count = (category_df['status'] == 'Completed').sum()
        total_logs = len(category_df)
        if total_logs > 0:
            completion_rate = completed_count / total_logs
            category_performance[category] = completion_rate

    if not category_performance:
        return [] 

    best_category = max(category_performance, key=category_performance.get)

    current_habit_names = {h.name for h in user_habits}
    
    recommendations = db.query(predefined_habits.PredefinedHabit).filter(
        predefined_habits.PredefinedHabit.category == best_category,
        ~predefined_habits.PredefinedHabit.name.in_(current_habit_names)
    ).limit(2).all()

    return recommendations