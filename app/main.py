from fastapi import FastAPI

from .database import Base, engine
from .errors import register_handlers
from .routers import users, ml_models, tags, evaluations

Base.metadata.create_all(bind=engine)

app = FastAPI(
    title="ML Model Registry API",
    description="Devoir 1 - API REST pour un registre de modeles de Machine Learning",
    version="1.0.0",
)

register_handlers(app)

app.include_router(users.router)
app.include_router(ml_models.router)
app.include_router(tags.router)
app.include_router(evaluations.router)


@app.get("/", include_in_schema=False)
def root():
    return {"message": "ML Model Registry API", "docs": "/docs"}
