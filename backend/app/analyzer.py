"""Stub food-image analyzer.

This module simulates the vision pipeline described in the product spec:
detect objects -> estimate portion size -> query nutrition DB. Replace
``analyze_image`` with a real model (e.g. a hosted vision model or an
on-device detector) + portion-estimation logic in production.
"""

from __future__ import annotations

import hashlib
import random

from app.nutrition import NUTRITION_DB, compute_for_grams
from app.schemas import AnalyzeResult, AnalyzeResultItem

# Plausible combos the stub can "detect". Each tuple is (food_name, grams).
_PLATE_TEMPLATES: list[list[tuple[str, float]]] = [
    [("arroz", 150), ("feijão", 100), ("frango grelhado", 120), ("salada", 60)],
    [("arroz integral", 150), ("peixe", 130), ("salada", 80)],
    [("macarrão", 180), ("carne bovina", 110), ("queijo", 20)],
    [("pão", 60), ("ovo", 50), ("queijo", 25)],
    [("batata", 180), ("frango grelhado", 130), ("salada", 70)],
]


def _pick_template(image_bytes: bytes) -> list[tuple[str, float]]:
    if not image_bytes:
        return _PLATE_TEMPLATES[0]
    digest = hashlib.sha256(image_bytes).digest()
    idx = digest[0] % len(_PLATE_TEMPLATES)
    return _PLATE_TEMPLATES[idx]


def analyze_image(image_bytes: bytes) -> AnalyzeResult:
    """Return a plausible list of detected foods with nutrients.

    Deterministic for a given image (hash-seeded) so the UI can be exercised
    reproducibly during development.
    """
    template = _pick_template(image_bytes)
    seed = int.from_bytes(hashlib.sha256(image_bytes or b"seed").digest()[:4], "big")
    rng = random.Random(seed)

    items: list[AnalyzeResultItem] = []
    for name, grams in template:
        jittered_grams = max(20.0, round(grams * rng.uniform(0.85, 1.15), 0))
        n = compute_for_grams(name, jittered_grams)
        if n is None:
            continue
        items.append(
            AnalyzeResultItem(
                food_name=name,
                grams=jittered_grams,
                calories=n.calories,
                protein_g=n.protein_g,
                carbs_g=n.carbs_g,
                fat_g=n.fat_g,
                confidence=round(rng.uniform(0.62, 0.95), 2),
            )
        )

    return AnalyzeResult(
        items=items,
        total_calories=round(sum(i.calories for i in items), 1),
        total_protein_g=round(sum(i.protein_g for i in items), 2),
        total_carbs_g=round(sum(i.carbs_g for i in items), 2),
        total_fat_g=round(sum(i.fat_g for i in items), 2),
        note=(
            "Resultado gerado por um analisador stub determinístico. "
            "Substitua por um modelo de visão real em produção. "
            f"Banco nutricional com {len(NUTRITION_DB)} itens."
        ),
    )
