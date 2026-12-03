package kz.iitu.springlab.security;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

/** Lab 10, task 3.2: @PreAuthorize on service methods. The rule travels with the method. */
@Configuration
@EnableMethodSecurity
public class MethodSecurityConfiguration {
}
