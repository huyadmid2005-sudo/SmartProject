package com.smartproject;
import java.util.*;import org.springframework.jdbc.core.JdbcTemplate;import org.springframework.stereotype.Component;import org.springframework.security.oauth2.jwt.Jwt;import org.springframework.web.server.ResponseStatusException;import org.springframework.http.HttpStatus;
@Component class Access {
 final JdbcTemplate db;Access(JdbcTemplate db){this.db=db;}
 long user(Jwt j){long id=Long.parseLong(j.getSubject());if(count("SELECT COUNT(*) FROM users WHERE id=? AND status='ACTIVE'",id)==0)throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);return id;}
 long count(String sql,Object... a){return db.queryForObject(sql,Long.class,a);}
 boolean system(long u,String role){return count("SELECT COUNT(*) FROM user_roles ur JOIN roles r ON r.id=ur.role_id WHERE ur.user_id=? AND r.code=?",u,role)>0;}
 String role(long u,long p){var a=db.queryForList("SELECT project_role FROM project_members WHERE project_id=? AND user_id=? AND active=TRUE",String.class,p,u);return a.isEmpty()?"":a.get(0);}
 void read(long u,long p){if(!system(u,"DIRECTOR")&&!Set.of("PM","LEADER","MEMBER").contains(role(u,p)))throw Api.forbidden();}
 void pm(long u,long p){if(!role(u,p).equals("PM"))throw Api.forbidden();}
 void writable(long p){var s=db.queryForObject("SELECT status FROM projects WHERE id=?",String.class,p);if(Set.of("CLOSED","CANCELLED").contains(s))throw Api.conflict("Dự án chỉ đọc");}
 void member(long p,Long u){if(u!=null&&count("SELECT COUNT(*) FROM project_members m JOIN users u ON u.id=m.user_id WHERE m.project_id=? AND m.user_id=? AND m.active=TRUE AND u.status='ACTIVE' AND m.project_role<>'STAKEHOLDER'",p,u)==0)throw Api.bad("Thành viên không hợp lệ");}
 Map<String,Object> one(String sql,Object... args){var r=db.queryForList(sql,args);if(r.isEmpty())throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Không tìm thấy dữ liệu");return r.get(0);}
 long insert(String sql,Object... args){var k=new org.springframework.jdbc.support.GeneratedKeyHolder();db.update(c->{var s=c.prepareStatement(sql,java.sql.Statement.RETURN_GENERATED_KEYS);for(int i=0;i<args.length;i++)s.setObject(i+1,args[i]);return s;},k);return Objects.requireNonNull(k.getKey()).longValue();}
 void audit(long u,long p,String action,String entity,long id){db.update("INSERT INTO audit_logs(actor_id,project_id,action,entity_type,entity_id) VALUES(?,?,?,?,?)",u,p,action,entity,id);}
}
