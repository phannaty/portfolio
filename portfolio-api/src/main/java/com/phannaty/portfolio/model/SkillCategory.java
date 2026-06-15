package com.phannaty.portfolio.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "skill_categories")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkillCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;       // e.g. "Backend", "Frontend", "Database"

    private int sortOrder;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "skill_items", joinColumns = @JoinColumn(name = "skill_category_id"))
    @Column(name = "item")
    @OrderColumn(name = "sort_index")
    private List<String> items; // e.g. ["Laravel", "Node.js (basic)", "PHP"]
}
