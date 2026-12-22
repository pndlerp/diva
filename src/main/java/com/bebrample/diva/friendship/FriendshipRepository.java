package com.bebrample.diva.friendship;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface FriendshipRepository extends JpaRepository<Friendship, Long> {

    @Query("select f from Friendship f " +
            "where (f.requester.id=:userAId and f.reciever.id=:userBId) " +
            "or (f.requester.id=:userBId and f.reciever.id=:userAId)")
    Optional<Friendship> findByIdBetweenUsers(Long userAId, Long userBId);

    @Query("select f from Friendship f " +
            "where (f.requester.id=:userId or f.reciever.id=:userId) ")
    List<Friendship> findAllFriendsById(Long userId);
}
