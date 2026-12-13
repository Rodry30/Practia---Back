from pathlib import Path
from datetime import datetime
import json,urllib.request,urllib.error,uuid
ROOT=Path(__file__).resolve().parent
base='http://127.0.0.1:8080'
env=Path(r'C:\Users\rodri\9N0 CICLO\Arquitectura de software\Practia - Back\.env').read_text(encoding='utf-8-sig')
password=next(x.split('=',1)[1] for x in env.splitlines() if x.startswith('DEMO_PASSWORD='))
opener=urllib.request.build_opener(urllib.request.ProxyHandler({}));results=[]
def call(method,path,token=None,data=None,headers=None):
 h={'Content-Type':'application/json',**(headers or {})}
 if token:h['Authorization']='Bearer '+token
 request=urllib.request.Request(base+path,data=json.dumps(data).encode() if data is not None else None,headers=h,method=method)
 try:
  with opener.open(request,timeout=12) as response:return response.status,response.read(),response.headers
 except urllib.error.HTTPError as error:return error.code,error.read(),error.headers
def check(code,name,expected,status,extra=True):
 results.append({'id':code,'prueba':name,'esperado':expected,'obtenido':status,'resultado':'CORRECTO' if status==expected and extra else 'FALLO'})
def login(role):
 status,body,_=call('POST','/api/auth/login',data={'email':role+'@practia.local','password':password})
 assert status==200,'Login no disponible';return json.loads(body)['accessToken']
student=login('estudiante')
route='/api/expedientes/requisitos'
status,body,headers=call('GET',route,student);catalogo=json.loads(body)
check('CU01-HTTP-01','Consulta de estudiante',200,status,len(catalogo.get('requisitos',[]))==6)
check('CU01-HTTP-02','Se identifica el borrador y su fuente',200,status,catalogo.get('estadoValidacion')=='BORRADOR' and bool(catalogo.get('fuente')))
check('CU01-HTTP-03','La consulta no expone rutas privadas',200,status,'formatoReferencia' not in body.decode() and '/app/' not in body.decode())
check('CU01-HTTP-04','No se ofrecen formatos no publicados',200,status,all(not x['formatoDisponible'] and x['formatoNombre'] is None for x in catalogo['requisitos']))
check('CU01-HTTP-05','Requisitos ordenados',200,status,[x['orden'] for x in catalogo['requisitos']]==list(range(1,7)))
check('CU01-HTTP-06','Respuesta privada sin caché',200,status,'no-store' in headers.get('Cache-Control',''))
status,body,_=call('GET',route+'?escuelaId='+str(uuid.uuid4()),student)
check('CU01-HTTP-07','La Escuela se obtiene del token, no del parámetro',200,status,json.loads(body).get('escuelaId')==catalogo['escuelaId'])
status,_,_=call('GET',route);check('CU01-HTTP-08','Sin token',401,status)
for role in ['docente','secretaria','comision']:
 status,_,_=call('GET',route,login(role));check('CU01-HTTP-ROL-'+role,'Rol no autorizado: '+role,403,status)
first=catalogo['requisitos'][0]['id']
status,body,_=call('GET',route+'/'+first+'/formato',student);check('CU01-HTTP-09','Formato no publicado',404,status,json.loads(body).get('codigo')=='FORMATO_NO_DISPONIBLE')
status,_,_=call('GET',route+'/'+str(uuid.uuid4())+'/formato',student);check('CU01-HTTP-10','Requisito ajeno o inexistente',404,status)
status,_,_=call('GET',route+'/no-es-uuid/formato',student);check('CU01-HTTP-11','Identificador inválido',400,status)
parts=student.split('.');parts[2]=('A' if parts[2][0]!='A' else 'B')+parts[2][1:]
status,_,_=call('GET',route,'.'.join(parts));check('CU01-HTTP-12','Firma alterada',401,status)
out={'fecha':datetime.now().astimezone().isoformat(),'total':len(results),'correctos':sum(x['resultado']=='CORRECTO' for x in results),'pruebas':results,'nota':'Lecturas y acceso con cuentas demo. Sin contraseñas ni tokens en la evidencia. No se publicaron archivos oficiales ficticios.'}
(ROOT/'resultados-http.json').write_text(json.dumps(out,ensure_ascii=False,indent=2),encoding='utf-8')
print(json.dumps(out,ensure_ascii=False))
if out['correctos']!=out['total']:raise SystemExit(1)
