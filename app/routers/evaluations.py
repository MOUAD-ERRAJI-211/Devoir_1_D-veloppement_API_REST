"""Routes de consultation et de gestion des evaluations."""
from fastapi import APIRouter, Depends
from sqlalchemy import select
from sqlalchemy.exc import SQLAlchemyError
from sqlalchemy.orm import Session

from ..database import get_db
from ..errors import ApiError, BODY_NOT_VALID
from ..models import Evaluation, MLModel, User
from ..schemas import EvaluationCreate
from ..serializers import evaluation
from ..utils import Page, pagination, paginate, get_or_404

router = APIRouter(tags=["evaluations"])


@router.get("/evaluations")
def list_evaluations(p: Page = Depends(pagination), db: Session = Depends(get_db)):
    stmt = select(Evaluation).order_by(Evaluation.publishDate.desc())
    return paginate(db, stmt, p, evaluation)


@router.get("/models/{model_id}/evaluations")
def list_model_evaluations(model_id: str, p: Page = Depends(pagination), db: Session = Depends(get_db)):
    get_or_404(db, MLModel, model_id)
    stmt = (
        select(Evaluation)
        .where(Evaluation.model_id == model_id)
        .order_by(Evaluation.publishDate.desc())
    )
    return paginate(db, stmt, p, evaluation)


@router.get("/users/{user_id}/evaluations")
def list_user_evaluations(user_id: str, p: Page = Depends(pagination), db: Session = Depends(get_db)):
    get_or_404(db, User, user_id)
    stmt = (
        select(Evaluation)
        .where(Evaluation.author_id == user_id)
        .order_by(Evaluation.publishDate.desc())
    )
    return paginate(db, stmt, p, evaluation)


@router.post("/evaluations", status_code=201)
def create_evaluation(body: EvaluationCreate, db: Session = Depends(get_db)):
    if db.get(User, body.author) is None:
        raise ApiError(BODY_NOT_VALID, "author does not exist")
    if db.get(MLModel, body.model) is None:
        raise ApiError(BODY_NOT_VALID, "model does not exist")

    data = body.model_dump(exclude={"author", "model"})
    item = Evaluation(**data, author_id=body.author, model_id=body.model)
    db.add(item)
    try:
        db.commit()
    except SQLAlchemyError:
        db.rollback()
        raise
    db.refresh(item)
    return evaluation(item)


@router.delete("/evaluations/{evaluation_id}")
def delete_evaluation(evaluation_id: str, db: Session = Depends(get_db)):
    item = get_or_404(db, Evaluation, evaluation_id)
    db.delete(item)
    try:
        db.commit()
    except SQLAlchemyError:
        db.rollback()
        raise
    return {"id": evaluation_id}
