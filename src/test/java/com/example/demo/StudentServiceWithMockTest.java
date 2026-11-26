package com.example.demo;

import com.example.demo.core.StudentRepository;
import com.example.demo.core.StudentService;
import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.StudentNotFoundException;
import com.example.demo.model.Gender;
import com.example.demo.model.Student;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class StudentServiceWithMockTest {

    @Mock
    private StudentRepository studentServiceTestRepository;

    @InjectMocks
    private StudentService studentServiceTest;

    @Test
    void canGetAllStudents() {
        Student student = new Student("Ivan", "ivan@mail.ru", Gender.MALE);
        when(studentServiceTestRepository.findAll()).thenReturn(List.of(student));

        List<Student> result = studentServiceTest.getAllStudents();

        assertEquals(1, result.size());
        assertEquals("ivan@mail.ru", result.get(0).getEmail());
        verify(studentServiceTestRepository).findAll();
    }

    @Test
    void canGetStudent() {
        Student student = new Student("Ivan2", "ivan2@mail.ru", Gender.MALE);
        when(studentServiceTestRepository.findById(1L)).thenReturn(Optional.of(student));

        Optional<Student> result = studentServiceTest.getStudent(1L);

        assertTrue(result.isPresent());
        assertEquals("ivan2@mail.ru", result.get().getEmail());
        verify(studentServiceTestRepository).findById(1L);
    }

    @Test
    void canAddStudent() {
        Student student = new Student("Ivan3", "ivan3@mail.ru", Gender.MALE);
        when(studentServiceTestRepository.selectExistsEmail("ivan3@mail.ru")).thenReturn(false);

        studentServiceTest.addStudent(student);

        verify(studentServiceTestRepository).save(student);
    }

    @Test
    void willThrowWhenEmailIsTaken() {
        Student student = new Student("Ivan4", "ivan4@mail.ru", Gender.MALE);
        when(studentServiceTestRepository.selectExistsEmail("ivan4@mail.ru")).thenReturn(true);

        BadRequestException e = assertThrows(
                BadRequestException.class,
                () -> studentServiceTest.addStudent(student)
        );

        assertEquals("Email ivan4@mail.ru taken", e.getMessage());
        verify(studentServiceTestRepository, never()).save(any());
    }

    @Test
    void canDeleteStudent() {
        when(studentServiceTestRepository.existsById(5L)).thenReturn(true);

        studentServiceTest.deleteStudent(5L);

        verify(studentServiceTestRepository).deleteById(5L);
    }

    @Test
    void willThrowWhenDeleteStudentNotFound() {
        when(studentServiceTestRepository.existsById(1000000L)).thenReturn(false);

        StudentNotFoundException e = assertThrows(
                StudentNotFoundException.class,
                () -> studentServiceTest.deleteStudent(1000000L)
        );

        assertEquals("Student with id 1000000 does not exists", e.getMessage());
        verify(studentServiceTestRepository, never()).deleteById(any());
    }
}
