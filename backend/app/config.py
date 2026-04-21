from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    model_config = SettingsConfigDict(env_file=".env", extra="ignore")

    database_url: str = "sqlite:///./nutri_snap.db"
    secret_key: str = "change-me-in-production-please"
    access_token_expire_minutes: int = 60 * 24 * 7  # 7 days
    algorithm: str = "HS256"
    cors_origins: str = "http://localhost:5173,http://localhost:4173"


settings = Settings()
