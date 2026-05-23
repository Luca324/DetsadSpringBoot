package com.example.detsad.repository;

import com.example.detsad.model.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Integer> {

    List<Attendance> findByChildChildId(Integer childId);

    List<Attendance> findByDate(LocalDate date);

    List<Attendance> findByDateBetween(LocalDate from, LocalDate to);

    long countByChildChildId(Integer childId);

    long countByChildChildIdAndStatusIn(Integer childId, Collection<String> statuses);
}
