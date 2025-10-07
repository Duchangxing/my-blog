package com.myblog.repository;

import com.myblog.model.Friendship;
import com.myblog.model.FriendshipStatus;
import com.myblog.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FriendshipRepository extends JpaRepository<Friendship, Long> {
    
    @Query("SELECT f FROM Friendship f WHERE (f.user = :user1 AND f.friend = :user2) OR (f.user = :user2 AND f.friend = :user1)")
    Optional<Friendship> findFriendship(@Param("user1") User user1, @Param("user2") User user2);

    @Query("SELECT f.friend FROM Friendship f WHERE f.user = :user AND f.status = 'ACCEPTED'")
    List<User> findAcceptedFriends(@Param("user") User user);

    @Query("SELECT f FROM Friendship f WHERE f.friend = :user AND f.status = 'PENDING'")
    Page<Friendship> findPendingFriendRequests(@Param("user") User user, Pageable pageable);

    @Query("SELECT COUNT(f) > 0 FROM Friendship f WHERE " +
           "(f.user = :user1 AND f.friend = :user2 OR f.user = :user2 AND f.friend = :user1) " +
           "AND f.status = 'ACCEPTED'")
    boolean areFriends(@Param("user1") User user1, @Param("user2") User user2);

    @Query("SELECT f FROM Friendship f WHERE f.user = :user OR f.friend = :user")
    Page<Friendship> findAllUserFriendships(@Param("user") User user, Pageable pageable);
}