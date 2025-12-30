package com.project.linkedIn.connection_service.controller;


import com.project.linkedIn.connection_service.auth.UserContextHolder;
import com.project.linkedIn.connection_service.entity.Person;
import com.project.linkedIn.connection_service.service.ConnectionsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/core")
@RequiredArgsConstructor
public class ConnectionsController {

    private final ConnectionsService connectionsService;

    @GetMapping("/firstDegree")
    public ResponseEntity<List<Person>> getFirstDegree(){

        return ResponseEntity.ok(connectionsService.getFirstDegreeConnections());
    }
    @PostMapping("/person")
    public ResponseEntity<Person> createPerson(@RequestBody Person person){
        return ResponseEntity.ok(connectionsService.createPerson(person));
    }

    @PostMapping("/{userId1}/connect/{userId2}")
    public ResponseEntity<String> createConnection(@PathVariable Long userId1,
                                                   @PathVariable Long userId2){
        int result = connectionsService.createConnection(userId1, userId2);
        return ResponseEntity.ok("Connection created between " + userId1 + " and " + userId2 + ". Result: " + result);
    }

  @PostMapping("/request/{userId}")
  public ResponseEntity<Boolean> sendConnectionRequest(@PathVariable Long userId){
        return ResponseEntity.ok(connectionsService.sendConnectionRequest(userId));
  }

   @PostMapping("/accept/{userId}")
    public ResponseEntity<Boolean> acceptConnectionRequest(@PathVariable Long userId){
        return ResponseEntity.ok(connectionsService.acceptConnectionRequest(userId));
   }

   @PostMapping("/reject/{userId}")
    public ResponseEntity<Boolean> rejectConnectionRequest(@PathVariable Long userId){
        return ResponseEntity.ok(connectionsService.rejectConnectionRequest(userId));
   }

}
