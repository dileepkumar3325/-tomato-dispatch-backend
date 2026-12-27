package com.tomato.dispatch.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="rider_offers", indexes=@Index(name="idx_offer_order", columnList="orderId"))
public class Offer {
 @Id private UUID id=UUID.randomUUID();
 @Column(nullable=false) private UUID orderId;
 @Column(nullable=false) private UUID riderId;
 @Column(nullable=false) private Instant expiresAt;
 @Column(nullable=false) private String state="PENDING";
 public UUID getId(){return id;} public UUID getOrderId(){return orderId;}
 public UUID getRiderId(){return riderId;} public Instant getExpiresAt(){return expiresAt;}
 public String getState(){return state;} public void setState(String v){state=v;}
 public void setOrderId(UUID v){orderId=v;} public void setRiderId(UUID v){riderId=v;} public void setExpiresAt(Instant v){expiresAt=v;}
}
