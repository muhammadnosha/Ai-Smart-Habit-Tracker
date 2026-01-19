# 📁 app/routers/profile.py

from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.orm import Session
from typing import Optional, List

from app.database.db import get_db
from app.models.users import User
# --- ⬇️ IMPORT NEW MODELS AND SCHEMAS ⬇️ ---
from app.models import gamification as gamification_models
from app.schemas.users import UserResponse, UserProfileUpdate
from app.schemas.gamification import UserBadgeResponse

router = APIRouter(prefix="/profile", tags=["profile"])

# Helper function to get a user by ID
def get_user_by_id(db: Session, user_id: int) -> Optional[User]:
    return db.query(User).filter(User.id == user_id).first()

@router.get("/{user_id}", response_model=UserResponse)
def get_user_profile(user_id: int, db: Session = Depends(get_db)):
    db_user = get_user_by_id(db, user_id)
    if db_user is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="User not found"
        )
    return db_user

@router.put("/{user_id}", response_model=UserResponse)
def update_user_profile(user_id: int, profile_data: UserProfileUpdate, db: Session = Depends(get_db)):
    db_user = get_user_by_id(db, user_id)
    if db_user is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="User not found"
        )

    update_data = profile_data.dict(exclude_unset=True)
    for key, value in update_data.items():
        setattr(db_user, key, value)
    
    db.commit()
    db.refresh(db_user)
    
    return db_user

@router.get("/{user_id}/badges", response_model=List[UserBadgeResponse])
def get_user_badges(user_id: int, db: Session = Depends(get_db)):
    """
    Retrieve all badges earned by a specific user.
    """
    user = get_user_by_id(db, user_id)
    if user is None:
        raise HTTPException(status_code=404, detail="User not found")

    
    return user.earned_badges