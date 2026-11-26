package com.example.demo;

import com.example.demo.core.StudentRepository;
import com.example.demo.core.StudentService;
import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.StudentNotFoundException;
import com.example.demo.model.Gender;
import com.example.demo.model.Student;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

@DataJpaTest
@Import({StudentService.class})
public class StudentServiceTest {

    @Autowired
    private StudentRepository studentServiceTestRepository;

    @Autowired
    private StudentService studentServiceTest;

    @Test
    void canGetAllStudents() {
        Student student = new Student("Ivan", "ivan@mail.ru", Gender.MALE);
        studentServiceTestRepository.save(student);

        List<Student> result = studentServiceTest.getAllStudents();

        assertEquals(1, result.size());
        assertEquals("ivan@mail.ru", result.get(0).getEmail());
    }

    @Test
    void canGetStudent() {
        Student student = new Student("Ivan2", "ivan2@mail.ru", Gender.MALE);
        Student saved = studentServiceTestRepository.save(student);

        Optional<Student> result = studentServiceTest.getStudent(saved.getId());

        assertTrue(result.isPresent());
        assertEquals("ivan2@mail.ru", result.get().getEmail());
    }

    @Test
    void canAddStudent() {
        Student student = new Student("Ivan3", "ivan3@mail.ru", Gender.MALE);

        studentServiceTest.addStudent(student);
        assertTrue(studentServiceTestRepository.selectExistsEmail("ivan3@mail.ru"));
    }

    @Test
    void willThrowWhenEmailIsTaken() {
        Student student = new Student("Ivan4", "ivan4@mail.ru", Gender.MALE);
        Student studentDuplicate = new Student("Ivan5", "ivan4@mail.ru", Gender.MALE);

        studentServiceTestRepository.save(student);

        BadRequestException e = assertThrows(
                BadRequestException.class,
                () -> studentServiceTest.addStudent(studentDuplicate)
        );

        assertEquals("Email ivan4@mail.ru taken", e.getMessage());
    }

    @Test
    void canDeleteStudent() {
        Student student = new Student("Ivan6", "ivan6@mail.ru", Gender.MALE);
        Student saved = studentServiceTestRepository.save(student);

        studentServiceTest.deleteStudent(saved.getId());

        assertFalse(studentServiceTestRepository.existsById(saved.getId()));
    }

    @Test
    void willThrowWhenDeleteStudentNotFound() {
        StudentNotFoundException e = assertThrows(
                StudentNotFoundException.class,
                () -> studentServiceTest.deleteStudent(100000L)
        );

        assertEquals("Student with id 100000 does not exists", e.getMessage());
    }
}
