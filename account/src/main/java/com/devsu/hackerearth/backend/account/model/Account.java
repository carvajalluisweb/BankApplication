package com.devsu.hackerearth.backend.account.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@Entity
@Table(name = "accounts")
@EqualsAndHashCode(callSuper = true)
public class Account extends Base {

    @Column(unique = true, nullable = false)
    private String number;
    
    private String type;
    private double initialAmount;
    private boolean isActive;

    @Column(name = "client_id", nullable = false)
    private Long clientId;
}
