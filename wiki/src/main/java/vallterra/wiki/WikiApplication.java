package vallterra.wiki;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"vallterra.wiki", "vallterra.bookkeeper.backend"})
public class WikiApplication {

    static void main(String[] args) {
        SpringApplication.run(WikiApplication.class, args);
    }

}
