from datetime import date, datetime

from pydantic import BaseModel, ConfigDict, EmailStr, Field


class Token(BaseModel):
    access_token: str
    token_type: str = "bearer"


class UserBase(BaseModel):
    email: EmailStr
    name: str | None = None
    age: int | None = Field(default=None, ge=0, le=150)
    weight_kg: float | None = Field(default=None, gt=0, lt=1000)
    height_cm: float | None = Field(default=None, gt=0, lt=300)
    goal_calories: int | None = Field(default=None, ge=0)
    goal_protein_g: float | None = Field(default=None, ge=0)
    goal_carbs_g: float | None = Field(default=None, ge=0)
    goal_fat_g: float | None = Field(default=None, ge=0)


class UserCreate(BaseModel):
    email: EmailStr
    password: str = Field(min_length=6, max_length=128)
    name: str | None = None
    age: int | None = Field(default=None, ge=0, le=150)
    weight_kg: float | None = Field(default=None, gt=0, lt=1000)
    height_cm: float | None = Field(default=None, gt=0, lt=300)


class UserUpdate(BaseModel):
    name: str | None = None
    age: int | None = Field(default=None, ge=0, le=150)
    weight_kg: float | None = Field(default=None, gt=0, lt=1000)
    height_cm: float | None = Field(default=None, gt=0, lt=300)
    goal_calories: int | None = Field(default=None, ge=0)
    goal_protein_g: float | None = Field(default=None, ge=0)
    goal_carbs_g: float | None = Field(default=None, ge=0)
    goal_fat_g: float | None = Field(default=None, ge=0)


class UserRead(UserBase):
    model_config = ConfigDict(from_attributes=True)

    id: int
    created_at: datetime


class MealItemBase(BaseModel):
    food_name: str
    grams: float = 0.0
    calories: float = 0.0
    protein_g: float = 0.0
    carbs_g: float = 0.0
    fat_g: float = 0.0


class MealItemCreate(MealItemBase):
    pass


class MealItemRead(MealItemBase):
    model_config = ConfigDict(from_attributes=True)

    id: int


class MealCreate(BaseModel):
    name: str
    meal_type: str = "other"
    consumed_on: date | None = None
    notes: str | None = None
    items: list[MealItemCreate] = Field(default_factory=list)


class MealUpdate(BaseModel):
    name: str | None = None
    meal_type: str | None = None
    consumed_on: date | None = None
    notes: str | None = None
    items: list[MealItemCreate] | None = None


class MealRead(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: int
    name: str
    meal_type: str
    consumed_on: date
    calories: float
    protein_g: float
    carbs_g: float
    fat_g: float
    notes: str | None
    created_at: datetime
    items: list[MealItemRead]


class DailySummary(BaseModel):
    consumed_on: date
    calories: float
    protein_g: float
    carbs_g: float
    fat_g: float
    meal_count: int
    goal_calories: int | None = None
    goal_protein_g: float | None = None
    goal_carbs_g: float | None = None
    goal_fat_g: float | None = None


class AnalyzeResultItem(BaseModel):
    food_name: str
    grams: float
    calories: float
    protein_g: float
    carbs_g: float
    fat_g: float
    confidence: float = Field(ge=0, le=1)


class AnalyzeResult(BaseModel):
    items: list[AnalyzeResultItem]
    total_calories: float
    total_protein_g: float
    total_carbs_g: float
    total_fat_g: float
    note: str
