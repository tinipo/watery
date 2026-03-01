package com.waterly.server.repository;

import com.waterly.server.model.UserCoins;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserCoinsRepository extends JpaRepository<UserCoins, Integer> {
}
