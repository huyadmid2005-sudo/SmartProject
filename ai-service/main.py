import os, secrets
from fastapi import FastAPI, Header, HTTPException
from engine import analyze
app=FastAPI(title='SmartProject AI')
@app.get('/health')
def health(): return {'status':'UP'}
@app.post('/analyze')
def run(payload:dict, x_service_token:str=Header(default='')):
    token=os.environ.get('AI_SERVICE_TOKEN','')
    if not token or not secrets.compare_digest(token,x_service_token): raise HTTPException(403)
    try: return analyze(payload)
    except (ValueError,KeyError,TypeError): raise HTTPException(400,'Invalid input')
