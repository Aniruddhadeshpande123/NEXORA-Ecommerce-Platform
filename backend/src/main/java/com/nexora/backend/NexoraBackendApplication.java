// "package" = the folder this class lives in. Every other class of our app is
// in a sub-package of com.nexora.backend, which matters (see below).
package com.nexora.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * The starting point of the whole backend.
 *
 * @SpringBootApplication combines three annotations:
 *   1. @Configuration         - this class may define Spring settings.
 *   2. @EnableAutoConfiguration - Spring Boot looks at our dependencies and
 *      configures things automatically (e.g. it sees MySQL + JPA, so it sets
 *      up a database connection pool and Hibernate for us).
 *   3. @ComponentScan          - Spring searches THIS package and all its
 *      sub-packages for classes marked @RestController, @Service,
 *      @Repository, @Component... and creates objects ("beans") from them.
 *      That is why all our classes must be inside com.nexora.backend.
 */
@SpringBootApplication
public class NexoraBackendApplication {

    // main() is where every Java program starts.
    public static void main(String[] args) {
        // Starts Spring: creates all beans, connects to MySQL and
        // starts the Tomcat web server on port 8080.
        SpringApplication.run(NexoraBackendApplication.class, args);
    }
}
