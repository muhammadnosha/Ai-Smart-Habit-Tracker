from pydantic import BaseModel
from datetime import datetime

class BadgeBase(BaseModel):
    name: str
    description: str

class Badge(BadgeBase):
    id: int

    class Config:
        from_attributes = True

class UserBadgeResponse(BaseModel):
    earned_at: datetime
 
    badge: 'Badge'

    class Config:
        from_attributes = True


UserBadgeResponse.model_rebuild()