package com.phannaty.portfolio.controller;

import com.phannaty.portfolio.model.SkillCategory;
import com.phannaty.portfolio.service.SkillService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class SkillController {

    private final SkillService skillService;

    @GetMapping("/skills")
    public ResponseEntity<List<SkillCategory>> getSkills() {
        return ResponseEntity.ok(skillService.getAll());
    }
}
