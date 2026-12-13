"""
PARTIE 2 - Evaluations (a completer)

Les routes sont deja declarees, il faut juste remplir les fonctions.
Pour l'instant elles renvoient 501 (Not Implemented).
Regarde routers/ml_models.py, c'est exactement le meme principe.
"""
from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy import select  # noqa: F401  (tu en auras besoin)
from sqlalchemy.orm import Session

from ..database import get_db
from ..models import Evaluation, MLModel, User  # noqa: F401
from ..utils import Page, pagination, paginate, get_or_404  # noqa: F401

router = APIRouter(tags=["evaluations"])


def _todo():
    raise HTTPException(status_code=501, detail="NOT_IMPLEMENTED")


@router.get("/evaluations")
def list_evaluations(p: Page = Depends(pagination), db: Session = Depends(get_db)):
    # select(Evaluation).order_by(Evaluation.publishDate.desc()) puis paginate(...)
    _todo()


@router.get("/models/{model_id}/evaluations")
def list_model_evaluations(model_id: str, p: Page = Depends(pagination), db: Session = Depends(get_db)):
    # get_or_404(db, MLModel, model_id) d'abord, puis filtrer sur Evaluation.model_id
    _todo()


@router.get("/users/{user_id}/evaluations")
def list_user_evaluations(user_id: str, p: Page = Depends(pagination), db: Session = Depends(get_db)):
    # pareil avec User et Evaluation.author_id
    _todo()


@router.post("/evaluations", status_code=201)
def create_evaluation(db: Session = Depends(get_db)):
    # 1. ajouter le parametre  body: EvaluationCreate  (a ecrire dans schemas.py)
    # 2. verifier que author et model existent sinon ApiError(BODY_NOT_VALID, ...)
    # 3. Evaluation(..., author_id=body.author, model_id=body.model), add, commit, refresh
    # 4. return evaluation(e)  (serializer a ecrire dans serializers.py)
    _todo()


@router.delete("/evaluations/{evaluation_id}")
def delete_evaluation(evaluation_id: str, db: Session = Depends(get_db)):
    # get_or_404, db.delete, commit, return {"id": evaluation_id}
    _todo()
