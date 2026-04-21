from datetime import date

from fastapi.testclient import TestClient


def test_meal_crud_and_summary(auth_client: TestClient) -> None:
    today = date.today().isoformat()

    payload = {
        "name": "Almoço",
        "meal_type": "lunch",
        "consumed_on": today,
        "items": [
            {
                "food_name": "arroz",
                "grams": 150,
                "calories": 195,
                "protein_g": 4,
                "carbs_g": 42,
                "fat_g": 0.5,
            },
            {
                "food_name": "frango grelhado",
                "grams": 120,
                "calories": 198,
                "protein_g": 37,
                "carbs_g": 0,
                "fat_g": 4.3,
            },
        ],
    }
    r = auth_client.post("/api/meals", json=payload)
    assert r.status_code == 201
    meal = r.json()
    assert meal["name"] == "Almoço"
    assert round(meal["calories"], 1) == 393.0
    assert len(meal["items"]) == 2

    r = auth_client.get("/api/meals", params={"date": today})
    assert r.status_code == 200
    assert len(r.json()) == 1

    r = auth_client.get("/api/meals/summary", params={"date": today})
    assert r.status_code == 200
    summary = r.json()
    assert summary["meal_count"] == 1
    assert round(summary["calories"], 1) == 393.0

    meal_id = meal["id"]
    r = auth_client.patch(
        f"/api/meals/{meal_id}",
        json={"notes": "pós-treino", "name": "Almoço pós-treino"},
    )
    assert r.status_code == 200
    assert r.json()["notes"] == "pós-treino"

    r = auth_client.delete(f"/api/meals/{meal_id}")
    assert r.status_code == 204
    r = auth_client.get("/api/meals")
    assert r.json() == []


def test_meal_isolation_between_users(client: TestClient) -> None:
    client.post("/api/auth/register", json={"email": "u1@x.com", "password": "pw123456"})
    client.post("/api/auth/register", json={"email": "u2@x.com", "password": "pw123456"})

    t1 = client.post(
        "/api/auth/login", data={"username": "u1@x.com", "password": "pw123456"}
    ).json()["access_token"]
    t2 = client.post(
        "/api/auth/login", data={"username": "u2@x.com", "password": "pw123456"}
    ).json()["access_token"]

    r = client.post(
        "/api/meals",
        json={"name": "Lanche", "items": []},
        headers={"Authorization": f"Bearer {t1}"},
    )
    assert r.status_code == 201
    meal_id = r.json()["id"]

    r = client.get(
        f"/api/meals/{meal_id}", headers={"Authorization": f"Bearer {t2}"}
    )
    assert r.status_code == 404

    r = client.get("/api/meals", headers={"Authorization": f"Bearer {t2}"})
    assert r.json() == []
