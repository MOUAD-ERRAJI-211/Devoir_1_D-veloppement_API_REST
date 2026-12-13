"""Remplit la base avec quelques donnees pour tester / faire les captures.
Usage : python seed.py   (attention, vide la base avant)
"""
from app.database import Base, engine, SessionLocal
from app.models import User, MLModel

Base.metadata.drop_all(bind=engine)
Base.metadata.create_all(bind=engine)

db = SessionLocal()

users = [
    User(title="mr", firstName="Yassine", lastName="Alaoui", email="yassine.alaoui@example.com",
         organization="INPT", dateOfBirth="2001-03-14", phone="0612345678",
         picture="https://randomuser.me/api/portraits/men/11.jpg",
         location={"street": "Avenue Allal Al Fassi", "city": "Rabat", "state": "Rabat-Sale",
                   "country": "Maroc", "timezone": "+1:00"}),
    User(title="miss", firstName="Salma", lastName="Bennani", email="salma.bennani@example.com",
         organization="OCP Data Lab", dateOfBirth="1999-11-02",
         picture="https://randomuser.me/api/portraits/women/21.jpg"),
    User(title="dr", firstName="Karim", lastName="Idrissi", email="k.idrissi@example.com",
         organization="UM6P"),
]
db.add_all(users)
db.flush()

models = [
    ("resnet50-flowers", "Classification de fleurs (102 classes), fine-tuning de ResNet50",
     "pytorch", "1.0.0", ["vision", "classification"], 0),
    ("churn-xgb", "Prediction du churn client pour un operateur telecom",
     "xgboost", "2.1.0", ["tabular", "classification"], 1),
    ("darija-sentiment", "Analyse de sentiment sur des tweets en darija marocaine",
     "tensorflow", "0.3.1", ["nlp", "classification"], 1),
    ("house-price-rf", "Regression du prix des appartements a Casablanca",
     "sklearn", "1.2.0", ["tabular", "regression"], 2),
]
for name, desc, fw, ver, tags, owner in models:
    m = MLModel(name=name, description=desc, framework=fw, version=ver,
                artifactUrl=f"https://storage.example.com/models/{name}.bin",
                owner_id=users[owner].id)
    m.set_tags(tags)
    db.add(m)

db.commit()
print("ok :", len(users), "users,", len(models), "models")
for u in users:
    print("  user", u.id, u.firstName)
db.close()
