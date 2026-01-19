from pydantic import BaseModel

class RecommendationResponse(BaseModel):
    name: str
    goal: str
    category: str

    class Config:
        from_attributes = True