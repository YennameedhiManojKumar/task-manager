
package com.manoj.taskmanager.service;

import com.manoj.taskmanager.dto.TaskRequestDTO;
import com.manoj.taskmanager.dto.TaskResponseDTO;
import com.manoj.taskmanager.entity.Task;
import com.manoj.taskmanager.exception.TaskNotFoundException;
import com.manoj.taskmanager.repository.TaskRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.List;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import static org.junit.jupiter.api.Assertions.assertThrows;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

        @Mock
        private TaskRepository taskRepository;

        @InjectMocks
        private TaskService taskService;

        @Test
        void shouldCreateTaskSuccessfully() {

                // Arrange: Prepare test data
                TaskRequestDTO dto = new TaskRequestDTO();
                dto.setTitle("Learn Testing");
                dto.setDescription("Write my first unit test");
                dto.setStatus("PENDING");

                Task savedTask = new Task(
                                1L,
                                "Learn Testing",
                                "Write my first unit test",
                                "PENDING");

                // Tell the mock repository what to return
                when(taskRepository.save(any(Task.class)))
                                .thenReturn(savedTask);

                // Act: Execute the method we're testing
                TaskResponseDTO response = taskService.createTask(dto);

                // Assert: Check the result
                assertEquals(1L, response.getId());
                assertEquals("Learn Testing", response.getTitle());
                assertEquals("Write my first unit test",
                                response.getDescription());
                assertEquals("PENDING", response.getStatus());

                // Verify that the repository was called
                verify(taskRepository).save(any(Task.class));
        }

        @Test
        void shouldGetAllTasksSuccessfully() {

                // Arrange: Prepare sample tasks
                Task task1 = new Task(
                                1L,
                                "Learn Java",
                                "Understand Java basics",
                                "PENDING");

                Task task2 = new Task(
                                2L,
                                "Learn Spring Boot",
                                "Build REST APIs",
                                "IN_PROGRESS");

                // Tell Mockito what findAll() should return
                when(taskRepository.findAll())
                                .thenReturn(List.of(task1, task2));

                // Act: Call the actual service method
                List<TaskResponseDTO> response = taskService.getAllTasks();

                // Assert: Check returned data
                assertEquals(2, response.size());

                assertEquals(1L, response.get(0).getId());
                assertEquals("Learn Java", response.get(0).getTitle());

                assertEquals(2L, response.get(1).getId());
                assertEquals("Learn Spring Boot", response.get(1).getTitle());

                // Verify repository was called
                verify(taskRepository).findAll();
        }

        @Test
        void shouldGetTaskByIdSuccessfully() {

                // Arrange
                Long taskId = 1L;

                Task task = new Task(
                                1L,
                                "Learn Java",
                                "Understand Java basics",
                                "PENDING");

                when(taskRepository.findById(taskId))
                                .thenReturn(java.util.Optional.of(task));

                // Act
                TaskResponseDTO response = taskService.getTaskById(taskId);

                // Assert
                assertEquals(1L, response.getId());
                assertEquals("Learn Java", response.getTitle());
                assertEquals("Understand Java basics",
                                response.getDescription());
                assertEquals("PENDING", response.getStatus());

                verify(taskRepository).findById(taskId);
        }

        @Test
        void shouldThrowExceptionWhenTaskDoesNotExist() {

                // Arrange
                Long taskId = 999L;

                when(taskRepository.findById(taskId))
                                .thenReturn(Optional.empty());

                // Act and Assert
                TaskNotFoundException exception = assertThrows(
                                TaskNotFoundException.class,
                                () -> taskService.getTaskById(taskId));

                // Verify
                assertEquals(
                                "Task not found with ID: 999",
                                exception.getMessage());

                verify(taskRepository).findById(taskId);
        }

        @Test
        void shouldUpdateTaskSuccessfully() {

                // Arrange: Existing task
                Long taskId = 1L;

                Task existingTask = new Task(
                                1L,
                                "Old Title",
                                "Old Description",
                                "PENDING");

                TaskRequestDTO dto = new TaskRequestDTO();
                dto.setTitle("Updated Java Task");
                dto.setDescription("Learning unit testing");
                dto.setStatus("IN_PROGRESS");

                when(taskRepository.findById(taskId))
                                .thenReturn(Optional.of(existingTask));

                when(taskRepository.save(any(Task.class)))
                                .thenAnswer(invocation -> invocation.getArgument(0));

                // Act
                TaskResponseDTO response = taskService.updateTask(taskId, dto);

                // Assert
                assertEquals("Updated Java Task", response.getTitle());
                assertEquals("Learning unit testing", response.getDescription());
                assertEquals("IN_PROGRESS", response.getStatus());

                verify(taskRepository).findById(taskId);
                verify(taskRepository).save(existingTask);
        }

        @Test
        void shouldDeleteTaskSuccessfully() {

                // Arrange
                Long taskId = 1L;

                Task task = new Task(
                                1L,
                                "Learn Java",
                                "Understand Java basics",
                                "PENDING");

                when(taskRepository.findById(taskId))
                                .thenReturn(Optional.of(task));

                // Act
                taskService.deleteTask(taskId);

                // Assert
                verify(taskRepository).findById(taskId);
                verify(taskRepository).delete(task);
        }

        @Test
        void shouldThrowExceptionWhenDeletingNonExistingTask() {

                // Arrange
                Long taskId = 999L;

                when(taskRepository.findById(taskId))
                                .thenReturn(Optional.empty());

                // Act and Assert
                assertThrows(
                                TaskNotFoundException.class,
                                () -> taskService.deleteTask(taskId));

                // Verify
                verify(taskRepository).findById(taskId);

                // Ensure delete was never called
                verify(taskRepository, never()).delete(any(Task.class));
        }
}
