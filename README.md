# Nutri-Snap

MVP de um app para registrar refeições via **foto do prato**. O usuário abre a
câmera, tira uma foto, o backend detecta os alimentos e estima calorias,
proteínas, carboidratos e gorduras. O usuário confirma/edita e salva no diário.

Stack:

- **Backend**: FastAPI + SQLAlchemy (SQLite) + JWT
- **App**: Android nativo (Kotlin + Jetpack Compose) consumindo a API

O pipeline de visão computacional (detecção + estimativa de porção) está
representado hoje por um **analisador stub determinístico** em
[`backend/app/analyzer.py`](backend/app/analyzer.py) — produz resultados
plausíveis com base no hash da imagem. Em produção, ele deve ser substituído
por um modelo real (por ex. hospedado ou on-device) + uma consulta à tabela
TACO / Nutritionix / USDA.

## Backend

Requisitos: Python 3.11+.

```bash
cd backend
python -m venv .venv
source .venv/bin/activate
pip install -e ".[dev]"
uvicorn app.main:app --reload
```

O backend sobe em `http://localhost:8000`. Docs interativas em
`http://localhost:8000/docs`.

### Principais endpoints

| Método | Caminho                 | Descrição                                     |
| ------ | ----------------------- | --------------------------------------------- |
| POST   | `/api/auth/register`    | Cria conta (CRUD Create)                      |
| POST   | `/api/auth/login`       | Login (form `username`/`password`, JWT)        |
| GET    | `/api/users/me`         | Ler perfil (CRUD Read)                        |
| PATCH  | `/api/users/me`         | Atualizar perfil/metas (CRUD Update)          |
| DELETE | `/api/users/me`         | Excluir conta e dados (LGPD, CRUD Delete)     |
| GET    | `/api/meals`            | Listar refeições (filtro `?date=YYYY-MM-DD`)  |
| GET    | `/api/meals/summary`    | Total diário + metas                          |
| POST   | `/api/meals`            | Registrar refeição                            |
| PATCH  | `/api/meals/{id}`       | Editar refeição                               |
| DELETE | `/api/meals/{id}`       | Remover refeição                              |
| POST   | `/api/analyze/image`    | Upload de imagem → itens detectados + macros  |
| GET    | `/api/health`           | Liveness                                      |

### Testes

```bash
cd backend
pytest
ruff check .
```

## Android app

Requisitos: Android Studio (Koala+), JDK 17, Android SDK com platform 34.

```bash
cd android
./gradlew :app:assembleDebug
```

Instale o APK gerado em `app/build/outputs/apk/debug/app-debug.apk` em um
dispositivo ou emulador.

### Configurar a URL do backend

Por padrão o app aponta para `http://10.0.2.2:8000/` (o backend rodando na
máquina host, acessado pelo emulador Android). Para um backend em outro host,
passe a propriedade Gradle `nutrisnap.apiBaseUrl`:

```bash
./gradlew :app:assembleDebug -Pnutrisnap.apiBaseUrl="https://meu-backend.exemplo.com/"
```

ou adicione em `~/.gradle/gradle.properties`:

```
nutrisnap.apiBaseUrl=https://meu-backend.exemplo.com/
```

O manifest já permite tráfego cleartext (`usesCleartextTraffic=true`) para
facilitar dev com o loopback do emulador. Remova em produção e use HTTPS.

### Telas

1. **Login / Cadastro** — autenticação com email/senha.
2. **Diário** — total do dia vs. meta, lista de refeições agrupadas por data.
3. **Capturar** — tirar foto (`TakePicture` + FileProvider) ou escolher da
   galeria (`PickVisualMedia`), rodar `/api/analyze/image`, revisar os itens
   detectados e salvar.
4. **Perfil** — editar dados antropométricos, metas diárias (kcal, P, C, G) e
   excluir conta (LGPD).

## CRUDs cobertos

**Usuário (User Profile)** — `POST/GET/PATCH/DELETE /api/users/me` +
`POST /api/auth/register`, `POST /api/auth/login`.

**Refeição (Log de Refeições)** — `POST/GET/PATCH/DELETE /api/meals` +
`GET /api/meals/summary`, `POST /api/analyze/image`.

## Estrutura do repo

```
backend/     # FastAPI
  app/
    routers/          # auth, users, meals, analyze
    analyzer.py       # stub de visão → nutrientes
    nutrition.py      # tabela nutricional embutida (~ TACO)
    models.py         # SQLAlchemy: User, Meal, MealItem
  tests/
android/     # Android (Kotlin + Compose)
  app/src/main/java/com/nutrisnap/
    data/             # Retrofit API, Repository, TokenStore, ServiceLocator
    ui/               # login, register, diary, capture, profile + tema
```
