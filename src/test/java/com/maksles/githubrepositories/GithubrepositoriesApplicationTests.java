package com.maksles.githubrepositories;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// sprawdza, czy cały kontekst Springa się uruchamia
// baza w pamięci, żeby test nie ruszał pliku ./data (i nie kolidował z uruchomioną aplikacją)
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:testdb")
class GithubrepositoriesApplicationTests {

    @Test
    void contextLoads() {
    }
}