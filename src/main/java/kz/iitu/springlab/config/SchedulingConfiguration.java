package kz.iitu.springlab.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Lab 13, task 3. The scheduler's thread is sched-1 (spring.task.scheduling.thread-name-prefix). */
@Configuration
@EnableScheduling
public class SchedulingConfiguration {
}
