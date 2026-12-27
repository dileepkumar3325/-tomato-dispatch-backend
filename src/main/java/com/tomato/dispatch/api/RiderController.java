package com.tomato.dispatch.api;
import com.tomato.dispatch.domain.Offer;import com.tomato.dispatch.service.*;
import jakarta.validation.constraints.*;import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/riders")
public class RiderController {
 private final LocationService locations;private final DispatchService dispatch;
 public RiderController(LocationService l,DispatchService d){locations=l;dispatch=d;}
 public record Location(@DecimalMin("-90") @DecimalMax("90") double lat,@DecimalMin("-180") @DecimalMax("180") double lng){}
 @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('RIDER','ADMIN')")
 @PostMapping("/{id}/location") Map<String,String> location(@PathVariable UUID id,@RequestBody Location r){locations.ping(id,r.lat(),r.lng());return Map.of("result","accepted");}
 @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('RIDER','ADMIN')")
 @GetMapping("/{id}/offers") Map<String,Object> offers(@PathVariable UUID id){
  return Map.of("offers",dispatch.offers(id).stream().map(o->Map.of("offer_id",o.getId(),"order_id",o.getOrderId())).toList());
 }
 @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('RIDER','ADMIN')")
 @PostMapping("/{id}/offers/{offerId}/accept") Map<String,String> accept(@PathVariable UUID id,@PathVariable UUID offerId){dispatch.accept(id,offerId);return Map.of("result","accepted");}
}
