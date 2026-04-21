from fastapi.testclient import TestClient


def test_me_and_update(auth_client: TestClient) -> None:
    r = auth_client.get("/api/users/me")
    assert r.status_code == 200
    assert r.json()["email"] == "user@example.com"

    r = auth_client.patch(
        "/api/users/me",
        json={"name": "Tester", "weight_kg": 70.5, "goal_calories": 2200},
    )
    assert r.status_code == 200
    body = r.json()
    assert body["name"] == "Tester"
    assert body["weight_kg"] == 70.5
    assert body["goal_calories"] == 2200


def test_delete_me_lgpd(auth_client: TestClient) -> None:
    r = auth_client.delete("/api/users/me")
    assert r.status_code == 204
    r = auth_client.get("/api/users/me")
    assert r.status_code == 401
