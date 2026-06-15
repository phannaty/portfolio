package com.phannaty.portfolio.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Laravel equivalent: app/Models/Experience.php
 *
 * @Entity     → tells JPA "map this class to a database table"
 * @Table      → specifies the table name (like Laravel's $table property)
 * @Id         → marks the primary key
 * @GeneratedValue → auto-increment (like $table->id() in migrations)
 * @Column     → maps a field to a column (optional if field name matches column name)
 *
 * @ElementCollection → stores a List<String> in a separate joined table automatically.
 *   JPA creates: experience_responsibilities(experience_id, responsibility)
 *   Laravel equivalent: a hasMany() relationship to a simple string table.
 */
@Entity
@Table(name = "experiences")
@Data
@Builder
@NoArgsConstructor   // JPA requires a no-args constructor to instantiate entities
@AllArgsConstructor  // Lombok: constructor with all fields (used by @Builder internally)
public class Experience {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String company;

    @Column(nullable = false)
    private String role;

    private String periodStart;   // e.g. "September 2022"
    private String periodEnd;     // e.g. "Present" or "September 2022"

    @Column(name = "is_current", nullable = false)
    private boolean current;

    private int sortOrder;

    /**
     * Stores each responsibility as a row in a separate table.
     * JPA automatically creates: experience_responsibilities(experience_id, responsibility)
     * No @ManyToOne/@OneToMany needed — this is for simple string lists.
     */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "experience_responsibilities", joinColumns = @JoinColumn(name = "experience_id"))
    @Column(name = "responsibility", columnDefinition = "TEXT")
    @OrderColumn(name = "sort_index")
    private List<String> responsibilities;
}
