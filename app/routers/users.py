from fastapi import APIRouter, Depends
from sqlalchemy import select
from sqlalchemy.orm import Session

from ..database import get_db
from ..errors import ApiError, BODY_NOT_VALID
from ..models import User, MLModel
from ..schemas import UserCreate, UserUpdate
from ..serializers import user_full, user_preview, model_preview
from ..utils import Page, pagination, paginate, get_or_404

router = APIRouter(prefix="/users", tags=["users"])


def _to_columns(data: dict) -> dict:
    # la date et la location doivent etre converties avant d'aller en base
    if data.get("dateOfBirth") is not None:
        data["dateOfBirth"] = data["dateOfBirth"].isoformat()
    if data.get("location") is not None:
        data["location"] = {k: v for k, v in data["location"].items() if v is not None}
    return data


@router.get("")
def list_users(p: Page = Depends(pagination), db: Session = Depends(get_db)):
    stmt = select(User).order_by(User.registerDate.desc())
    return paginate(db, stmt, p, user_preview)


@router.get("/{user_id}")
def get_user(user_id: str, db: Session = Depends(get_db)):
    return user_full(get_or_404(db, User, user_id))


@router.post("", status_code=201)
def create_user(body: UserCreate, db: Session = Depends(get_db)):
    if db.scalar(select(User).where(User.email == body.email)):
        raise ApiError(BODY_NOT_VALID, "email already used")
    user = User(**_to_columns(body.model_dump()))
    db.add(user)
    db.commit()
    db.refresh(user)
    return user_full(user)


@router.patch("/{user_id}")
def update_user(user_id: str, body: UserUpdate, db: Session = Depends(get_db)):
    user = get_or_404(db, User, user_id)
    # exclude_unset : on ne touche qu'aux champs envoyes
    for key, value in _to_columns(body.model_dump(exclude_unset=True)).items():
        setattr(user, key, value)
    db.commit()
    db.refresh(user)
    return user_full(user)


@router.delete("/{user_id}")
def delete_user(user_id: str, db: Session = Depends(get_db)):
    user = get_or_404(db, User, user_id)
    db.delete(user)  # cascade -> ses modeles (et leurs evaluations) + ses evaluations
    db.commit()
    return {"id": user_id}


@router.get("/{user_id}/models")
def list_user_models(user_id: str, p: Page = Depends(pagination), db: Session = Depends(get_db)):
    get_or_404(db, User, user_id)
    stmt = (
        select(MLModel)
        .where(MLModel.owner_id == user_id)
        .order_by(MLModel.publishDate.desc())
    )
    return paginate(db, stmt, p, model_preview)


# TODO (partie 2) : GET /users/{user_id}/evaluations
# -> a mettre dans routers/evaluations.py plutot qu'ici, voir le README
