
package com.manoj.taskmanager.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.manoj.taskmanager.dto.TaskRequestDTO;
import com.manoj.taskmanager.dto.TaskResponseDTO;
import com.manoj.taskmanager.entity.Task;
import com.manoj.taskmanager.exception.TaskNotFoundException;
import com.manoj.taskmanager.repository.TaskRepository;


import java.util.List;

@Service
public class TaskService {

    private static final Logger logger = LoggerFactory.getLogger(TaskService.class);

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public TaskResponseDTO createTask(TaskRequestDTO taskRequestDTO) {

        logger.info("Creating task: {}", taskRequestDTO.getTitle());
        Task task = convertToEntity(taskRequestDTO);
        Task savedTask = taskRepository.save(task);
        logger.info("Task created with ID: {}", savedTask.getId());
        return convertToDTO(savedTask);
    }

    public List<TaskResponseDTO> getAllTasks() {

        return taskRepository.findAll().stream()
                .map(this::convertToDTO)
                .toList();
    }

    public TaskResponseDTO getTaskById(Long id) {

        return convertToDTO(taskRepository.findById(id).orElseThrow(() -> new TaskNotFoundException("Task not found with ID: " + id)));
    }

    public int getTaskCount() {
        return (int) taskRepository.count();
    }


    public TaskResponseDTO updateTask(Long id, TaskRequestDTO dto) {
        Task existingTask = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Task not found with ID: " + id));

        existingTask.setTitle(dto.getTitle());
        existingTask.setDescription(dto.getDescription());
        existingTask.setStatus(dto.getStatus());

        return convertToDTO(taskRepository.save(existingTask));
    }

    public ResponseEntity<Void> deleteTask(Long id) {
        Task existingTask = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Task not found with ID: " + id));

        taskRepository.delete(existingTask);
        return ResponseEntity.noContent().build();
    }

    private Task convertToEntity(TaskRequestDTO taskRequestDTO) {
        Task task = new Task();
        task.setTitle(taskRequestDTO.getTitle());
        task.setDescription(taskRequestDTO.getDescription());
        task.setStatus(taskRequestDTO.getStatus() != null ? taskRequestDTO.getStatus() : "Pending");
        return task;
    }

    private TaskResponseDTO convertToDTO(Task task) {
        TaskResponseDTO taskResponseDTO = new TaskResponseDTO();
        taskResponseDTO.setId(task.getId());
        taskResponseDTO.setTitle(task.getTitle());
        taskResponseDTO.setDescription(task.getDescription());
        taskResponseDTO.setStatus(task.getStatus());
        return taskResponseDTO;
    }

    
}

