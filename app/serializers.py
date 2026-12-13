"""Transforme les objets de la base en dict au format demande par le sujet."""
from .models import Evaluation, User, MLModel


def iso(dt) -> str:
    # sqlite rend des dates sans fuseau, on sait qu'elles sont en UTC
    return dt.replace(tzinfo=None).isoformat(timespec="milliseconds") + "Z"


def user_preview(u: User) -> dict:
    return {
        "id": u.id,
        "title": u.title,
        "firstName": u.firstName,
        "lastName": u.lastName,
        "picture": u.picture,
    }


def user_full(u: User) -> dict:
    return {
        **user_preview(u),
        "email": u.email,
        "organization": u.organization,
        "dateOfBirth": u.dateOfBirth,
        "registerDate": iso(u.registerDate),
        "phone": u.phone,
        "location": u.location,
    }


def model_preview(m: MLModel) -> dict:
    desc = m.description
    if desc and len(desc) > 50:
        desc = desc[:47] + "..."
    return {
        "id": m.id,
        "name": m.name,
        "description": desc,
        "framework": m.framework,
        "version": m.version,
        "downloads": m.downloads,
        "tags": m.tags,
        "publishDate": iso(m.publishDate),
        "owner": user_preview(m.owner),
    }


def model_full(m: MLModel) -> dict:
    return {
        "id": m.id,
        "name": m.name,
        "description": m.description,
        "framework": m.framework,
        "version": m.version,
        "artifactUrl": m.artifactUrl,
        "downloads": m.downloads,
        "tags": m.tags,
        "publishDate": iso(m.publishDate),
        "owner": user_preview(m.owner),
    }


def evaluation(e: Evaluation) -> dict:
    return {
        "id": e.id,
        "metric": e.metric,
        "value": e.value,
        "datasetName": e.datasetName,
        "comment": e.comment,
        "author": user_preview(e.author),
        "model": e.model_id,
        "publishDate": iso(e.publishDate),
    }
