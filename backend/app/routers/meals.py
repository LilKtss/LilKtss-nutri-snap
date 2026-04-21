from datetime import date

from fastapi import APIRouter, Depends, HTTPException, Query, status
from sqlalchemy import func
from sqlalchemy.orm import Session, selectinload

from app.database import get_db
from app.deps import get_current_user
from app.models import Meal, MealItem, User
from app.schemas import DailySummary, MealCreate, MealRead, MealUpdate

router = APIRouter(prefix="/api/meals", tags=["meals"])


def _recompute_totals(meal: Meal) -> None:
    meal.calories = round(sum(i.calories for i in meal.items), 1)
    meal.protein_g = round(sum(i.protein_g for i in meal.items), 2)
    meal.carbs_g = round(sum(i.carbs_g for i in meal.items), 2)
    meal.fat_g = round(sum(i.fat_g for i in meal.items), 2)


@router.get("", response_model=list[MealRead])
def list_meals(
    on_date: date | None = Query(default=None, alias="date"),
    current: User = Depends(get_current_user),
    db: Session = Depends(get_db),
) -> list[Meal]:
    q = (
        db.query(Meal)
        .options(selectinload(Meal.items))
        .filter(Meal.user_id == current.id)
    )
    if on_date is not None:
        q = q.filter(Meal.consumed_on == on_date)
    return q.order_by(Meal.consumed_on.desc(), Meal.created_at.desc()).all()


@router.get("/summary", response_model=DailySummary)
def daily_summary(
    on_date: date | None = Query(default=None, alias="date"),
    current: User = Depends(get_current_user),
    db: Session = Depends(get_db),
) -> DailySummary:
    target = on_date or date.today()
    row = (
        db.query(
            func.coalesce(func.sum(Meal.calories), 0.0),
            func.coalesce(func.sum(Meal.protein_g), 0.0),
            func.coalesce(func.sum(Meal.carbs_g), 0.0),
            func.coalesce(func.sum(Meal.fat_g), 0.0),
            func.count(Meal.id),
        )
        .filter(Meal.user_id == current.id, Meal.consumed_on == target)
        .one()
    )
    calories, protein_g, carbs_g, fat_g, count = row
    return DailySummary(
        consumed_on=target,
        calories=round(float(calories), 1),
        protein_g=round(float(protein_g), 2),
        carbs_g=round(float(carbs_g), 2),
        fat_g=round(float(fat_g), 2),
        meal_count=int(count),
        goal_calories=current.goal_calories,
        goal_protein_g=current.goal_protein_g,
        goal_carbs_g=current.goal_carbs_g,
        goal_fat_g=current.goal_fat_g,
    )


@router.post("", response_model=MealRead, status_code=status.HTTP_201_CREATED)
def create_meal(
    payload: MealCreate,
    current: User = Depends(get_current_user),
    db: Session = Depends(get_db),
) -> Meal:
    meal = Meal(
        user_id=current.id,
        name=payload.name,
        meal_type=payload.meal_type,
        consumed_on=payload.consumed_on or date.today(),
        notes=payload.notes,
    )
    for item in payload.items:
        meal.items.append(MealItem(**item.model_dump()))
    _recompute_totals(meal)
    db.add(meal)
    db.commit()
    db.refresh(meal)
    return meal


@router.get("/{meal_id}", response_model=MealRead)
def get_meal(
    meal_id: int,
    current: User = Depends(get_current_user),
    db: Session = Depends(get_db),
) -> Meal:
    meal = db.get(Meal, meal_id)
    if meal is None or meal.user_id != current.id:
        raise HTTPException(status_code=404, detail="Meal not found")
    return meal


@router.patch("/{meal_id}", response_model=MealRead)
def update_meal(
    meal_id: int,
    payload: MealUpdate,
    current: User = Depends(get_current_user),
    db: Session = Depends(get_db),
) -> Meal:
    meal = db.get(Meal, meal_id)
    if meal is None or meal.user_id != current.id:
        raise HTTPException(status_code=404, detail="Meal not found")
    data = payload.model_dump(exclude_unset=True)
    items = data.pop("items", None)
    for key, value in data.items():
        setattr(meal, key, value)
    if items is not None:
        meal.items.clear()
        db.flush()
        for item in items:
            meal.items.append(MealItem(**item))
    _recompute_totals(meal)
    db.commit()
    db.refresh(meal)
    return meal


@router.delete("/{meal_id}", status_code=status.HTTP_204_NO_CONTENT)
def delete_meal(
    meal_id: int,
    current: User = Depends(get_current_user),
    db: Session = Depends(get_db),
) -> None:
    meal = db.get(Meal, meal_id)
    if meal is None or meal.user_id != current.id:
        raise HTTPException(status_code=404, detail="Meal not found")
    db.delete(meal)
    db.commit()
