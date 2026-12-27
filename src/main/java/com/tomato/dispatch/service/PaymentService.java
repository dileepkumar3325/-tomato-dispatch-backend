package com.tomato.dispatch.service;
import com.fasterxml.jackson.databind.ObjectMapper;import com.tomato.dispatch.domain.*;import com.tomato.dispatch.repo.*;
import org.springframework.beans.factory.annotation.Value;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
import javax.crypto.Mac;import javax.crypto.spec.SecretKeySpec;import java.nio.charset.StandardCharsets;import java.security.MessageDigest;import java.time.Instant;import java.util.*;
@Service
public class PaymentService {
 private final String secret;private final PaymentEventRepository events;private final OrderRepository orders;private final ObjectMapper mapper;
 public PaymentService(@Value("${app.webhook-secret}")String s,PaymentEventRepository e,OrderRepository o,ObjectMapper m){secret=s;events=e;orders=o;mapper=m;}
 @Transactional
 public void webhook(String signature,byte[] raw){
  try{
   Map<String,Object> body=mapper.readValue(raw,Map.class);String id=(String)body.get("id");String type=(String)body.get("type");
   if(id==null||!"payment.succeeded".equals(type))throw new IllegalArgumentException("Unsupported payment event");
   String[] parts=signature==null?new String[0]:signature.split(",");
   String ts=null;String v1=null;for(String p:parts){if(p.startsWith("t="))ts=p.substring(2);if(p.startsWith("v1="))v1=p.substring(3);}
   if(ts==null||v1==null)throw new IllegalArgumentException("Invalid signature header");
   long t=Long.parseLong(ts);if(Math.abs(Instant.now().getEpochSecond()-t)>300)throw new IllegalArgumentException("Webhook timestamp outside tolerance");
   Mac mac=Mac.getInstance("HmacSHA256");mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8),"HmacSHA256"));
   String expected=HexFormat.of().formatHex(mac.doFinal((ts+".").getBytes(StandardCharsets.UTF_8)));
   mac.reset();mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8),"HmacSHA256"));
   expected=HexFormat.of().formatHex(mac.doFinal(concat((ts+".").getBytes(StandardCharsets.UTF_8),raw)));
   if(!MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),v1.getBytes(StandardCharsets.UTF_8)))throw new IllegalArgumentException("Invalid webhook signature");
   if(events.existsById(id))return;
   Map<String,Object> data=(Map<String,Object>)body.get("data");UUID orderId=UUID.fromString((String)data.get("order_id"));
   OrderEntity order=orders.findLocked(orderId).orElseThrow(()->new NoSuchElementException("Order not found"));
   if(order.getStatus()!=OrderStatus.PLACED)throw new IllegalStateException("Order is not awaiting payment");
   Object amount=data.get("amount");
   if(amount==null||new java.math.BigDecimal(amount.toString()).compareTo(order.getTotal())!=0)
    throw new IllegalArgumentException("Payment amount does not match order total");
   events.save(new PaymentEvent(id,type));
   order.setStatus(OrderStatus.ACCEPTED);
  }catch(IllegalArgumentException|IllegalStateException|NoSuchElementException e){throw e;}
  catch(Exception e){throw new IllegalArgumentException("Invalid payment webhook");}
 }
 private byte[] concat(byte[] a,byte[] b){byte[] c=Arrays.copyOf(a,a.length+b.length);System.arraycopy(b,0,c,a.length,b.length);return c;}
}
