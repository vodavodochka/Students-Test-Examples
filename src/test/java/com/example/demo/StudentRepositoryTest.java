package com.example.demo;

import com.example.demo.core.StudentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
public class StudentRepositoryTest {
    @Autowired
    private StudentRepository testRepository;

    @Test
    void checkIfStudentDoesNotExist() {
        String email = "exampleTest@mail.ru";

        Boolean exists = testRepository.selectExistsEmail(email);

        assertFalse(exists);
    }

}
