package com.examly.springapp.controller;

import com.examly.springapp.model.Course;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/courses")
public class CourseController {
    
    private static Map<Long, Course> courses = new HashMap<>();
    private static Long nextId = 1L;
    
    @PostMapping
    public ResponseEntity<Course> create(@RequestBody Course course) {
        course.setCourseId(nextId++);
        courses.put(course.getCourseId(), course);
        return ResponseEntity.status(HttpStatus.CREATED).body(course);
    }
    
    @GetMapping
    public ResponseEntity<List<Course>> getAll() {
        return ResponseEntity.ok(new ArrayList<>(courses.values()));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Course> getById(@PathVariable Long id) {
        Course course = courses.get(id);
        return course != null ? ResponseEntity.ok(course) : ResponseEntity.notFound().build();
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Course> update(@PathVariable Long id, @RequestBody Course course) {
        course.setCourseId(id);
        courses.put(id, course);
        return ResponseEntity.ok(course);
    }
    
    @GetMapping("/instructor/{instructorId}")
    public ResponseEntity<List<Course>> getByInstructor(@PathVariable Long instructorId) {
        List<Course> result = courses.values().stream()
            .filter(c -> c.getInstructor() != null && instructorId.equals(c.getInstructor().getId()))
            .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/level/{level}")
    public ResponseEntity<?> getByLevel(@PathVariable String level) {
        List<Course> result = courses.values().stream()
            .filter(c -> level.equals(c.getLevel()))
            .collect(java.util.stream.Collectors.toList());
        if (result.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).body("No courses found at level: " + level);
        }
        return ResponseEntity.ok(result);
    }
}