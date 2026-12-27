package com.tomato.dispatch.service;
import org.springframework.data.redis.core.StringRedisTemplate;import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.io.IOException;import java.util.*;import java.util.concurrent.*;
@Service
public class TrackingService {
 private final StringRedisTemplate redis;private final Map<UUID,CopyOnWriteArrayList<SseEmitter>> streams=new ConcurrentHashMap<>();
 public TrackingService(StringRedisTemplate r){redis=r;}
 public SseEmitter subscribe(UUID orderId){
  SseEmitter emitter=new SseEmitter(0L);streams.computeIfAbsent(orderId,k->new CopyOnWriteArrayList<>()).add(emitter);
  emitter.onCompletion(()->streams.getOrDefault(orderId,new CopyOnWriteArrayList<>()).remove(emitter));
  emitter.onTimeout(()->emitter.complete());return emitter;
 }
 public void publish(UUID orderId,Map<String,Object> event){
  for(SseEmitter e:streams.getOrDefault(orderId,new CopyOnWriteArrayList<>()))try{e.send(SseEmitter.event().name("tracking").data(event));}catch(IOException ex){e.complete();}
 }
}
