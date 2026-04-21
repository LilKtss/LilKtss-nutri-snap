from fastapi import APIRouter, Depends, File, HTTPException, UploadFile

from app.analyzer import analyze_image
from app.deps import get_current_user
from app.models import User
from app.schemas import AnalyzeResult

router = APIRouter(prefix="/api/analyze", tags=["analyze"])

MAX_BYTES = 8 * 1024 * 1024  # 8 MB


@router.post("/image", response_model=AnalyzeResult)
async def analyze_meal_image(
    file: UploadFile = File(...),
    _: User = Depends(get_current_user),
) -> AnalyzeResult:
    if file.content_type is None or not file.content_type.startswith("image/"):
        raise HTTPException(status_code=400, detail="Uploaded file must be an image")
    data = await file.read()
    if len(data) == 0:
        raise HTTPException(status_code=400, detail="Empty image")
    if len(data) > MAX_BYTES:
        raise HTTPException(status_code=413, detail="Image too large (max 8 MB)")
    return analyze_image(data)
