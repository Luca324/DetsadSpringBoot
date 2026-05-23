package com.example.detsad.service;

import com.example.detsad.model.Attendance;
import com.example.detsad.model.Child;
import com.example.detsad.repository.AttendanceRepository;
import com.example.detsad.repository.ChildRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
public class AttendanceService {

    private static final Set<String> ATTENDED_STATUSES = Set.of("PRESENT", "LATE");

    private final AttendanceRepository attendanceRepository;
    private final ChildRepository childRepository;

    public AttendanceService(AttendanceRepository attendanceRepository, ChildRepository childRepository) {
        this.attendanceRepository = attendanceRepository;
        this.childRepository = childRepository;
    }

    public List<Attendance> getAllAttendance() {
        return attendanceRepository.findAll();
    }

    public Optional<Attendance> getAttendanceById(Integer id) {
        return attendanceRepository.findById(id);
    }

    public Attendance createAttendance(Attendance attendance) {
        Child child = resolveActiveChild(attendance);
        attendance.setAttendanceId(null);
        attendance.setChild(child);
        return attendanceRepository.save(attendance);
    }

    public Optional<Attendance> updateAttendance(Integer id, Attendance updatedAttendance) {
        return attendanceRepository.findById(id).map(existing -> {
            existing.setDate(updatedAttendance.getDate());
            existing.setStatus(updatedAttendance.getStatus());
            existing.setNotes(updatedAttendance.getNotes());
            existing.setAbsenceReason(updatedAttendance.getAbsenceReason());
            existing.setSickLeaveScanUrl(updatedAttendance.getSickLeaveScanUrl());

            if (updatedAttendance.getChild() != null && updatedAttendance.getChild().getChildId() != null) {
                Child child = childRepository.findById(
                        updatedAttendance.getChild().getChildId()
                ).orElseThrow(() -> new IllegalArgumentException("Ребёнок не найден"));
                existing.setChild(child);
            }

            return attendanceRepository.save(existing);
        });
    }

    public boolean deleteAttendance(Integer id) {
        if (!attendanceRepository.existsById(id)) {
            return false;
        }
        attendanceRepository.deleteById(id);
        return true;
    }

    public List<Attendance> getAttendanceByChildId(Integer childId) {
        return attendanceRepository.findByChildChildId(childId);
    }

    public List<Attendance> getAttendanceByDate(LocalDate date) {
        return attendanceRepository.findByDate(date);
    }

    public List<Attendance> getAttendanceByRange(LocalDate from, LocalDate to) {
        return attendanceRepository.findByDateBetween(from, to);
    }

    public Map<String, Object> getStatistics(Integer childId) {
        childRepository.findById(childId)
                .orElseThrow(() -> new IllegalArgumentException("Ребёнок не найден"));

        long totalRecords = attendanceRepository.countByChildChildId(childId);
        long attendedDays = attendanceRepository.countByChildChildIdAndStatusIn(childId, ATTENDED_STATUSES);
        double attendancePercent = totalRecords == 0 ? 0.0 : (attendedDays * 100.0) / totalRecords;

        return Map.of(
                "childId", childId,
                "totalRecords", totalRecords,
                "attendedDays", attendedDays,
                "attendancePercent", attendancePercent
        );
    }

    private Child resolveActiveChild(Attendance attendance) {
        if (attendance.getChild() == null || attendance.getChild().getChildId() == null) {
            throw new IllegalArgumentException("Для посещаемости необходимо указать child.childId");
        }
        return childRepository.findById(attendance.getChild().getChildId())
                .orElseThrow(() -> new IllegalArgumentException("Ребёнок не найден"));
    }
}
