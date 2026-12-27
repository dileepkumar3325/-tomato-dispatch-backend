package com.tomato.dispatch.service;
import com.tomato.dispatch.domain.Rider;import com.tomato.dispatch.repo.RiderRepository;
import org.springframework.data.redis.core.RedisTemplate;import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.geo.*;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;import java.util.*;
@Service
public class LocationService {
 private final RedisTemplate<String,String> redis;private final RiderRepository riders;
 public LocationService(RedisTemplate<String,String> r,RiderRepository rr){redis=r;riders=rr;}
 @Transactional
 public void ping(UUID id,double lat,double lng){
  Rider rider=riders.findLocked(id).orElseThrow(()->new NoSuchElementException("Rider not found"));
  rider.setOnline(true);rider.setLastPing(Instant.now());
  redis.opsForGeo().add("riders:geo",new Point(lng,lat),id.toString());
  redis.opsForValue().set("rider:heartbeat:"+id,Long.toString(Instant.now().getEpochSecond()),java.time.Duration.ofSeconds(70));
 }
 public List<String> nearest(double lat,double lng,double radiusKm){
  GeoResults<RedisGeoCommands.GeoLocation<String>> res=redis.opsForGeo().radius("riders:geo",new Circle(new Point(lng,lat),new Distance(radiusKm,Metrics.KILOMETERS)));
  if(res==null)return List.of();
  return res.getContent().stream().map(x->x.getContent().getName()).toList();
 }
}
