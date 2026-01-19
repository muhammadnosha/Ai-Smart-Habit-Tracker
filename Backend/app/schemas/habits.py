
from pydantic import BaseModel
from datetime import date
from typing import Optional, List
from .gamification import Badge


class HabitBase(BaseModel):
    name: str
    goal: str
    frequency: str
    start_date: date
    end_date: date
    reminder_settings: Optional[str] = None
    category: Optional[str] = None
    intensity: Optional[str] = None
    unit: Optional[str] = None

class HabitCreate(HabitBase):
    user_id: int

class HabitUpdate(BaseModel):
    name: Optional[str] = None
    goal: Optional[str] = None
    frequency: Optional[str] = None
    start_date: Optional[date] = None
    end_date: Optional[date] = None
    reminder_settings: Optional[str] = None
    category: Optional[str] = None
    intensity: Optional[str] = None
    unit: Optional[str] = None

class Habit(HabitBase):
    id: int
    user_id: int
    class Config:
        from_attributes = True

class HabitLogBase(BaseModel):
    log_date: date
    status: str
    notes: Optional[str] = None

class HabitLogCreate(HabitLogBase):
    pass

class HabitLog(HabitLogBase):
    id: int
    habit_id: int
    class Config:
        from_attributes = True


class HabitLogCreateResponse(BaseModel):
    log: HabitLog
    new_badges: List[Badge] = []