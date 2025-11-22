package com.quanlydanhsachcongviec.controller;

import com.quanlydanhsachcongviec.entity.Task;
import com.quanlydanhsachcongviec.service.ITaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@Controller
@RequestMapping("/tasks")
public class TaskController {

    @Autowired
    private ITaskService service;

    private final String UPLOAD_DIR = System.getProperty("user.home") + "/task_uploads/";

    // ========================= LIST ==============================
    @GetMapping
    public String list(
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "minHours", required = false) Integer minHours,
            @RequestParam(name = "maxHours", required = false) Integer maxHours,
            @RequestParam(name = "sort", required = false, defaultValue = "asc") String sort,
            Model model) {

        boolean hasFilter =
                (name != null && !name.isEmpty()) ||
                        (status != null && !status.isEmpty()) ||
                        minHours != null ||
                        maxHours != null;

        List<Task> list = hasFilter
                ? new ArrayList<>(service.search(name, status, minHours, maxHours))
                : new ArrayList<>(service.findAll());

        list.sort(sort.equals("asc")
                ? Comparator.comparing(Task::getName, String.CASE_INSENSITIVE_ORDER)
                : Comparator.comparing(Task::getName, String.CASE_INSENSITIVE_ORDER).reversed());

        model.addAttribute("list", list);
        model.addAttribute("sort", sort);
        model.addAttribute("name", name);
        model.addAttribute("status", status);
        model.addAttribute("minHours", minHours);
        model.addAttribute("maxHours", maxHours);

        model.addAttribute("statuses", List.of("Chưa làm", "Đang làm", "Hoàn thành"));

        return "list";
    }

    // ========================= CREATE FORM ==========================
    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("task", new Task());
        model.addAttribute("statuses", List.of("Chưa làm", "Đang làm", "Hoàn thành"));
        return "create";
    }

    // ========================= SAVE ===============================
    @PostMapping("/save")
    public String save(@ModelAttribute Task task,
                       @RequestParam(name = "imageFile", required = false) MultipartFile file) throws Exception {

        String imageName = uploadFile(file);
        if (imageName != null) {
            task.setImage(imageName);
        }

        service.save(task);
        return "redirect:/tasks";
    }

    // ========================= EDIT FORM ===========================
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable("id") Long id, Model model) {
        model.addAttribute("task", service.findById(id));
        model.addAttribute("statuses", List.of("Chưa làm", "Đang làm", "Hoàn thành"));
        return "edit";
    }

    // ========================= UPDATE ===============================
    @PostMapping("/update")
    public String update(@ModelAttribute Task task,
                         @RequestParam(name = "imageFile", required = false) MultipartFile file) throws Exception {

        Task existing = service.findById(task.getId());
        String imageName = uploadFile(file);

        task.setImage(imageName != null ? imageName : existing.getImage());

        service.save(task);
        return "redirect:/tasks";
    }

    // ========================= DELETE ===============================
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable("id") Long id) {
        service.delete(id);
        return "redirect:/tasks";
    }

    // ========================= DETAIL ===============================
    @GetMapping("/detail/{id}")
    public String detail(@PathVariable("id") Long id, Model model) {

        Task task = service.findById(id);
        if (task == null) return "redirect:/tasks";

        model.addAttribute("task", task);
        return "detail";
    }

    // ========================= UPLOAD FUNCTION =======================
    private String uploadFile(MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) return null;

        Files.createDirectories(Paths.get(UPLOAD_DIR));

        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Path path = Paths.get(UPLOAD_DIR + fileName);

        Files.write(path, file.getBytes());
        return fileName;
    }
}
