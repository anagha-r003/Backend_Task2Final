package com.rapidrise.task2_jwt_crud_api.controller;

import com.rapidrise.task2_jwt_crud_api.dto.CreateTaskRequest;
import com.rapidrise.task2_jwt_crud_api.dto.UpdateTaskRequest;
import com.rapidrise.task2_jwt_crud_api.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    public ResponseEntity<?> createTask(@RequestBody CreateTaskRequest request){
        return taskService.createTask(request);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> updateTask(
            @PathVariable Long id,
            @RequestBody UpdateTaskRequest request){

        return taskService.updateTask(id,request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTask(@PathVariable Long id){
        return taskService.deleteTask(id);
    }

    @GetMapping
    public ResponseEntity<?> getUserTasks(){
        return taskService.getUserTasks();
    }
}
