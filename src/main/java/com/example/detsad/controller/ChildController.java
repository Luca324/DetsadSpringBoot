package com.example.detsad.controller;

import com.example.detsad.model.Attendance;
import com.example.detsad.model.Child;
import com.example.detsad.service.ChildService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/children")
@Tag(name = "child-controller", description = "Операции с детьми")
public class ChildController {

    private final ChildService childService;

    public ChildController(ChildService childService) {
        this.childService = childService;
    }

    @GetMapping
    @Operation(summary = "Список детей", description = "Возвращает всех детей")
    public List<Child> getAllChildren() {
        return childService.getAllChildren();
    }

    @GetMapping("/active")
    @Operation(summary = "Список активных детей", description = "Возвращает всех активных детей")
    public List<Child> getAllActiveChildren() {
        return childService.getAllActiveChildren();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ребенок по ID", description = "Возвращает одного активного ребенка")
    public ResponseEntity<Child> getChildById(@PathVariable Integer id) {
        return childService.getChildById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Создать ребенка", description = "Создает новую запись ребенка")
    public ResponseEntity<Child> createChild(@RequestBody Child child) {
        return ResponseEntity.status(HttpStatus.CREATED).body(childService.createChild(child));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить ребенка", description = "Обновляет данные активного ребенка")
    public ResponseEntity<Child> updateChild(@PathVariable Integer id, @RequestBody Child child) {
        return childService.updateChild(id, child)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить ребенка", description = "Физически удаляет запись ребенка из БД")
    public ResponseEntity<Void> deleteChild(@PathVariable Integer id) {
        boolean deleted = childService.deleteChild(id);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}/attendance")
    @Operation(summary = "Посещаемость ребенка", description = "Возвращает список посещаемости по ребенку")
    public List<Attendance> getChildAttendance(@PathVariable Integer id) {
        return childService.getAttendanceByChildId(id);
    }
}