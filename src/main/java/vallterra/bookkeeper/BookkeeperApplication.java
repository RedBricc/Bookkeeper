package vallterra.bookkeeper;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class BookkeeperApplication {

    static void main(String[] args) {
        SpringApplication.run(BookkeeperApplication.class, args);
    }

}
