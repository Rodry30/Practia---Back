package pe.edu.untels.practia.evaluacion.infrastructure.persistence;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import pe.edu.untels.practia.evaluacion.domain.model.RevisionInforme;
import pe.edu.untels.practia.evaluacion.domain.repository.RevisionInformeRepository;
import pe.edu.untels.practia.evaluacion.application.usecase.AsignacionException;
@Repository public class JdbcRevisionInformeRepository implements RevisionInformeRepository {
 private final JdbcTemplate jdbc;public JdbcRevisionInformeRepository(JdbcTemplate j){jdbc=j;}
 public Optional<RevisionInforme> buscar(UUID version){return jdbc.query("SELECT * FROM revision WHERE version_id=?",(r,n)->new RevisionInforme(r.getObject("id",UUID.class),version,r.getObject("docente_id",UUID.class),r.getString("observaciones"),r.getTimestamp("creada_en").toInstant(),r.getString("nombre_original"),r.getString("ruta_archivo"),r.getLong("tamanio"),r.getString("sha256"),r.getBoolean("firma_declarada"),r.getString("huella"),r.getString("resultado")),version).stream().findFirst();}
 public void guardarConformidad(RevisionInforme r,UUID informe,UUID escuela){
  int n=jdbc.update("UPDATE informe i SET estado='CONFORME_DOCENTE' WHERE i.id=? AND i.escuela_id=? AND i.docente_id=? AND i.estado='PENDIENTE_REVISION' AND ?=(SELECT v.id FROM version_informe v WHERE v.informe_id=i.id AND (EXISTS(SELECT 1 FROM envio_informe e WHERE e.informe_id=i.id AND e.version_id=v.id) OR EXISTS(SELECT 1 FROM remision_subsanacion m WHERE m.informe_id=i.id AND m.version_id=v.id AND m.destino='DOCENTE')) ORDER BY v.numero DESC LIMIT 1)",informe,escuela,r.docenteId(),r.versionId());
  if(n!=1)throw new AsignacionException(409,"ESTADO_CAMBIO","El informe cambió. Actualiza antes de dar conformidad.");
  jdbc.update("INSERT INTO revision(id,version_id,docente_id,resultado,observaciones,creada_en,firma_declarada,huella) VALUES(?,?,?,'CONFORME',?,?,false,?)",r.id(),r.versionId(),r.docenteId(),r.observaciones(),java.sql.Timestamp.from(r.creadaEn()),r.huella());
  jdbc.update("INSERT INTO historial_informe(id,informe_id,estado_anterior,estado_nuevo,actor_id,creado_en) VALUES(?,?,'PENDIENTE_REVISION','CONFORME_DOCENTE',?,?)",UUID.randomUUID(),informe,r.docenteId(),java.sql.Timestamp.from(r.creadaEn()));
  jdbc.update("INSERT INTO outbox_event(id,aggregate_id,event_type,payload) VALUES(?,?,?,jsonb_build_object('version',1,'informeId',?::text,'versionId',?::text,'revisionId',?::text,'docenteId',?::text,'escuelaId',?::text))",UUID.randomUUID(),informe,"InformeConformePorDocente",informe.toString(),r.versionId().toString(),r.id().toString(),r.docenteId().toString(),escuela.toString());
 }
 public void guardar(RevisionInforme r,UUID informe,UUID escuela){
  int n=jdbc.update("UPDATE informe i SET estado='OBSERVADO_DOCENTE' WHERE i.id=? AND i.escuela_id=? AND i.docente_id=? AND i.estado='PENDIENTE_REVISION' AND EXISTS(SELECT 1 FROM version_informe v WHERE v.id=? AND v.informe_id=i.id)",informe,escuela,r.docenteId(),r.versionId());
  if(n!=1)throw new AsignacionException(409,"ESTADO_CAMBIO","El informe cambió. Actualiza antes de registrar la revisión.");
  jdbc.update("INSERT INTO revision(id,version_id,docente_id,resultado,observaciones,creada_en,nombre_original,ruta_archivo,tamanio,sha256,firma_declarada,huella) VALUES(?,?,?,'OBSERVADO',?,?,?,?,?,?,true,?)",r.id(),r.versionId(),r.docenteId(),r.observaciones(),java.sql.Timestamp.from(r.creadaEn()),r.nombre(),r.ruta(),r.tamanio(),r.sha256(),r.huella());
  jdbc.update("INSERT INTO historial_informe(id,informe_id,estado_anterior,estado_nuevo,actor_id,creado_en) VALUES(?,?,'PENDIENTE_REVISION','OBSERVADO_DOCENTE',?,?)",UUID.randomUUID(),informe,r.docenteId(),java.sql.Timestamp.from(r.creadaEn()));
  jdbc.update("INSERT INTO outbox_event(id,aggregate_id,event_type,payload) VALUES(?,?,?,jsonb_build_object('version',1,'informeId',?::text,'versionId',?::text,'revisionId',?::text,'docenteId',?::text,'escuelaId',?::text))",UUID.randomUUID(),informe,"InformeObservadoPorDocente",informe.toString(),r.versionId().toString(),r.id().toString(),r.docenteId().toString(),escuela.toString());
 }
 public void vincularIa(UUID version,UUID revision,UUID docente,UUID incorporacion,String resumen){int n=jdbc.update("UPDATE incorporacion_hallazgos_ia SET revision_id=?,resumen_formal=? WHERE id=? AND version_id=? AND docente_id=? AND revision_id IS NULL",revision,resumen,incorporacion,version,docente);if(n!=1)throw new AsignacionException(409,"SELECCION_IA_CAMBIO","La selección IA no corresponde a esta versión o ya fue utilizada. Actualiza la revisión.");}
}
