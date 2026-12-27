package com.tomato.dispatch.service;
import com.tomato.dispatch.domain.*;import com.tomato.dispatch.repo.*;
import org.springframework.amqp.rabbit.annotation.RabbitListener;import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;import java.util.*;
@Service
public class DispatchService {
 private final OrderRepository orders;private final RiderRepository riders;private final OfferRepository offers;private final LocationService locations;
 @Value("${app.dispatch-radius-km}") double radius;
 public DispatchService(OrderRepository o,RiderRepository r,OfferRepository f,LocationService l){orders=o;riders=r;offers=f;locations=l;}
 @RabbitListener(queues="dispatch.ready") public void ready(String orderId){dispatch(UUID.fromString(orderId));}
 @Transactional
 public void dispatch(UUID orderId){
  OrderEntity order=orders.findLocked(orderId).orElseThrow();
  if(order.getStatus()!=OrderStatus.READY||order.getRiderId()!=null||offers.existsByOrderIdAndState(orderId,"PENDING"))return;
  for(String candidate:locations.nearest(order.getLat(),order.getLng(),radius)){
   UUID riderId=UUID.fromString(candidate);
   Rider rider=riders.findLocked(riderId).orElse(null);
   if(rider==null||!rider.isOnline()||rider.getLastPing()==null||rider.getLastPing().isBefore(Instant.now().minusSeconds(60)))continue;
   if(rider.getActiveOrders()>=rider.getCapacity())continue;
   Offer offer=new Offer();
   offer.setOrderId(orderId);offer.setRiderId(riderId);offer.setExpiresAt(Instant.now().plusSeconds(30));
   offers.save(offer);return;
  }
 }
 @Transactional
 public void accept(UUID riderId,UUID offerId){
  Offer offer=offers.findByIdAndRiderId(offerId,riderId).orElseThrow(()->new NoSuchElementException("Offer not found"));
  if(!"PENDING".equals(offer.getState()))throw new IllegalStateException("Offer is no longer pending");
  if(offer.getExpiresAt().isBefore(Instant.now())){offer.setState("EXPIRED");throw new IllegalStateException("Offer expired");}
  OrderEntity order=orders.findLocked(offer.getOrderId()).orElseThrow();
  Rider rider=riders.findLocked(riderId).orElseThrow();
  if(order.getStatus()!=OrderStatus.READY||order.getRiderId()!=null)throw new IllegalStateException("Order already assigned");
  if(rider.getActiveOrders()>=rider.getCapacity())throw new IllegalStateException("Rider capacity reached");
  order.setRiderId(riderId);rider.setActiveOrders(rider.getActiveOrders()+1);offer.setState("ACCEPTED");
 }
 @org.springframework.scheduling.annotation.Scheduled(fixedDelay = 1000)
 @Transactional
 public void expireOffers(){
  for(Offer offer:offers.findByStateAndExpiresAtBefore("PENDING",Instant.now())){
   offer.setState("EXPIRED");
   dispatch(offer.getOrderId());
  }
 }
 public List<Offer> offers(UUID rider){return offers.findByRiderIdAndState(rider,"PENDING");}
}
