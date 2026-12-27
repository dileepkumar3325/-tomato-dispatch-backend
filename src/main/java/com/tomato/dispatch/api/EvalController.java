package com.tomato.dispatch.api;
import com.tomato.dispatch.domain.Rider;import com.tomato.dispatch.repo.RiderRepository;import com.tomato.dispatch.security.JwtService;
import org.springframework.beans.factory.annotation.Value;import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;import java.util.*;
@RestController @RequestMapping("/api/eval")
public class EvalController {
 private final RiderRepository riders;private final StringRedisTemplate redis;private final boolean enabled;private final JwtService jwt;
 public EvalController(RiderRepository r,StringRedisTemplate x,@Value("${app.eval-enabled}")boolean e,JwtService j){riders=r;redis=x;enabled=e;jwt=j;}
 public record Near(double lat,double lng){} public record Actors(int riders,int restaurants,int customers,Near near,int rider_capacity){}
 @PostMapping("/actors") Map<String,Object> actors(@RequestBody Actors a){
  if(!enabled)throw new IllegalStateException("Evaluation hooks are disabled");
  List<Map<String,Object>> rs=new ArrayList<>(),rests=new ArrayList<>(),cs=new ArrayList<>();
  for(int i=0;i<a.riders();i++){Rider r=new Rider();r.setCapacity(a.rider_capacity());r.setOnline(true);r.setLastPing(java.time.Instant.now());riders.save(r);
   redis.opsForGeo().add("riders:geo",new org.springframework.data.geo.Point(a.near().lng()+i*0.0001,a.near().lat()),r.getId().toString());
   rs.add(Map.of("id",r.getId(),"token",jwt.issue(r.getId().toString(),"RIDER"),"capacity",r.getCapacity()));}
  for(int i=0;i<a.restaurants();i++){UUID id=UUID.randomUUID();rests.add(Map.of("id",id,"token",jwt.issue(id.toString(),"RESTAURANT")));}
  for(int i=0;i<a.customers();i++){UUID id=UUID.randomUUID();cs.add(Map.of("id",id,"token",jwt.issue(id.toString(),"CUSTOMER")));}
  return Map.of("riders",rs,"restaurants",rests,"customers",cs);
 }
}
