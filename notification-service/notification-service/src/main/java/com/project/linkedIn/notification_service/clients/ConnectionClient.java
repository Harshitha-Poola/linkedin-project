package com.project.linkedIn.notification_service.clients;



import com.project.linkedIn.notification_service.dto.PersonDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

@FeignClient(name = "CONNECTION-SERVICE",path = "/core")
public interface ConnectionClient {
    // it will give port and ip of that sevice
    @GetMapping("/firstDegree")
    List<PersonDto> getFirstDegree(@RequestHeader("X-User-Id") Long userId);

}
