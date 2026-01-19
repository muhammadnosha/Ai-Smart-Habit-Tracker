import random
from sqlalchemy.orm import Session
from app.models import habits
from app.models.rl_stats import HabitIntensityStats

EPSILON = 0.2 
INTENSITY_STEP = 5

def get_next_intensity(db: Session, habit: habits.Habit) -> str:
    """
    Suggests the next intensity for a habit using a Multi-Armed Bandit algorithm.
    """
    if not habit.intensity or not habit.unit:
        return habit.intensity 

    try:
        current_intensity = int(habit.intensity)
    except (ValueError, TypeError):
        return habit.intensity 

    
    intensity_options = [
        str(max(0, current_intensity - INTENSITY_STEP)),
        str(current_intensity), 
        str(current_intensity + INTENSITY_STEP)
    ]
    
    if random.random() < EPSILON:
        
        return random.choice(intensity_options)
    else:
        
        best_intensity = habit.intensity
        max_rate = -1.0
        
        stats = db.query(HabitIntensityStats).filter(HabitIntensityStats.habit_id == habit.id).all()
        
        if not stats:
            return habit.intensity 

        stats_map = {s.intensity_level: s for s in stats}
        
       
        for intensity_level in intensity_options:
            stat = stats_map.get(intensity_level)
            if stat and stat.attempts > 0:
                rate = stat.successes / stat.attempts
                if rate > max_rate:
                    max_rate = rate
                    best_intensity = stat.intensity_level
        
        return best_intensity

def update_intensity_stats(db: Session, habit: habits.Habit, status: str):
    """
    Updates the RL model's statistics after a habit is logged. This is the "reward" step.
    """
    if not habit.intensity:
        return

    
    stat = db.query(HabitIntensityStats).filter(
        HabitIntensityStats.habit_id == habit.id,
        HabitIntensityStats.intensity_level == habit.intensity
    ).first()

    if not stat:
       
       
        stat = HabitIntensityStats(
            habit_id=habit.id, 
            intensity_level=habit.intensity,
            attempts=0,
            successes=0
        )
        db.add(stat)

    stat.attempts += 1
    if status.lower() == 'completed':
        stat.successes += 1
        
    db.commit()
