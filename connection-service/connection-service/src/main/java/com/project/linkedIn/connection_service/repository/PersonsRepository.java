package com.project.linkedIn.connection_service.repository;

import com.project.linkedIn.connection_service.entity.Person;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PersonsRepository extends Neo4jRepository<Person,Long> {
    Optional<Person> getByName(String name);

    @Query("MATCH (personA:Person) -[:CONNECTED_TO]- (personB:Person) WHERE personA.userId = $userId RETURN personB")
    List<Person> getFirstDegreeConnections(Long userId);

    @Query("MATCH (a:Person {userId: $userId1}), (b:Person {userId: $userId2}) " +
            "MERGE (a)-[:CONNECTED_TO]-(b) RETURN count(*)")
    int createConnection(@Param("userId1") Long userId1, @Param("userId2") Long userId2);

    @Query("""
    MATCH (p1:Person)-[r:REQUESTED_TO]->(p2:Person)
    WHERE p1.userId = $senderId AND p2.userId = $receiverId
    RETURN count(r) > 0 AS exists
    """)
    boolean connectionRequestExists(Long senderId, Long receiverId);


    @Query("""
    MATCH (p1:Person)-[r:CONNECTED_TO]- (p2:Person)
    WHERE p1.userId = $senderId AND p2.userId = $receiverId
    RETURN count(r) > 0 AS exists
    """)
    boolean alreadyConnected(Long senderId, Long receiverId);


    @Query("""
    MATCH (p1:Person), (p2:Person)
    WHERE p1.userId = $senderId AND p2.userId = $receiverId
    CREATE (p1)-[:REQUESTED_TO]->(p2)
    """)
    void sendConnectionRequest(Long senderId, Long receiverId);


    @Query("""
    MATCH (p1:Person)-[r:REQUESTED_TO]->(p2:Person)
    WHERE p1.userId = $senderId AND p2.userId = $receiverId
    DELETE r
    CREATE (p1)-[:CONNECTED_TO]->(p2)
    """)
    void acceptConnectionRequest(Long senderId,Long receiverId);

    @Query("""
    MATCH (p1:Person)-[r:REQUESTED_TO]->(p2:Person)
    WHERE p1.userId = $senderId AND p2.userId = $receiverId
    DELETE r
    """)
    void rejectConnectionRequest(Long senderId,Long receiverId);


}
