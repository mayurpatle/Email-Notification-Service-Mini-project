package com.example.userservice;



import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class UserServiceApplication {

    /**
     * The main entry point.
     * Logic flow: JVM calls main() -> SpringApplication.run() boots the
     * embedded Tomcat, scans @Component/@Service/@Controller classes, builds
     * the ApplicationContext, and the service is now live on port 8081.
     */
    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }
}
