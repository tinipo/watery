package com.waterly.server.repository;

import com.waterly.server.model.UserPlant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserPlantRepository extends JpaRepository<UserPlant, Integer> {

    List<UserPlant> findByUserId(Integer userId);

    Optional<UserPlant> findByUserIdAndIsActiveTrue(Integer userId);

    boolean existsByUserIdAndPlantId(Integer userId, Integer plantId);

    @Modifying
    @Query("UPDATE UserPlant up SET up.isActive = false WHERE up.user.id = :userId")
    void deactivateAllForUser(@Param("userId") Integer userId);
}
