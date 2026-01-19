
from pydantic import BaseModel, EmailStr
from typing import Optional

class UserCreate(BaseModel):
    email: EmailStr
    password: str

class UserLogin(BaseModel):
    email: EmailStr
    password: str

class UserPasswordReset(BaseModel):
    email: EmailStr
    new_password: str

class UserProfileUpdate(BaseModel):
    name: Optional[str] = None
    age: Optional[int] = None
    preferences: Optional[str] = None

class UserResponse(BaseModel):
    id: int
    email: str
    name: Optional[str] = None
    age: Optional[int] = None
    preferences: Optional[str] = None
    points: int

    class Config:
        from_attributes = True