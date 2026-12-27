package com.tomato.dispatch.api;
import com.tomato.dispatch.service.TrackingService;import org.springframework.http.MediaType;import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;import java.util.UUID;
@RestController @RequestMapping("/api/orders")
public class TrackingController {
 private final TrackingService tracking;public TrackingController(TrackingService t){tracking=t;}
 @GetMapping(value="/{id}/track",produces=MediaType.TEXT_EVENT_STREAM_VALUE) SseEmitter track(@PathVariable UUID id){return tracking.subscribe(id);}
}
