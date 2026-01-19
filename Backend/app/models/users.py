
from sqlalchemy import Column, Integer, String, Text
from sqlalchemy.orm import relationship
from app.database.db import Base

class User(Base):
    __tablename__ = "users"

    id = Column(Integer, primary_key=True, index=True)
    email = Column(String, unique=True, index=True, nullable=False)
    password = Column(String, nullable=False)
    
    name = Column(String, nullable=True)
    age = Column(Integer, nullable=True)
    preferences = Column(Text, nullable=True)
    
    points = Column(Integer, default=0, nullable=False)
    
    habits = relationship("Habit", back_populates="owner", cascade="all, delete-orphan")
    
    earned_badges = relationship("UserBadge", back_populates="user", cascade="all, delete-orphan")