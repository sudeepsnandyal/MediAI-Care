package com.mediai.controller;

import com.mediai.dto.ApiResponse;
import com.mediai.entity.Doctor;
import com.mediai.service.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/doctors")
@CrossOrigin(origins = "*")
public class DoctorController {
    @Autowired private DoctorService doctorService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Doctor>>> getAll() { return ResponseEntity.ok(doctorService.getAllDoctors()); }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Doctor>> getById(@PathVariable Long id) { return ResponseEntity.ok(doctorService.getDoctorById(id)); }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Doctor>>> search(@RequestParam String keyword) { return ResponseEntity.ok(doctorService.searchDoctors(keyword)); }

    @GetMapping("/specialization/{spec}")
    public ResponseEntity<ApiResponse<List<Doctor>>> bySpec(@PathVariable String spec) { return ResponseEntity.ok(doctorService.getDoctorsBySpecialization(spec)); }

    @GetMapping("/top-rated")
    public ResponseEntity<ApiResponse<List<Doctor>>> topRated() { return ResponseEntity.ok(doctorService.getTopRatedDoctors()); }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Doctor>> update(@PathVariable Long id, @RequestBody Doctor d) { return ResponseEntity.ok(doctorService.updateDoctor(id, d)); }
}
