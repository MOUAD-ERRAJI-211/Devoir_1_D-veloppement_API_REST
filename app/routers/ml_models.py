from fastapi import APIRouter, Depends
from sqlalchemy import select
from sqlalchemy.orm import Session

from ..database import get_db
from ..errors import ApiError, BODY_NOT_VALID
from ..models import MLModel, User
from ..schemas import ModelCreate, ModelUpdate
from ..serializers import model_full, model_preview
from ..utils import Page, pagination, paginate, get_or_404

# fichier nomme ml_models.py pour ne pas confondre avec app/models.py (les tables)
router = APIRouter(prefix="/models", tags=["models"])


@router.get("")
def list_models(p: Page = Depends(pagination), db: Session = Depends(get_db)):
    stmt = select(MLModel).order_by(MLModel.publishDate.desc())
    return paginate(db, stmt, p, model_preview)


@router.get("/{model_id}")
def get_model(model_id: str, db: Session = Depends(get_db)):
    return model_full(get_or_404(db, MLModel, model_id))


@router.post("", status_code=201)
def create_model(body: ModelCreate, db: Session = Depends(get_db)):
    # owner vient du body, donc s'il n'existe pas c'est le body qui est invalide
    if db.get(User, body.owner) is None:
        raise ApiError(BODY_NOT_VALID, "owner does not exist")

    data = body.model_dump(exclude={"owner", "tags"})
    m = MLModel(**data, owner_id=body.owner)
    m.set_tags(body.tags)
    db.add(m)
    db.commit()
    db.refresh(m)
    return model_full(m)


@router.patch("/{model_id}")
def update_model(model_id: str, body: ModelUpdate, db: Session = Depends(get_db)):
    m = get_or_404(db, MLModel, model_id)
    data = body.model_dump(exclude_unset=True)
    if "tags" in data:
        m.set_tags(data.pop("tags"))
    for key, value in data.items():
        setattr(m, key, value)
    db.commit()
    db.refresh(m)
    return model_full(m)


@router.delete("/{model_id}")
def delete_model(model_id: str, db: Session = Depends(get_db)):
    m = get_or_404(db, MLModel, model_id)
    db.delete(m)  # ses evaluations sont supprimees aussi
    db.commit()
    return {"id": model_id}


# TODO (partie 2) : GET /models/{model_id}/evaluations -> dans routers/evaluations.py
