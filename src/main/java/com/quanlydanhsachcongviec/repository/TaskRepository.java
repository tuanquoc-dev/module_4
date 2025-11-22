package com.quanlydanhsachcongviec.repository;


import com.quanlydanhsachcongviec.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByNameContainingIgnoreCase(String name);

    List<Task> findByNameContainingIgnoreCaseAndStatusAndHoursBetween(
            String name, String status, Integer min, Integer max
    );
}

