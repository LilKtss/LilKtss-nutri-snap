"""Mini nutrition database keyed by lowercase food name.

Values are per 100g. Based loosely on the Brazilian TACO table and USDA entries.
This is intentionally small and serves as a stub for the AI-analysis pipeline —
in production this would be replaced by a query against TACO/Nutritionix/USDA.
"""

from dataclasses import dataclass


@dataclass(frozen=True)
class Nutrients:
    calories: float  # kcal per 100 g
    protein_g: float
    carbs_g: float
    fat_g: float


NUTRITION_DB: dict[str, Nutrients] = {
    "arroz": Nutrients(130, 2.7, 28.2, 0.3),
    "arroz branco": Nutrients(130, 2.7, 28.2, 0.3),
    "arroz integral": Nutrients(124, 2.6, 25.8, 1.0),
    "feijao": Nutrients(76, 4.8, 13.6, 0.5),
    "feijão": Nutrients(76, 4.8, 13.6, 0.5),
    "frango": Nutrients(165, 31.0, 0.0, 3.6),
    "frango grelhado": Nutrients(165, 31.0, 0.0, 3.6),
    "peito de frango": Nutrients(165, 31.0, 0.0, 3.6),
    "carne": Nutrients(250, 26.0, 0.0, 15.0),
    "carne bovina": Nutrients(250, 26.0, 0.0, 15.0),
    "peixe": Nutrients(206, 22.0, 0.0, 12.0),
    "salmao": Nutrients(206, 22.0, 0.0, 12.0),
    "salmão": Nutrients(206, 22.0, 0.0, 12.0),
    "ovo": Nutrients(155, 13.0, 1.1, 11.0),
    "salada": Nutrients(20, 1.4, 3.0, 0.2),
    "alface": Nutrients(15, 1.4, 2.9, 0.2),
    "tomate": Nutrients(18, 0.9, 3.9, 0.2),
    "batata": Nutrients(87, 1.9, 20.1, 0.1),
    "batata frita": Nutrients(312, 3.4, 41.0, 15.0),
    "pao": Nutrients(265, 9.0, 49.0, 3.2),
    "pão": Nutrients(265, 9.0, 49.0, 3.2),
    "macarrao": Nutrients(131, 5.0, 25.0, 1.1),
    "macarrão": Nutrients(131, 5.0, 25.0, 1.1),
    "massa": Nutrients(131, 5.0, 25.0, 1.1),
    "queijo": Nutrients(402, 25.0, 1.3, 33.0),
    "leite": Nutrients(61, 3.2, 4.8, 3.3),
    "banana": Nutrients(89, 1.1, 22.8, 0.3),
    "maca": Nutrients(52, 0.3, 14.0, 0.2),
    "maçã": Nutrients(52, 0.3, 14.0, 0.2),
    "laranja": Nutrients(47, 0.9, 12.0, 0.1),
}


def lookup(food_name: str) -> Nutrients | None:
    return NUTRITION_DB.get(food_name.strip().lower())


def compute_for_grams(food_name: str, grams: float) -> Nutrients | None:
    info = lookup(food_name)
    if info is None:
        return None
    ratio = grams / 100.0
    return Nutrients(
        calories=round(info.calories * ratio, 1),
        protein_g=round(info.protein_g * ratio, 2),
        carbs_g=round(info.carbs_g * ratio, 2),
        fat_g=round(info.fat_g * ratio, 2),
    )
