package com.manoj.taskmanager.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.manoj.taskmanager.entity.Task;

public interface TaskRepository extends JpaRepository<Task, Long> {
    
}
