
from sqlalchemy import Column, Integer, String
from app.database.db import Base

class PredefinedHabit(Base):
    __tablename__ = "predefined_habits"

    id = Column(Integer, primary_key=True, index=True)
    name = Column(String, unique=True, index=True, nullable=False)
    goal = Column(String, nullable=False)
    category = Column(String, index=True, nullable=False) 