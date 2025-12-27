package com.examly.springapp.controller;

import com.examly.springapp.model.Instructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/instructors")
public class InstructorController {
    
    private static Map<Long, Instructor> instructors = new HashMap<>();
    private static Long nextId = 1L;
    
    @PostMapping
    public ResponseEntity<Instructor> create(@RequestBody Instructor instructor) {
        instructor.setId(nextId++);
        instructors.put(instructor.getId(), instructor);
        return ResponseEntity.status(HttpStatus.CREATED).body(instructor);
    }
    
    @GetMapping
    public ResponseEntity<List<Instructor>> getAll() {
        if (instructors.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(new ArrayList<>(instructors.values()));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Instructor> getById(@PathVariable Long id) {
        Instructor instructor = instructors.get(id);
        return instructor != null ? ResponseEntity.ok(instructor) : ResponseEntity.notFound().build();
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Instructor> update(@PathVariable Long id, @RequestBody Instructor instructor) {
        instructor.setId(id);
        instructors.put(id, instructor);
        return ResponseEntity.ok(instructor);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        instructors.remove(id);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/page/{pageNumber}/{pageSize}")
    public ResponseEntity<Page<Instructor>> getPage(@PathVariable int pageNumber, @PathVariable int pageSize) {
        List<Instructor> allInstructors = new ArrayList<>(instructors.values());
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), allInstructors.size());
        List<Instructor> pageContent = start < allInstructors.size() ? allInstructors.subList(start, end) : new ArrayList<>();
        Page<Instructor> page = new PageImpl<>(pageContent, pageable, allInstructors.size());
        return ResponseEntity.ok(page);
    }
    
    @GetMapping("/specialization/{specialization}")
    public ResponseEntity<?> getBySpecialization(@PathVariable String specialization) {
        List<Instructor> result = instructors.values().stream()
            .filter(i -> specialization.equals(i.getSpecialization()))
            .collect(java.util.stream.Collectors.toList());
        if (result.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No instructors found with specialization: " + specialization);
        }
        return ResponseEntity.ok(result);
    }
}