import io

from fastapi.testclient import TestClient


def _fake_image() -> io.BytesIO:
    buf = io.BytesIO(b"\x89PNG\r\n\x1a\n" + b"nutri-snap-test-image" * 32)
    buf.seek(0)
    return buf


def test_analyze_image_returns_items(auth_client: TestClient) -> None:
    r = auth_client.post(
        "/api/analyze/image",
        files={"file": ("plate.png", _fake_image(), "image/png")},
    )
    assert r.status_code == 200
    body = r.json()
    assert len(body["items"]) > 0
    assert body["total_calories"] > 0
    for item in body["items"]:
        assert 0.0 <= item["confidence"] <= 1.0
        assert item["grams"] > 0


def test_analyze_image_rejects_non_image(auth_client: TestClient) -> None:
    r = auth_client.post(
        "/api/analyze/image",
        files={"file": ("bad.txt", io.BytesIO(b"hello"), "text/plain")},
    )
    assert r.status_code == 400


def test_analyze_image_is_deterministic(auth_client: TestClient) -> None:
    r1 = auth_client.post(
        "/api/analyze/image",
        files={"file": ("plate.png", _fake_image(), "image/png")},
    ).json()
    r2 = auth_client.post(
        "/api/analyze/image",
        files={"file": ("plate.png", _fake_image(), "image/png")},
    ).json()
    assert r1 == r2
