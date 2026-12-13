"""Petites fonctions reutilisees par tous les routers."""
import re
from dataclasses import dataclass

from fastapi import Query
from sqlalchemy import select, func
from sqlalchemy.orm import Session

from .errors import ApiError, PARAMS_NOT_VALID, RESOURCE_NOT_FOUND

ID_RE = re.compile(r"^[0-9a-f]{24}$")


def check_id(value: str) -> str:
    """Leve PARAMS_NOT_VALID si l'id n'a pas le bon format (24 hexa)."""
    if not ID_RE.match(value):
        raise ApiError(PARAMS_NOT_VALID, f"invalid id '{value}'")
    return value


def get_or_404(db: Session, table, obj_id: str):
    check_id(obj_id)
    obj = db.get(table, obj_id)
    if obj is None:
        raise ApiError(RESOURCE_NOT_FOUND)
    return obj


@dataclass
class Page:
    page: int
    limit: int


def pagination(
    page: int = Query(0, ge=0),
    limit: int = Query(20, ge=5, le=50),
) -> Page:
    # page commence a 0, limit entre 5 et 50 (20 par defaut)
    return Page(page=page, limit=limit)


def paginate(db: Session, stmt, p: Page, to_dict):
    """Execute stmt avec offset/limit et renvoie la structure List du sujet."""
    total = db.scalar(select(func.count()).select_from(stmt.order_by(None).subquery()))
    rows = db.scalars(stmt.offset(p.page * p.limit).limit(p.limit)).all()
    return {
        "data": [to_dict(r) for r in rows],
        "total": total,
        "page": p.page,
        "limit": p.limit,
    }
