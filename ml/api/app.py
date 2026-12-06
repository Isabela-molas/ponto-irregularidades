"""
API opcional que serve o modelo treinado para o backend Java.

Como rodar (dentro da pasta ml, com o ambiente virtual ativo):
    uvicorn api.app:app --port 8000 --reload
Documentação automática: http://localhost:8000/docs
"""
from pathlib import Path

import joblib
import pandas as pd
from fastapi import FastAPI
from pydantic import BaseModel, Field

CAMINHO_MODELO = Path(__file__).resolve().parent.parent / "models" / "modelo_irregularidade.joblib"
modelo = joblib.load(CAMINHO_MODELO)

app = FastAPI(title="ML - Irregularidades em Registro de Ponto")


class Jornada(BaseModel):
    dia_semana: int = Field(ge=0, le=6)
    minutos_atraso: float = Field(ge=0)
    desvio_entrada_habitual: float = Field(ge=0)
    duracao_intervalo_min: float = Field(ge=0)
    horas_trabalhadas: float = Field(ge=0)
    horas_interjornada: float = Field(ge=0)
    ajuste_manual: int = Field(ge=0, le=1)
    segundos_zerados: int = Field(ge=0, le=1)
    origem: str = "APP"


@app.post("/predict")
def prever(jornada: Jornada):
    dados = pd.DataFrame([jornada.model_dump()])
    probabilidade = float(modelo.predict_proba(dados)[0][1])
    return {"score_risco": round(probabilidade, 4), "irregular": probabilidade >= 0.5}


@app.get("/health")
def saude():
    return {"status": "ok"}
