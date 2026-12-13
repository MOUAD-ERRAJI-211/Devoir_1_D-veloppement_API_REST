"""Schemas pydantic pour valider les corps de requete (POST / PATCH)."""
from datetime import date
from typing import Annotated, Literal

from pydantic import (
    BaseModel, ConfigDict, EmailStr, Field, HttpUrl, TypeAdapter,
    AfterValidator, model_validator,
)

_url_adapter = TypeAdapter(HttpUrl)


def _check_url(v: str) -> str:
    # on valide avec HttpUrl mais on garde la chaine telle quelle
    _url_adapter.validate_python(v)
    return v


Url = Annotated[str, AfterValidator(_check_url)]
ObjectId = Annotated[str, Field(pattern=r"^[0-9a-f]{24}$")]

Title = Literal["mr", "miss", "dr", ""]
Name = Annotated[str, Field(min_length=2, max_length=50)]
Framework = Literal["pytorch", "tensorflow", "sklearn", "xgboost", "other"]
Version = Annotated[str, Field(pattern=r"^\d+\.\d+\.\d+$")]
Tag = Annotated[str, Field(min_length=1, max_length=50)]


class Strict(BaseModel):
    # une cle inconnue dans le body => BODY_NOT_VALID
    # (c'est aussi comme ca qu'on interdit email / owner dans les PATCH)
    model_config = ConfigDict(extra="forbid")


# ---------------- Users ----------------

class Location(Strict):
    street: Annotated[str, Field(min_length=5, max_length=100)] | None = None
    city: Annotated[str, Field(min_length=2, max_length=30)] | None = None
    state: Annotated[str, Field(min_length=2, max_length=30)] | None = None
    country: Annotated[str, Field(min_length=2, max_length=30)] | None = None
    timezone: Annotated[
        str, Field(pattern=r"^[+-](?:(?:0?\d|1[0-3]):[0-5]\d|14:00)$")
    ] | None = None


def _check_birth(v: date | None) -> date | None:
    if v is not None and not (date(1900, 1, 1) <= v <= date.today()):
        raise ValueError("dateOfBirth must be between 1900-01-01 and today")
    return v


BirthDate = Annotated[date, AfterValidator(_check_birth)]


class UserCreate(Strict):
    title: Title = ""
    firstName: Name
    lastName: Name
    email: EmailStr
    organization: Annotated[str, Field(min_length=2, max_length=100)] | None = None
    dateOfBirth: BirthDate | None = None
    phone: Annotated[str, Field(max_length=50)] | None = None
    picture: Url | None = None
    location: Location | None = None


class UserUpdate(Strict):
    # pas de champ email ici : extra="forbid" le rejette.
    # firstName/lastName ne sont pas "| None" : on peut les omettre mais pas envoyer null
    title: Title = None
    firstName: Name = None
    lastName: Name = None
    organization: Annotated[str, Field(min_length=2, max_length=100)] | None = None
    dateOfBirth: BirthDate | None = None
    phone: Annotated[str, Field(max_length=50)] | None = None
    picture: Url | None = None
    location: Location | None = None


# ---------------- Models ----------------

class ModelCreate(Strict):
    name: Annotated[str, Field(min_length=3, max_length=50)]
    description: Annotated[str, Field(min_length=6, max_length=1000)] | None = None
    framework: Framework
    version: Version
    artifactUrl: Annotated[Url, Field(min_length=6, max_length=200)] | None = None
    downloads: Annotated[int, Field(ge=0)] = 0
    tags: list[Tag] = []
    owner: ObjectId


class ModelUpdate(Strict):
    # owner absent => interdit de le modifier
    name: Annotated[str, Field(min_length=3, max_length=50)] = None
    description: Annotated[str, Field(min_length=6, max_length=1000)] | None = None
    framework: Framework = None
    version: Version = None
    artifactUrl: Annotated[Url, Field(min_length=6, max_length=200)] | None = None
    downloads: Annotated[int, Field(ge=0)] = None
    tags: list[Tag] = None


# ---------------- Evaluations ----------------

class EvaluationCreate(Strict):
    metric: Literal["accuracy", "f1", "auc", "rmse", "mae"]
    value: Annotated[float, Field(allow_inf_nan=False)]
    datasetName: Annotated[str, Field(min_length=2, max_length=100)] | None = None
    comment: Annotated[str, Field(min_length=2, max_length=500)] | None = None
    author: ObjectId
    model: ObjectId

    @model_validator(mode="after")
    def validate_metric_value(self):
        # Les métriques de classification sont bornées, les métriques d'erreur sont positives.
        if self.metric in {"accuracy", "f1", "auc"}:
            if not 0 <= self.value <= 1:
                raise ValueError(f"{self.metric} must be between 0 and 1")
        elif self.value < 0:
            raise ValueError(f"{self.metric} must be greater than or equal to 0")
        return self
