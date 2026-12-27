package com.tomato.dispatch.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="riders")
public class Rider {
 @Id private UUID id=UUID.randomUUID();
 @Column(nullable=false) private int capacity=2;
 @Column(nullable=false) private boolean online=false;
 private Instant lastPing;
 private int activeOrders=0;
 public UUID getId(){return id;} public int getCapacity(){return capacity;}
 public boolean isOnline(){return online;} public Instant getLastPing(){return lastPing;}
 public int getActiveOrders(){return activeOrders;}
 public void setCapacity(int v){capacity=v;} public void setOnline(boolean v){online=v;}
 public void setLastPing(Instant v){lastPing=v;} public void setActiveOrders(int v){activeOrders=v;}
}
