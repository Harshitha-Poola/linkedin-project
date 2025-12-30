package com.project.linkedIn.connection_service.service;


import com.project.linkedIn.connection_service.auth.UserContextHolder;
import com.project.linkedIn.connection_service.entity.Person;
import com.project.linkedIn.connection_service.event.AcceptConnectionRequestEvent;
import com.project.linkedIn.connection_service.event.SendConnectionRequestEvent;
import com.project.linkedIn.connection_service.repository.PersonsRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ConnectionsService {

    private final PersonsRepository personsRepository;
    private final KafkaTemplate<Long, SendConnectionRequestEvent> sendConnectionRequestEventKafkaTemplate;
    private final KafkaTemplate<Long, AcceptConnectionRequestEvent> acceptConnectionRequestEventKafkaTemplate;


    public List<Person> getFirstDegreeConnections(){
        Long userId= UserContextHolder.getCurrentUserId();
        return personsRepository.getFirstDegreeConnections(userId);
    }

    public Person createPerson(Person person){
        return personsRepository.save(person);
    }

    public int createConnection(Long userId1, Long userId2){
       return personsRepository.createConnection(userId1, userId2);
    }


    public  Boolean sendConnectionRequest(Long receiverId) {
        Long senderId=UserContextHolder.getCurrentUserId();

        if(Objects.equals(senderId, receiverId)){
            throw new RuntimeException("cant send connection request to ur self");
        }

        boolean connectionRequestExists= personsRepository.connectionRequestExists(senderId,receiverId);
        if(connectionRequestExists){
            throw new RuntimeException("Connection request already exists");
        }
        boolean alreadyConnected= personsRepository.alreadyConnected(senderId,receiverId);
        if(alreadyConnected){
            throw new RuntimeException("This two users are already connected");

        }
        personsRepository.sendConnectionRequest(senderId,receiverId);
        SendConnectionRequestEvent sendConnectionRequestEvent=
                SendConnectionRequestEvent.builder().receiverId(receiverId).senderId(senderId).build();
        sendConnectionRequestEventKafkaTemplate.send("send-connection-request-topic",sendConnectionRequestEvent);

        return true;

    }

    public  Boolean acceptConnectionRequest(Long senderId) {
        Long receiverId=UserContextHolder.getCurrentUserId();

        boolean connectionRequestExists= personsRepository.connectionRequestExists(senderId,receiverId);
        if(!connectionRequestExists){
            throw new RuntimeException("Connection request not exists how can i accept");
        }
        personsRepository.acceptConnectionRequest(senderId,receiverId);

        AcceptConnectionRequestEvent acceptConnectionRequestEvent=
                AcceptConnectionRequestEvent.builder().receiverId(receiverId).senderId(senderId).build();
        acceptConnectionRequestEventKafkaTemplate.send("accept-connection-request-topic",acceptConnectionRequestEvent);
        return true;

    }

    public Boolean rejectConnectionRequest(Long senderId) {

        Long receiverId=UserContextHolder.getCurrentUserId();

        boolean connectionRequestExists= personsRepository.connectionRequestExists(senderId,receiverId);
        if(!connectionRequestExists){
            throw new RuntimeException("Connection request not exists how can i reject");
        }
        personsRepository.rejectConnectionRequest(senderId,receiverId);
        return true;
    }
}
