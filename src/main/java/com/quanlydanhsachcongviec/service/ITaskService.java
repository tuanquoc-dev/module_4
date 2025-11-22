package com.quanlydanhsachcongviec.service;


import com.quanlydanhsachcongviec.entity.Task;

import java.util.List;

public interface ITaskService {

    List<Task> findAll();
    Task findById(Long id);
    Task save(Task task);
    void delete(Long id);

    List<Task> search(String name, String status, Integer minHour, Integer maxHour);
}

