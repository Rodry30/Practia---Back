from pathlib import Path
from datetime import datetime
import json,urllib.request,urllib.error

base='http://127.0.0.1:8080'
env=Path(r'C:\Users\rodri\9N0 CICLO\Arquitectura de software\Practia - Back\.env').read_text(encoding='utf-8-sig')
password=next(line.split('=',1)[1] for line in env.splitlines() if line.startswith('DEMO_PASSWORD='))
opener=urllib.request.build_opener(urllib.request.ProxyHandler({}))
results=[]
def request(method,path,body=None,token=None,headers=None):
    hdr={'Content-Type':'application/json',**(headers or {})}
    if token:hdr['Authorization']='Bearer '+token
    data=json.dumps(body).encode() if body is not None else None
    req=urllib.request.Request(base+path,data=data,headers=hdr,method=method)
    try:
        with opener.open(req,timeout=15) as response:return response.status,response.read(),response.headers
    except urllib.error.HTTPError as error:return error.code,error.read(),error.headers

def record(code,name,expected,actual,extra=True):
    ok=actual==expected and extra
    results.append({'id':code,'prueba':name,'esperado':expected,'obtenido':actual,'resultado':'CORRECTO' if ok else 'FALLO'})
    # Registrar también los resultados no conformes, sin ocultarlos.

status,body,_=request('GET','/actuator/health');record('HTTP-01','Salud del Gateway',200,status,json.loads(body)['status']=='UP')
token=None
for index,role in enumerate(['ESTUDIANTE','SECRETARIA','COMISION','DOCENTE'],2):
    status,body,_=request('POST','/api/auth/login',{'email':role.lower()+'@practia.local','password':password})
    response=json.loads(body);record('HTTP-'+str(index).zfill(2),'Login de '+role,200,status,response.get('rol')==role)
    current=response['accessToken'];token=token or current
    status,body,_=request('GET','/api/auth/me',token=current)
    record('HTTP-ME-'+role,'Identidad autenticada de '+role,200,status,role in json.loads(body).get('roles',[]))

for code,name,credentials,expected in [
 ('HTTP-06','Contraseña incorrecta',{'email':'estudiante@practia.local','password':'incorrecta-para-la-prueba'},401),
 ('HTTP-07','Cuenta inexistente',{'email':'no-existe-cu00@practia.local','password':'incorrecta-para-la-prueba'},401),
 ('HTTP-08','Correo con formato inválido',{'email':'correo-invalido','password':'cualquiera'},400),
 ('HTTP-09','Campos vacíos',{'email':'','password':''},400),
]:
 status,_,_=request('POST','/api/auth/login',credentials);record(code,name,expected,status)
status,_,_=request('GET','/api/auth/me');record('HTTP-10','Ruta protegida sin token',401,status)
pieces=token.split('.');part=pieces[2];pieces[2]=('A' if part[0]!='A' else 'B')+part[1:]
status,_,_=request('GET','/api/auth/me',token='.'.join(pieces));record('HTTP-11','Token con firma alterada',401,status)
status,body,_=request('GET','/api/auth/jwks.json');keys=json.loads(body).get('keys',[])
record('HTTP-12','JWKS publica solo claves públicas',200,status,bool(keys) and all('d' not in key for key in keys))
status,_,hdr=request('OPTIONS','/api/auth/me',headers={'Origin':'http://localhost:4200','Access-Control-Request-Method':'GET','Access-Control-Request-Headers':'authorization'})
record('HTTP-13','Preflight CORS del frontend',200,status,hdr.get('Access-Control-Allow-Origin')=='http://localhost:4200')
out={'fecha_local':datetime.now().astimezone().isoformat(),'entorno':'Docker local, Gateway http://localhost:8080','total':len(results),'pruebas':results,'nota':'No se guardaron contraseñas, hashes ni tokens. No se modificaron datos de usuarios.'}
Path(__file__).with_name('resultados-login-http.json').write_text(json.dumps(out,ensure_ascii=False,indent=2),encoding='utf-8')
print(json.dumps({'total':len(results),'correctos':sum(r['resultado']=='CORRECTO' for r in results),'pruebas':results},ensure_ascii=False))
