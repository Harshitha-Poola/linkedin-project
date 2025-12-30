package com.project.linkedIn.posts_service.clients;


import com.project.linkedIn.posts_service.dto.PersonDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "CONNECTION-SERVICE",path = "/core")
public interface ConnectionClient {
    // it will give port and ip of that sevice
    @GetMapping("/firstDegree")
    List<PersonDto> getFirstDegree();

}
