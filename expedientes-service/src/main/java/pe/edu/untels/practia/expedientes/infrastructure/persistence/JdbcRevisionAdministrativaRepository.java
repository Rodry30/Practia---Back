package pe.edu.untels.practia.expedientes.infrastructure.persistence;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import pe.edu.untels.practia.expedientes.domain.repository.RevisionAdministrativaRepository;
import pe.edu.untels.practia.expedientes.domain.model.RevisionAdministrativa;
import pe.edu.untels.practia.expedientes.application.usecase.SolicitudException;
@Repository public class JdbcRevisionAdministrativaRepository implements RevisionAdministrativaRepository {
 private final JdbcTemplate jdbc;public JdbcRevisionAdministrativaRepository(JdbcTemplate jdbc){this.jdbc=jdbc;}
 public List<Resumen> listar(UUID escuela,String estado,int limite,int offset){return jdbc.query("SELECT id,numero,asunto,estudiante_id,estado,creado_en,version FROM expediente WHERE escuela_id=? AND clave_envio IS NOT NULL AND (?='' OR estado=?) ORDER BY creado_en DESC,id DESC LIMIT ? OFFSET ?",(r,n)->new Resumen(r.getObject("id",UUID.class),r.getString("numero"),r.getString("asunto"),r.getObject("estudiante_id",UUID.class),r.getString("estado"),r.getTimestamp("creado_en").toInstant(),r.getInt("version")),escuela,estado,estado,limite,offset);}
 public Optional<Integer> version(UUID id,UUID escuela,boolean bloquear){return jdbc.query("SELECT version FROM expediente WHERE id=? AND escuela_id=? AND clave_envio IS NOT NULL"+(bloquear?" FOR UPDATE":""),(r,n)->r.getInt(1),id,escuela).stream().findFirst();}
 public Optional<RevisionAdministrativa> buscar(UUID expediente){return jdbc.query("SELECT * FROM revision_administrativa WHERE expediente_id=?",(r,n)->{
  UUID id=r.getObject("id",UUID.class);
  var items=jdbc.query("SELECT documento_id,conforme,observacion FROM item_revision_administrativa WHERE revision_id=? ORDER BY documento_id",(i,m)->new RevisionAdministrativa.Item(i.getObject("documento_id",UUID.class),i.getBoolean("conforme"),i.getString("observacion")),id);
  return new RevisionAdministrativa(id,expediente,r.getObject("secretaria_id",UUID.class),r.getString("resultado"),r.getTimestamp("creado_en").toInstant(),r.getString("huella"),items);
 },expediente).stream().findFirst();}
 public void guardar(RevisionAdministrativa r,UUID escuela,int version){
  int changed=jdbc.update("UPDATE expediente SET estado=?,version=version+1 WHERE id=? AND escuela_id=? AND estado='PRESENTADO' AND version=?",r.estadoDestino(),r.expedienteId(),escuela,version);
  if(changed!=1)throw new SolicitudException(409,"EXPEDIENTE_CAMBIO","El expediente cambió. Actualiza antes de revisar.");
  jdbc.update("INSERT INTO revision_administrativa(id,expediente_id,secretaria_id,resultado,creado_en,huella) VALUES(?,?,?,?,?,?)",r.id(),r.expedienteId(),r.secretariaId(),r.resultado(),java.sql.Timestamp.from(r.creadoEn()),r.huella());
  for(var i:r.items())jdbc.update("INSERT INTO item_revision_administrativa(revision_id,expediente_id,documento_id,conforme,observacion) VALUES(?,?,?,?,?)",r.id(),r.expedienteId(),i.documentoId(),i.conforme(),i.observacion());
  jdbc.update("INSERT INTO historial_expediente(id,expediente_id,estado_anterior,estado_nuevo,actor_id,creado_en) VALUES(?,?,'PRESENTADO',?,?,?)",UUID.randomUUID(),r.expedienteId(),r.estadoDestino(),r.secretariaId(),java.sql.Timestamp.from(r.creadoEn()));
  jdbc.update("INSERT INTO outbox_event(id,aggregate_id,event_type,payload) VALUES(?,?,?,jsonb_build_object('version',1,'expedienteId',?::text,'escuelaId',?::text,'revisionId',?::text,'resultado',?::text))",UUID.randomUUID(),r.expedienteId(),"RequisitosExpedienteRevisados",r.expedienteId().toString(),escuela.toString(),r.id().toString(),r.resultado());
 }
}
