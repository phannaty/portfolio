package com.phannaty.portfolio.repository;

import com.phannaty.portfolio.model.Experience;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Laravel equivalent: Experience::orderBy('sort_order')->get()
 *
 * JpaRepository<Experience, Long> gives you these for free — no SQL needed:
 *   findAll()              → Experience::all()
 *   findById(id)           → Experience::find($id)
 *   save(experience)       → $experience->save()
 *   delete(experience)     → $experience->delete()
 *   count()                → Experience::count()
 *
 * Custom methods: Spring Data reads the method NAME and generates the SQL.
 * findByCurrentTrue() → SELECT * FROM experiences WHERE current = true
 * findAllByOrderBySortOrderAsc() → SELECT * FROM experiences ORDER BY sort_order ASC
 */
@Repository
public interface ExperienceRepository extends JpaRepository<Experience, Long> {

    List<Experience> findAllByOrderBySortOrderAsc();
}
