package kz.iitu.springlab.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/** Lab 13, task 2. The executor is Spring Boot's own, sized by spring.task.execution.* (threads async-N). */
@Configuration
@EnableAsync
public class AsyncConfiguration {
}
