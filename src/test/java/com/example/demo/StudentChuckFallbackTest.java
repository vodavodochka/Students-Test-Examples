package com.example.demo;

import com.example.demo.core.StudentRepository;
import com.example.demo.model.Student;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.List;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class StudentChuckFallbackTest {

    private static final String JOKE_PATH = "/jokes/random";

    @RegisterExtension
    static WireMockExtension chuck = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add("chuck.url", () -> chuck.baseUrl() + JOKE_PATH);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    @BeforeEach
    void cleanUp() {
        studentRepository.deleteAll();
    }

    @Test
    void savesStudentWithDefaultJokeWhenChuckReturns500() throws Exception {
        chuck.stubFor(get(urlPathEqualTo(JOKE_PATH))
                .willReturn(aResponse().withStatus(500)));

        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Ivan", "email": "ivan@mail.ru", "gender": "MALE"}
                                """))
                .andExpect(status().isOk());

        List<Student> students = studentRepository.findAll();
        assertEquals(1, students.size());
        assertEquals("Случайная шутка", students.get(0).getJoke());

        chuck.verify(1, getRequestedFor(urlPathEqualTo(JOKE_PATH)));
    }

    @Test
    void savesStudentWithJokeFromChuckWhenServiceWorks() throws Exception {
        chuck.stubFor(get(urlPathEqualTo(JOKE_PATH))
                .willReturn(okJson("""
                        {"value": "Chuck Norris counted to infinity. Twice."}
                        """)));

        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                             {"name": "Petr", "email": "petr@mail.ru", "gender": "MALE"}
                             """))
                .andExpect(status().isOk());

        List<Student> students = studentRepository.findAll();
        assertEquals(1, students.size());
        assertEquals("Chuck Norris counted to infinity. Twice.", students.get(0).getJoke());
    }
}
