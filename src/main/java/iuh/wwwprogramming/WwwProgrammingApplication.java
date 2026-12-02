package iuh.wwwprogramming;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class WwwProgrammingApplication {

    public static void main(String[] args) {
        SpringApplication.run(WwwProgrammingApplication.class, args);
    }
}
