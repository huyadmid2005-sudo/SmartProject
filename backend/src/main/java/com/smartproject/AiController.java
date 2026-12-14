package com.smartproject;
import java.util.*;
import java.net.http.*;
import java.net.URI;
import java.time.Duration;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@RestController @RequestMapping("/api/v1/projects/{p}/ai")
class AiController {
 final Access a; final JdbcTemplate db; final ObjectMapper json; final String url,token;
 final HttpClient client=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
 AiController(Access a,JdbcTemplate db,ObjectMapper json,@Value("${AI_SERVICE_URL:http://localhost:8000}") String url,@Value("${AI_SERVICE_TOKEN:}") String token){this.a=a;this.db=db;this.json=json;this.url=url;this.token=token;}
 record Request(String mode,String query,Long taskId){}
 @PostMapping Object analyze(@AuthenticationPrincipal Jwt jwt,@PathVariable long p,@RequestBody Request r){
 long u=a.user(jwt);a.read(u,p);
 if(r.mode()==null||!Set.of("plan","breakdown","assignment","estimate","delay","risk","meeting","summary","chat","workload").contains(r.mode()))throw Api.bad("Chức năng không hợp lệ");
 if(r.query()!=null&&r.query().length()>10000)throw Api.bad("Nội dung quá dài");
 if(Set.of("assignment","workload").contains(r.mode())&&!a.role(u,p).equals("PM")&&!a.system(u,"DIRECTOR"))throw Api.forbidden();
 var payload=new HashMap<String,Object>();payload.put("mode",r.mode());payload.put("query",Objects.toString(r.query(),""));payload.put("taskId",r.taskId());
 payload.put("project",a.one("SELECT id,name,objective,method,start_date,end_date FROM projects WHERE id=?",p));
 payload.put("tasks",db.queryForList("SELECT id,task_number,title,description,status,task_type,team_id,due_date,estimated_hours,progress FROM tasks WHERE project_id=? AND NOT archived",p));
 payload.put("risks",db.queryForList("SELECT title,score,status FROM risks WHERE project_id=?",p));
 var people=new ArrayList<Map<String,Object>>();
 if(Set.of("assignment","workload").contains(r.mode())){
 for(var c:db.queryForList("SELECT u.id,u.full_name,u.weekly_capacity,m.team_id,m.allocation_percent,(SELECT COALESCE(SUM(t.estimated_hours*(100-t.progress)/100),0) FROM tasks t WHERE t.project_id=m.project_id AND t.assignee_id=u.id AND NOT t.archived AND t.status<>'DONE' AND NOT EXISTS(SELECT 1 FROM tasks ch WHERE ch.parent_id=t.id AND NOT ch.archived)) remaining_hours FROM project_members m JOIN users u ON u.id=m.user_id WHERE m.project_id=? AND m.active AND u.status='ACTIVE' AND m.project_role<>'STAKEHOLDER'",p)){var row=new HashMap<>(c);row.put("skills",db.queryForList("SELECT skill_id,proficiency,experience_months FROM user_skills WHERE user_id=?",c.get("id")));people.add(row);}}
 payload.put("people",people);
 if(r.taskId()!=null){a.one("SELECT id FROM tasks WHERE id=? AND project_id=? AND NOT archived",r.taskId(),p);payload.put("requirements",db.queryForList("SELECT skill_id,required_level FROM task_skills WHERE task_id=?",r.taskId()));}
 try {var req=HttpRequest.newBuilder(URI.create(url+"/analyze")).timeout(Duration.ofSeconds(15)).header("Content-Type","application/json").header("X-Service-Token",token).POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(payload))).build();var result=client.send(req,HttpResponse.BodyHandlers.ofString());if(result.statusCode()!=200)throw new IllegalStateException();return Api.ok(json.readValue(result.body(),Object.class));}catch(InterruptedException e){Thread.currentThread().interrupt();throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"AI chưa khả dụng");}catch(Exception e){throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"AI chưa khả dụng");}
 }
}
