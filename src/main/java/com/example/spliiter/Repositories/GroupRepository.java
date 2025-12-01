package com.example.spliiter.Repositories;

import com.example.spliiter.Model.Group;
import com.example.spliiter.Model.User;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface GroupRepository extends JpaRepository<Group, Long> {
    @Query("SELECT u FROM Group g JOIN g.users u WHERE g.groupId = :groupId")
    Page<User> findUsersByGroupId(@Param("groupId") Long groupId, Pageable pageable);

    @Query("SELECT u FROM Group g JOIN g.users u WHERE g.groupId = :groupId AND u.userId = :userId")
    Optional<User> findUserByGroupIdAndUserId(@Param("groupId") Long groupId, @Param("userId") Long userId);

    @Query("SELECT u FROM Group g JOIN g.users u WHERE g.groupId = :groupId")
    List<User> findUsersByGroupId(@Param("groupId") Long groupId);

    Group findByGroupname(String groupname);
}
