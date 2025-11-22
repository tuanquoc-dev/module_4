package com.quanlydanhsachcongviec.service.impl;


import com.quanlydanhsachcongviec.entity.Task;
import com.quanlydanhsachcongviec.repository.TaskRepository;
import com.quanlydanhsachcongviec.service.ITaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TaskService implements ITaskService {

    @Autowired
    private TaskRepository repository;

    @Override
    public List<Task> search(String name, String status, Integer minHour, Integer maxHour) {

        String finalName = (name == null) ? "" : name;
        Integer finalMin = (minHour == null) ? 0 : minHour;
        Integer finalMax = (maxHour == null) ? 9999 : maxHour;

        if (status == null || status.trim().isEmpty()) {

            return repository.findByNameContainingIgnoreCase(finalName)
                    .stream()
                    .filter(t -> t.getHours() != null
                            && t.getHours() >= finalMin
                            && t.getHours() <= finalMax)
                    .toList();
        }

        return repository.findByNameContainingIgnoreCaseAndStatusAndHoursBetween(
                finalName, status, finalMin, finalMax
        );
    }

    @Override
    public List<Task> findAll() {
        return repository.findAll();
    }

    @Override
    public Task findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    public Task save(Task task) {
        return repository.save(task);
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }
}

