package com.smartproject;
import java.util.*;import org.springframework.http.*;import org.springframework.web.bind.annotation.*;import org.springframework.web.server.ResponseStatusException;import org.springframework.dao.DataIntegrityViolationException;
@RestControllerAdvice class Api {
 static Map<String,Object> ok(Object data){return Map.of("success",true,"code","SUCCESS","message","Thành công","data",data);}
 static ResponseStatusException bad(String s){return new ResponseStatusException(HttpStatus.BAD_REQUEST,s);}
 static ResponseStatusException forbidden(){return new ResponseStatusException(HttpStatus.FORBIDDEN,"Không có quyền");}
 static ResponseStatusException conflict(String s){return new ResponseStatusException(HttpStatus.CONFLICT,s);}
 @ExceptionHandler(ResponseStatusException.class) ResponseEntity<?> error(ResponseStatusException e){return ResponseEntity.status(e.getStatusCode()).body(Map.of("success",false,"code","HTTP_"+e.getStatusCode().value(),"message",Objects.toString(e.getReason(),"Yêu cầu không thành công")));}
 @ExceptionHandler(DataIntegrityViolationException.class) ResponseEntity<?> integrity(){return ResponseEntity.status(409).body(Map.of("success",false,"code","DATA_CONFLICT","message","Dữ liệu trùng hoặc vi phạm ràng buộc"));}
}
