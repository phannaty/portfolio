package com.phannaty.portfolio.controller;

import com.phannaty.portfolio.model.Experience;
import com.phannaty.portfolio.service.ExperienceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Full CRUD routes for Experience.
 *
 * Laravel equivalent (routes/api.php):
 *   Route::get('/experiences',          [ExperienceController::class, 'index']);
 *   Route::get('/experiences/{id}',     [ExperienceController::class, 'show']);
 *   Route::post('/experiences',         [ExperienceController::class, 'store']);
 *   Route::put('/experiences/{id}',     [ExperienceController::class, 'update']);
 *   Route::delete('/experiences/{id}',  [ExperienceController::class, 'destroy']);
 *
 * In Spring Boot, the route AND the method live in the same file.
 * The annotation name = HTTP method. The path = URL after the prefix.
 */
@RestController
@RequestMapping("/api/v1/experiences")   // ← base prefix for all routes below
@RequiredArgsConstructor
public class ExperienceController {

    private final ExperienceService experienceService;

    // ─── GET /api/v1/experiences ──────────────────────────────────────────────
    // Laravel: public function index() { return Experience::all(); }
    @GetMapping
    public ResponseEntity<List<Experience>> index() {
        return ResponseEntity.ok(experienceService.getAll());
    }

    // ─── GET /api/v1/experiences/{id} ─────────────────────────────────────────
    // @PathVariable → binds {id} from the URL to the method parameter
    // Laravel: public function show($id) { return Experience::findOrFail($id); }
    @GetMapping("/{id}")
    public ResponseEntity<Experience> show(@PathVariable Long id) {
        return ResponseEntity.ok(experienceService.getById(id));
    }

    // ─── POST /api/v1/experiences ─────────────────────────────────────────────
    // @RequestBody → reads JSON body and maps it to Experience object
    // Laravel: public function store(Request $request) { Experience::create($request->all()); }
    @PostMapping
    public ResponseEntity<Experience> store(@RequestBody Experience experience) {
        Experience created = experienceService.create(experience);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // ─── PUT /api/v1/experiences/{id} ─────────────────────────────────────────
    // Laravel: public function update(Request $request, $id) { ... }
    @PutMapping("/{id}")
    public ResponseEntity<Experience> update(@PathVariable Long id,
                                             @RequestBody Experience experience) {
        return ResponseEntity.ok(experienceService.update(id, experience));
    }

    // ─── DELETE /api/v1/experiences/{id} ──────────────────────────────────────
    // Laravel: public function destroy($id) { Experience::findOrFail($id)->delete(); }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> destroy(@PathVariable Long id) {
        experienceService.delete(id);
        return ResponseEntity.noContent().build();   // 204 No Content
    }
}
