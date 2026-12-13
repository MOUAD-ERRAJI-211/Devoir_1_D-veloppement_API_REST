from fastapi import APIRouter, Depends
from sqlalchemy import select
from sqlalchemy.orm import Session

from ..database import get_db
from ..models import MLModel, ModelTag
from ..serializers import model_preview
from ..utils import Page, pagination, paginate

router = APIRouter(prefix="/tags", tags=["tags"])


@router.get("")
def list_tags(p: Page = Depends(pagination), db: Session = Depends(get_db)):
    # un tag "existe" tant qu'au moins un modele l'utilise
    stmt = select(ModelTag.tag).distinct().order_by(ModelTag.tag)
    return paginate(db, stmt, p, lambda t: t)


@router.get("/{tag}/models")
def list_models_by_tag(tag: str, p: Page = Depends(pagination), db: Session = Depends(get_db)):
    # pas de 404 ici : un tag inconnu renvoie juste une liste vide
    stmt = (
        select(MLModel)
        .join(ModelTag, ModelTag.model_id == MLModel.id)
        .where(ModelTag.tag == tag.strip().lower())
        .order_by(MLModel.publishDate.desc())
    )
    return paginate(db, stmt, p, model_preview)
