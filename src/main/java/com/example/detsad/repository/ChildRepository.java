package com.example.detsad.repository;

import com.example.detsad.model.Child;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChildRepository extends JpaRepository<Child, Integer> {

    List<Child> findByDepartureDateIsNull();
}
