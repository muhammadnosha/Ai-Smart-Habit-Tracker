
from sqlalchemy import Column, Integer, String, Date, ForeignKey
from sqlalchemy.orm import relationship
from app.database.db import Base
import datetime

class HabitLog(Base):
    __tablename__ = "habit_logs"

    id = Column(Integer, primary_key=True, index=True)
    log_date = Column(Date, nullable=False, default=datetime.date.today)
    status = Column(String, nullable=False) 
    notes = Column(String, nullable=True)
    
    habit_id = Column(Integer, ForeignKey("habits.id"))
    
    habit = relationship("Habit", back_populates="logs")