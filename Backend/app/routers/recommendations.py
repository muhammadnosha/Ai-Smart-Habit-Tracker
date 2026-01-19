
from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session
from typing import List

from app.database.db import get_db
from app.models import users
from app.services import recommendation_service
from app.schemas.recommendations import RecommendationResponse

router = APIRouter(prefix="/recommendations", tags=["recommendations"])

@router.get("/{user_id}", response_model=List[RecommendationResponse])
def get_recommendations(user_id: int, db: Session = Depends(get_db)):
    db_user = db.query(users.User).filter(users.User.id == user_id).first()
    if not db_user:
        raise HTTPException(status_code=404, detail="User not found")
    
    recommended_habits = recommendation_service.get_recommendations_for_user(db, db_user)
    return recommended_habits