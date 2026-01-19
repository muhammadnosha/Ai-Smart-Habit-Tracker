# File: app/routers/habits.py

from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.orm import Session
from typing import List, Dict

from app.database.db import get_db
from app.models import users, habits, habit_logs
from app.schemas import habits as habit_schemas
from app.services import gamification_service
from app.services import intensity_service

router = APIRouter(prefix="/habits", tags=["habits"])

@router.post("/", response_model=habit_schemas.Habit, status_code=status.HTTP_201_CREATED)
def create_habit_for_user(habit: habit_schemas.HabitCreate, db: Session = Depends(get_db)):
    db_user = db.query(users.User).filter(users.User.id == habit.user_id).first()
    if not db_user:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"User with id {habit.user_id} not found"
        )
    db_habit = habits.Habit(**habit.model_dump())
    db.add(db_habit)
    db.commit()
    db.refresh(db_habit)
    return db_habit

@router.get("/user/{user_id}", response_model=List[habit_schemas.Habit])
def get_user_habits(user_id: int, db: Session = Depends(get_db)):
    db_user = db.query(users.User).filter(users.User.id == user_id).first()
    if not db_user:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"User with id {user_id} not found"
        )
    user_habits = db.query(habits.Habit).filter(habits.Habit.user_id == user_id).all()
    return user_habits

@router.put("/{habit_id}", response_model=habit_schemas.Habit)
def update_habit(habit_id: int, habit_update: habit_schemas.HabitUpdate, db: Session = Depends(get_db)):
    db_habit = db.query(habits.Habit).filter(habits.Habit.id == habit_id).first()
    if not db_habit:
        raise HTTPException(status_code=404, detail="Habit not found")
    update_data = habit_update.model_dump(exclude_unset=True)
    for key, value in update_data.items():
        setattr(db_habit, key, value)
    db.add(db_habit)
    db.commit()
    db.refresh(db_habit)
    return db_habit

@router.delete("/{habit_id}", status_code=status.HTTP_204_NO_CONTENT)
def delete_habit(habit_id: int, db: Session = Depends(get_db)):
    db_habit = db.query(habits.Habit).filter(habits.Habit.id == habit_id).first()
    if not db_habit:
        raise HTTPException(status_code=404, detail="Habit not found")
    db.delete(db_habit)
    db.commit()
    return {"detail": "Habit deleted successfully"}


@router.post("/{habit_id}/logs", response_model=habit_schemas.HabitLogCreateResponse)
def create_habit_log(habit_id: int, log: habit_schemas.HabitLogCreate, db: Session = Depends(get_db)):
    """
    Create a new log, update RL stats, award points, and check for new badges.
    """
    db_habit = db.query(habits.Habit).filter(habits.Habit.id == habit_id).first()
    if not db_habit:
        raise HTTPException(status_code=404, detail="Habit not found")
    
    db_log = habit_logs.HabitLog(**log.model_dump(), habit_id=habit_id)
    db.add(db_log)
    db.commit()
    db.refresh(db_log)

    intensity_service.update_intensity_stats(db, db_habit, log.status)

    new_badges = gamification_service.process_log_completion(db, db_habit.owner)
    
    return habit_schemas.HabitLogCreateResponse(log=db_log, new_badges=new_badges)

@router.get("/{habit_id}/logs", response_model=List[habit_schemas.HabitLog])
def get_habit_logs(habit_id: int, db: Session = Depends(get_db)):
    db_habit = db.query(habits.Habit).filter(habits.Habit.id == habit_id).first()
    if not db_habit:
        raise HTTPException(status_code=404, detail="Habit not found")
    
    return db.query(habit_logs.HabitLog).filter(habit_logs.HabitLog.habit_id == habit_id).all()
    
@router.get("/{habit_id}/suggested_intensity", response_model=Dict[str, str])
def suggest_intensity(habit_id: int, db: Session = Depends(get_db)):
    """
    Gets a new intensity suggestion for a specific habit from the RL model.
    """
    db_habit = db.query(habits.Habit).filter(habits.Habit.id == habit_id).first()
    if not db_habit:
        raise HTTPException(status_code=404, detail="Habit not found")
    
    suggested_intensity = intensity_service.get_next_intensity(db, db_habit)
    
    if suggested_intensity != db_habit.intensity:
        return {"suggestion": suggested_intensity}
    
    return {}