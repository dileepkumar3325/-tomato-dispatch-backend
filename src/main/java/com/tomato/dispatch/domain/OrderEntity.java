package com.tomato.dispatch.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="orders", indexes={@Index(name="idx_order_status", columnList="status")})
public class OrderEntity {
 @Id private UUID id = UUID.randomUUID();
 @Column(nullable=false) private UUID customerId;
 @Column(nullable=false) private UUID restaurantId;
 @Column(nullable=false, precision=12, scale=2) private BigDecimal total;
 @Column(nullable=false) private double lat;
 @Column(nullable=false) private double lng;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private OrderStatus status=OrderStatus.PLACED;
 private UUID riderId;
 private Instant createdAt=Instant.now();
 private Instant readyAt;
 private Instant deliveredAt;
 @Column(unique=true) private String idempotencyKey;
 public UUID getId(){return id;} public UUID getCustomerId(){return customerId;}
 public UUID getRestaurantId(){return restaurantId;} public BigDecimal getTotal(){return total;}
 public double getLat(){return lat;} public double getLng(){return lng;}
 public OrderStatus getStatus(){return status;} public UUID getRiderId(){return riderId;}
 public Instant getCreatedAt(){return createdAt;} public Instant getReadyAt(){return readyAt;}
 public Instant getDeliveredAt(){return deliveredAt;} public String getIdempotencyKey(){return idempotencyKey;}
 public void setCustomerId(UUID v){customerId=v;} public void setRestaurantId(UUID v){restaurantId=v;}
 public void setTotal(BigDecimal v){total=v;} public void setLat(double v){lat=v;} public void setLng(double v){lng=v;}
 public void setStatus(OrderStatus v){status=v;} public void setRiderId(UUID v){riderId=v;}
 public void setReadyAt(Instant v){readyAt=v;} public void setDeliveredAt(Instant v){deliveredAt=v;}
 public void setIdempotencyKey(String v){idempotencyKey=v;}
}
