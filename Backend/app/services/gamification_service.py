from sqlalchemy.orm import Session
from typing import List

from app.models import users, habit_logs, gamification as gamification_models, habits

from app.schemas import gamification as gamification_schemas

BADGES = {
    "First Log": {
        "description": "Log your very first habit activity.",
        "check": lambda db, user: db.query(habit_logs.HabitLog).join(habit_logs.HabitLog.habit).filter(habits.Habit.user_id == user.id).count() == 1
    },
    "Log Master": {
        "description": "Log 10 total habit activities.",
        "check": lambda db, user: db.query(habit_logs.HabitLog).join(habit_logs.HabitLog.habit).filter(habits.Habit.user_id == user.id).count() >= 10
    },
}

def initialize_badges(db: Session):
    for name, data in BADGES.items():
        db_badge = db.query(gamification_models.Badge).filter(gamification_models.Badge.name == name).first()
        if not db_badge:
            new_badge = gamification_models.Badge(name=name, description=data["description"])
            db.add(new_badge)
    db.commit()


def process_log_completion(db: Session, user: users.User) -> List[gamification_schemas.Badge]:
    """
    Awards points for a log and checks for new badges.
    Returns a list of newly awarded badges.
    """
    points_to_award = 10
    user.points += points_to_award
    db.add(user)
    
    newly_earned_badges = []
    
    current_badge_ids = {ub.badge_id for ub in user.earned_badges}

    all_badges = db.query(gamification_models.Badge).all()
    for badge in all_badges:
        if badge.id not in current_badge_ids:
            badge_criteria = BADGES.get(badge.name)
            if badge_criteria and badge_criteria["check"](db, user):
                new_user_badge = gamification_models.UserBadge(user_id=user.id, badge_id=badge.id)
                db.add(new_user_badge)
                newly_earned_badges.append(badge)

    db.commit()
    db.refresh(user)
    
    return newly_earned_badges