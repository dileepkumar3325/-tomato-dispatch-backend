package com.tomato.dispatch.service;
import com.tomato.dispatch.domain.*;import com.tomato.dispatch.repo.*;
import org.springframework.amqp.rabbit.core.RabbitTemplate;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;import java.time.Instant;import java.util.*;
@Service
public class OrderService {
 private final OrderRepository orders;private final RabbitTemplate rabbit;
 public OrderService(OrderRepository o,RabbitTemplate r){orders=o;rabbit=r;}
 @Transactional
 public OrderEntity create(UUID customer,UUID restaurant,BigDecimal total,double lat,double lng,String key){
  if(key==null||key.isBlank())throw new IllegalArgumentException("Idempotency-Key header is required");
  var old=orders.findByIdempotencyKey(key);if(old.isPresent())return old.get();
  OrderEntity o=new OrderEntity();o.setCustomerId(customer);o.setRestaurantId(restaurant);o.setTotal(total);o.setLat(lat);o.setLng(lng);o.setIdempotencyKey(key);
  return orders.save(o);
 }
 @Transactional
 public OrderEntity status(UUID id,OrderStatus next){
  OrderEntity o=orders.findLocked(id).orElseThrow(()->new NoSuchElementException("Order not found"));
  OrderStatus current=o.getStatus();
  boolean allowed=switch(current){
   case PLACED -> next==OrderStatus.CANCELLED;
   case ACCEPTED -> next==OrderStatus.READY||next==OrderStatus.CANCELLED;
   case READY -> next==OrderStatus.PICKED_UP||next==OrderStatus.CANCELLED;
   case PICKED_UP -> next==OrderStatus.DELIVERED;
   default -> false;
  };
  if(!allowed)throw new IllegalStateException("Illegal order transition: "+current+" -> "+next);
  o.setStatus(next);
  if(next==OrderStatus.READY){o.setReadyAt(Instant.now());rabbit.convertAndSend("tomato.events","order.ready",id.toString());}
  if(next==OrderStatus.DELIVERED)o.setDeliveredAt(Instant.now());
  return o;
 }
 public OrderEntity get(UUID id){return orders.findById(id).orElseThrow(()->new NoSuchElementException("Order not found"));}
}
