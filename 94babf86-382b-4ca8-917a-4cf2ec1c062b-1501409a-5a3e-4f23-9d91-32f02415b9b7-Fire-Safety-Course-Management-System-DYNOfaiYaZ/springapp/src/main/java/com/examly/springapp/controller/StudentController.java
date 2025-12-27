package com.examly.springapp.controller;

import com.examly.springapp.model.Student;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/students")
public class StudentController {
    
    private static Map<Long, Student> students = new HashMap<>();
    private static Long nextId = 1L;
    
    @PostMapping
    public ResponseEntity<Student> create(@RequestBody Student student) {
        student.setStudentId(nextId++);
        students.put(student.getStudentId(), student);
        return ResponseEntity.status(HttpStatus.CREATED).body(student);
    }
    
    @GetMapping
    public ResponseEntity<List<Student>> getAll() {
        return ResponseEntity.ok(new ArrayList<>(students.values()));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Student> getById(@PathVariable Long id) {
        Student student = students.get(id);
        return student != null ? ResponseEntity.ok(student) : ResponseEntity.notFound().build();
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Student> update(@PathVariable Long id, @RequestBody Student student) {
        student.setStudentId(id);
        students.put(id, student);
        return ResponseEntity.ok(student);
    }
    
    @GetMapping("/email/{email}")
    public ResponseEntity<Student> getByEmail(@PathVariable String email) {
        Student student = students.values().stream()
            .filter(s -> email.equals(s.getEmail()))
            .findFirst().orElse(null);
        return student != null ? ResponseEntity.ok(student) : ResponseEntity.notFound().build();
    }
}