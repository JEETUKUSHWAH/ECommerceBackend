package com.e_commerce.ECommerceBackend.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "queries")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Query {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name="query_id", nullable = false)
    private UUID queryId;

    @Column(name ="userId", nullable = false)
    private UUID userId;

    @Column(name = "user_email", nullable = false, length = 250)
    private String userEmail;

    @Column(name = "subject", nullable = false, length = 280)
    private String subject;

    @Column(name = "message", nullable = false, length = 60)
    private String message;


}
