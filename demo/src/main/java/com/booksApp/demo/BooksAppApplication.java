package com.booksApp.demo;

import com.principal.Principal;
import com.repository.IAutorRepository;
import com.repository.ILibrosRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication(scanBasePackages = {
    "com.booksApp.demo",
    "com.repository",
    "com.principal",
    "com.model",
    "com.booksApp.service"})

@EnableJpaRepositories(basePackages = "com.repository")
@EntityScan("com.model") 
@EnableTransactionManagement 
public class BooksAppApplication implements CommandLineRunner {
    @Autowired
    private ILibrosRepository librosRepository;
    private IAutorRepository autorRepository;

    public static void main(String[] args) {
        SpringApplication.run(BooksAppApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        Principal principal = new Principal(librosRepository, autorRepository);

        principal.muestraElMenu();
    }
}
