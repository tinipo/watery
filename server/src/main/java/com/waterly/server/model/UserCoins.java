package com.waterly.server.model;

import jakarta.persistence.*;

@Entity
@Table(name = "user_coins")
public class UserCoins {

    @Id
    @Column(name = "user_id")
    private Integer userId;

    @Column
    private Integer balance = 0;

    public UserCoins() {}

    public UserCoins(Integer userId, Integer balance) {
        this.userId = userId;
        this.balance = balance;
    }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public Integer getBalance() { return balance; }
    public void setBalance(Integer balance) { this.balance = balance; }
}
