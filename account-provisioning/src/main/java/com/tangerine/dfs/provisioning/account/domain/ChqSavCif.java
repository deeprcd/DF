package com.tangerine.dfs.provisioning.account.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "chq_sav_cif")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChqSavCif {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Customer Details
    private String firstName;
    private String lastName;
    private String email;

    // Account Details
    private String checkingAccountNumber;
    private String savingsAccountNumber;

    // Profile (Optional, mostly for tracking source)
    private String profileType;

    @jakarta.persistence.Enumerated(jakarta.persistence.EnumType.STRING)
    private DataState dataState = DataState.NEW;

    private java.time.LocalDateTime updatedDateTime;

    @jakarta.persistence.PrePersist
    @jakarta.persistence.PreUpdate
    public void updateTimestamp() {
        updatedDateTime = java.time.LocalDateTime.now();
    }
}
