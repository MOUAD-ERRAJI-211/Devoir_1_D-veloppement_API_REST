"""Tables de la base (SQLAlchemy)."""
import secrets
from datetime import datetime, timezone

from sqlalchemy import String, Integer, Float, DateTime, ForeignKey, JSON
from sqlalchemy.orm import Mapped, mapped_column, relationship

from .database import Base


def new_id() -> str:
    # 24 caracteres hexa, un peu comme les ObjectId de mongo
    return secrets.token_hex(12)


def now_utc() -> datetime:
    return datetime.now(timezone.utc)


class User(Base):
    __tablename__ = "users"

    id: Mapped[str] = mapped_column(String(24), primary_key=True, default=new_id)
    title: Mapped[str] = mapped_column(String(5), default="")
    firstName: Mapped[str] = mapped_column(String(50))
    lastName: Mapped[str] = mapped_column(String(50))
    email: Mapped[str] = mapped_column(String(255), unique=True)
    organization: Mapped[str | None] = mapped_column(String(100), nullable=True)
    dateOfBirth: Mapped[str | None] = mapped_column(String(10), nullable=True)
    registerDate: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=now_utc)
    phone: Mapped[str | None] = mapped_column(String(50), nullable=True)
    picture: Mapped[str | None] = mapped_column(String(500), nullable=True)
    location: Mapped[dict | None] = mapped_column(JSON, nullable=True)

    # si on supprime un user, ses modeles et ses evaluations partent avec (voir README)
    models: Mapped[list["MLModel"]] = relationship(
        back_populates="owner", cascade="all, delete-orphan", passive_deletes=True
    )
    evaluations: Mapped[list["Evaluation"]] = relationship(
        back_populates="author", cascade="all, delete-orphan", passive_deletes=True
    )


class ModelTag(Base):
    """Table d'association modele <-> tag. Un tag n'est qu'une chaine."""
    __tablename__ = "model_tags"

    model_id: Mapped[str] = mapped_column(
        ForeignKey("models.id", ondelete="CASCADE"), primary_key=True
    )
    tag: Mapped[str] = mapped_column(String(50), primary_key=True, index=True)


class MLModel(Base):
    __tablename__ = "models"

    id: Mapped[str] = mapped_column(String(24), primary_key=True, default=new_id)
    name: Mapped[str] = mapped_column(String(50))
    description: Mapped[str | None] = mapped_column(String(1000), nullable=True)
    framework: Mapped[str] = mapped_column(String(20))
    version: Mapped[str] = mapped_column(String(20))
    artifactUrl: Mapped[str | None] = mapped_column(String(200), nullable=True)
    downloads: Mapped[int] = mapped_column(Integer, default=0)
    publishDate: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=now_utc)
    owner_id: Mapped[str] = mapped_column(ForeignKey("users.id", ondelete="CASCADE"), index=True)

    owner: Mapped[User] = relationship(back_populates="models")
    tag_rows: Mapped[list[ModelTag]] = relationship(
        cascade="all, delete-orphan", passive_deletes=True, lazy="selectin"
    )
    evaluations: Mapped[list["Evaluation"]] = relationship(
        back_populates="model", cascade="all, delete-orphan", passive_deletes=True
    )

    @property
    def tags(self) -> list[str]:
        return [t.tag for t in self.tag_rows]

    def set_tags(self, tags: list[str]):
        clean = []
        for t in tags:
            t = t.strip().lower()
            if t and t not in clean:
                clean.append(t)
        self.tag_rows = [ModelTag(tag=t) for t in clean]


class Evaluation(Base):
    # la table est deja la pour que les suppressions en cascade marchent,
    # les routes sont a faire dans routers/evaluations.py
    __tablename__ = "evaluations"

    id: Mapped[str] = mapped_column(String(24), primary_key=True, default=new_id)
    metric: Mapped[str] = mapped_column(String(10))
    value: Mapped[float] = mapped_column(Float)
    datasetName: Mapped[str | None] = mapped_column(String(100), nullable=True)
    comment: Mapped[str | None] = mapped_column(String(500), nullable=True)
    publishDate: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=now_utc)
    author_id: Mapped[str] = mapped_column(ForeignKey("users.id", ondelete="CASCADE"), index=True)
    model_id: Mapped[str] = mapped_column(ForeignKey("models.id", ondelete="CASCADE"), index=True)

    author: Mapped[User] = relationship(back_populates="evaluations")
    model: Mapped[MLModel] = relationship(back_populates="evaluations")
