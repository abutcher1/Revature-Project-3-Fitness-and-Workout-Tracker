package com.revature.fitness.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

/**
 * An application user. Other entities (Workout, Goal) should reference this with
 * {@code @ManyToOne User owner}; add the matching {@code @OneToMany(mappedBy = "owner")} here
 * only if a feature needs to navigate from the user to its records.
 */
@Entity
// "user" is a reserved word in PostgreSQL, so the table is named "users".
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /** Optional. Unique when present (PostgreSQL allows multiple NULLs in a unique column). */
    @Column(unique = true)
    private String email;

    /** BCrypt hash; the raw password is never stored. */
    @Column(nullable = false)
    private String passwordHash;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
}
