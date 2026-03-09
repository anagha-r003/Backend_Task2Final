package com.rapidrise.task2_jwt_crud_api.service;

import com.rapidrise.task2_jwt_crud_api.dto.CreateTaskRequest;
import com.rapidrise.task2_jwt_crud_api.dto.ResponseStructure;
import com.rapidrise.task2_jwt_crud_api.dto.UpdateTaskRequest;
import com.rapidrise.task2_jwt_crud_api.entity.Task;
import com.rapidrise.task2_jwt_crud_api.entity.User;
import com.rapidrise.task2_jwt_crud_api.exception.TaskNotFoundException;
import com.rapidrise.task2_jwt_crud_api.exception.UnauthorizedTaskAccessException;
import com.rapidrise.task2_jwt_crud_api.repository.TaskRepository;
import com.rapidrise.task2_jwt_crud_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    private User getLoggedInUser(){

        String username = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public ResponseEntity<ResponseStructure<Task>> createTask(CreateTaskRequest request){

        User user = getLoggedInUser();

        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setUser(user);

        taskRepository.save(task);

        ResponseStructure<Task> response = new ResponseStructure<>();
        response.setStatus(HttpStatus.CREATED.value());
        response.setMessage("Task created");
        response.setData(task);

        return new ResponseEntity<>(response,HttpStatus.CREATED);
    }


    public ResponseEntity<ResponseStructure<Task>> updateTask(Long id, UpdateTaskRequest request){

        User loggedUser = getLoggedInUser();

        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Task not found"));

        if(!task.getUser().getId().equals(loggedUser.getId())){
            throw new UnauthorizedTaskAccessException("You cannot update another user's task");
        }

        if(request.getTitle()!=null)
            task.setTitle(request.getTitle());

        if(request.getDescription()!=null)
            task.setDescription(request.getDescription());

        taskRepository.save(task);

        ResponseStructure<Task> response = new ResponseStructure<>();
        response.setStatus(HttpStatus.OK.value());
        response.setMessage("Task updated");
        response.setData(task);

        return new ResponseEntity<>(response,HttpStatus.OK);
    }
    public ResponseEntity<ResponseStructure<String>> deleteTask(Long id){

        User loggedUser = getLoggedInUser();

        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Task not found"));

        if(!task.getUser().getId().equals(loggedUser.getId())){
            throw new UnauthorizedTaskAccessException("You cannot delete another user's task");
        }

        taskRepository.delete(task);

        ResponseStructure<String> response = new ResponseStructure<>();
        response.setStatus(HttpStatus.OK.value());
        response.setMessage("Task deleted");

        return new ResponseEntity<>(response,HttpStatus.OK);
    }


    public ResponseEntity<ResponseStructure<List<Task>>> getUserTasks(){

        User user = getLoggedInUser();

        List<Task> tasks = taskRepository.findByUser(user);

        ResponseStructure<List<Task>> response = new ResponseStructure<>();
        response.setStatus(HttpStatus.OK.value());
        response.setMessage("User tasks fetched");
        response.setData(tasks);

        return new ResponseEntity<>(response,HttpStatus.OK);
    }
}
