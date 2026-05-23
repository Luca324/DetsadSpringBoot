package com.example.detsad.controller;

import com.example.detsad.model.Attendance;
import com.example.detsad.service.AttendanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/attendance")
@Tag(name = "attendance-controller", description = "Операции с посещаемостью")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @GetMapping
    @Operation(summary = "Вся посещаемость", description = "Возвращает все записи посещаемости")
    public List<Attendance> getAllAttendance() {
        return attendanceService.getAllAttendance();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Запись по ID", description = "Возвращает одну запись посещаемости")
    public ResponseEntity<Attendance> getAttendanceById(@PathVariable Integer id) {
        return attendanceService.getAttendanceById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Отметить посещаемость", description = "Создает новую запись посещаемости")
    public ResponseEntity<?> createAttendance(@RequestBody Attendance attendance) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(attendanceService.createAttendance(attendance));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить запись", description = "Обновляет существующую запись посещаемости")
    public ResponseEntity<?> updateAttendance(@PathVariable Integer id, @RequestBody Attendance attendance) {
        try {
            return attendanceService.updateAttendance(id, attendance)
                    .<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить запись", description = "Удаляет запись посещаемости по ID")
    public ResponseEntity<Void> deleteAttendance(@PathVariable Integer id) {
        boolean deleted = attendanceService.deleteAttendance(id);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @GetMapping("/child/{childId}")
    @Operation(summary = "Посещаемость по ребенку", description = "Возвращает записи по childId")
    public List<Attendance> getAttendanceByChild(@PathVariable Integer childId) {
        return attendanceService.getAttendanceByChildId(childId);
    }

    @GetMapping("/date/{date}")
    @Operation(summary = "Посещаемость по дате", description = "Возвращает записи за указанную дату")
    public List<Attendance> getAttendanceByDate(@PathVariable LocalDate date) {
        return attendanceService.getAttendanceByDate(date);
    }

    @GetMapping("/range")
    @Operation(summary = "Посещаемость по диапазону", description = "Возвращает записи в диапазоне дат")
    public List<Attendance> getAttendanceByRange(
            @RequestParam LocalDate from,
            @RequestParam LocalDate to
    ) {
        return attendanceService.getAttendanceByRange(from, to);
    }

    @GetMapping("/statistics/{childId}")
    @Operation(summary = "Статистика посещаемости", description = "Возвращает процент посещаемости ребенка")
    public ResponseEntity<?> getStatistics(@PathVariable Integer childId) {
        try {
            return ResponseEntity.ok(attendanceService.getStatistics(childId));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }
}