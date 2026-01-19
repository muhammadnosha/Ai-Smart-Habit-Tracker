
from sqlalchemy import Column, Integer, String, ForeignKey
from app.database.db import Base

class HabitIntensityStats(Base):
    __tablename__ = "habit_intensity_stats"

    id = Column(Integer, primary_key=True, index=True)
    habit_id = Column(Integer, ForeignKey("habits.id", ondelete="CASCADE"), nullable=False)
    
    intensity_level = Column(String, nullable=False) 
    
    attempts = Column(Integer, default=0, nullable=False) 
    
    successes = Column(Integer, default=0, nullable=False)