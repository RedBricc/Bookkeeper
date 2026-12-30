package vallterra.wiki;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.core.Ordered;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@EnableCaching(order = Ordered.HIGHEST_PRECEDENCE)
@SpringBootApplication(scanBasePackages = {"vallterra.wiki", "vallterra.bookkeeper.backend"})
public class WikiApplication {

    static void main(String[] args) {
        SpringApplication.run(WikiApplication.class, args);
    }

}
