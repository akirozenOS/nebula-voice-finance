from fastapi import FastAPI, UploadFile, File, HTTPException
from fastapi.responses import Response
from pydantic import BaseModel
from faster_whisper import WhisperModel
import tempfile
import os
import pyttsx3

app = FastAPI(title="Nebula Audio Service")
_model = None

def whisper():
    global _model
    if _model is None:
        # O modelo gratuito é baixado na primeira execução.
        _model = WhisperModel(
            os.getenv("WHISPER_MODEL", "base"),
            device="cpu",
            compute_type="int8"
        )
    return _model

@app.get("/health")
def health():
    return {"status": "ok"}

@app.post("/transcribe")
async def transcribe(arquivo: UploadFile = File(...)):
    data = await arquivo.read()
    if not data:
        raise HTTPException(status_code=400, detail="Arquivo vazio.")
    suffix = os.path.splitext(arquivo.filename or "audio.wav")[1] or ".wav"
    with tempfile.NamedTemporaryFile(suffix=suffix) as temp:
        temp.write(data)
        temp.flush()
        segments, _ = whisper().transcribe(temp.name, language="pt", vad_filter=True)
        texto = " ".join(segment.text.strip() for segment in segments).strip()
    if not texto:
        raise HTTPException(status_code=422, detail="Nenhuma fala reconhecida.")
    return {"texto": texto}

class SpeechRequest(BaseModel):
    texto: str

@app.post("/speak")
def speak(request: SpeechRequest):
    if not request.texto.strip():
        raise HTTPException(status_code=400, detail="Texto vazio.")
    # No Windows, pyttsx3 usa as vozes SAPI instaladas no próprio sistema.
    with tempfile.NamedTemporaryFile(suffix=".wav", delete=False) as temp:
        caminho = temp.name
    try:
        engine = pyttsx3.init()
        engine.setProperty("rate", 165)
        engine.save_to_file(request.texto[:3000], caminho)
        engine.runAndWait()
        with open(caminho, "rb") as audio:
            conteudo = audio.read()
        return Response(conteudo, media_type="audio/wav")
    finally:
        if os.path.exists(caminho):
            os.remove(caminho)
