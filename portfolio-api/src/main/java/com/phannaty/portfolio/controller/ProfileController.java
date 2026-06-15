package com.phannaty.portfolio.controller;

import com.phannaty.portfolio.dto.ProfileDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Laravel equivalent:
 *
 *   Route::get('/api/profile', [ProfileController::class, 'show']);
 *
 *   class ProfileController extends Controller {
 *       public function show() { return response()->json([...]); }
 *   }
 *
 * In Spring Boot, the route and controller are combined via annotations:
 *   @RestController   = tells Spring this class handles HTTP requests and returns JSON
 *   @RequestMapping   = base URL prefix for all methods in this class
 *   @GetMapping       = handles GET requests (like Route::get in Laravel)
 */
@RestController
@RequestMapping("/api/v1")
public class ProfileController {

    @GetMapping("/profile")
    public ResponseEntity<ProfileDto> getProfile() {

        ProfileDto profile = ProfileDto.builder()
                .name("Phanna Ty")
                .title("Full-stack Developer")
                .summary("Full-stack developer with 10+ years of experience in Laravel, Vue.js, Flutter, " +
                         "and API integration, specializing in building scalable web platforms and business " +
                         "automation solutions across banking, e-commerce, and SME sectors.")
                .email("phanna.ty@hotmail.com")
                .phone("098889007")
                .website("phannaty.com")
                .location("Phnom Penh, Cambodia")
                .openToWork(List.of(
                        "Fintech",
                        "Digital Banking",
                        "Full-stack Development",
                        "Laravel · Vue · Flutter"
                ))
                .build();

        // ResponseEntity = like Laravel's response()->json() with HTTP status control
        return ResponseEntity.ok(profile);
    }
}
