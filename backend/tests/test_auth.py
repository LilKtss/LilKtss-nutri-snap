from fastapi.testclient import TestClient


def test_register_and_login(client: TestClient) -> None:
    r = client.post(
        "/api/auth/register",
        json={"email": "a@b.com", "password": "secret12", "name": "Ana"},
    )
    assert r.status_code == 201
    body = r.json()
    assert body["email"] == "a@b.com"
    assert body["name"] == "Ana"

    r = client.post(
        "/api/auth/login",
        data={"username": "a@b.com", "password": "secret12"},
    )
    assert r.status_code == 200
    assert "access_token" in r.json()


def test_duplicate_email_rejected(client: TestClient) -> None:
    payload = {"email": "a@b.com", "password": "secret12"}
    assert client.post("/api/auth/register", json=payload).status_code == 201
    assert client.post("/api/auth/register", json=payload).status_code == 400


def test_login_bad_password(client: TestClient) -> None:
    client.post(
        "/api/auth/register", json={"email": "a@b.com", "password": "secret12"}
    )
    r = client.post(
        "/api/auth/login", data={"username": "a@b.com", "password": "wrong123"}
    )
    assert r.status_code == 401


def test_me_requires_auth(client: TestClient) -> None:
    assert client.get("/api/users/me").status_code == 401
