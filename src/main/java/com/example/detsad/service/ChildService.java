package com.example.detsad.service;

import com.example.detsad.model.Attendance;
import com.example.detsad.model.Child;
import com.example.detsad.repository.AttendanceRepository;
import com.example.detsad.repository.ChildRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ChildService {

    private final ChildRepository childRepository;
    private final AttendanceRepository attendanceRepository;

    public ChildService(ChildRepository childRepository, AttendanceRepository attendanceRepository) {
        this.childRepository = childRepository;
        this.attendanceRepository = attendanceRepository;
    }

    public List<Child> getAllChildren() {
        return childRepository.findAll();
    }

    public List<Child> getAllActiveChildren() {
        return childRepository.findByDepartureDateIsNull();
    }

    public Optional<Child> getChildById(Integer id) {
        return childRepository.findById(id);
    }

    public Child createChild(Child child) {
        child.setChildId(null);
        return childRepository.save(child);
    }

    public Optional<Child> updateChild(Integer id, Child updatedChild) {
        return childRepository.findById(id).map(existing -> {
            existing.setFirstName(updatedChild.getFirstName());
            existing.setLastName(updatedChild.getLastName());
            existing.setPatronymic(updatedChild.getPatronymic());
            existing.setBirthDate(updatedChild.getBirthDate());
            existing.setEnrollmentDate(updatedChild.getEnrollmentDate());
            existing.setDepartureDate(updatedChild.getDepartureDate());
            existing.setSpecialNotes(updatedChild.getSpecialNotes());
            return childRepository.save(existing);
        });
    }

    public boolean deleteChild(Integer id) {
        if (!childRepository.existsById(id)) {
            return false;
        }
        childRepository.deleteById(id);
        return true;
    }

    public List<Attendance> getAttendanceByChildId(Integer id) {
        return attendanceRepository.findByChildChildId(id);
    }
}
