# 50 Spring Boot Interview Questions and Answers (Mid-Level)

1. Q: What is Spring Boot, and how does it differ from the core Spring Framework?
   A: Spring Boot is a project built on top of the Spring Framework. It simplifies the setup and development of Spring applications by providing auto-configuration, standalone applications, and opinionated defaults. Unlike core Spring, which requires more manual configuration, Spring Boot aims to get you up and running as quickly as possible.

2. Q: What are the key features of Spring Boot?
   A: Key features include:
   - Auto-configuration
   - Standalone applications
   - Opinionated defaults
   - Embedded server support
   - Production-ready features (actuator)
   - No XML configuration required

3. Q: Explain the concept of auto-configuration in Spring Boot.
   A: Auto-configuration in Spring Boot automatically configures your application based on the dependencies you have added to the project. It reduces the need for manual configuration, making it easier to set up and run applications quickly.

4. Q: What is the purpose of the @SpringBootApplication annotation?
   A: @SpringBootApplication is a convenience annotation that combines three annotations:
   - @Configuration: Tags the class as a source of bean definitions
   - @EnableAutoConfiguration: Tells Spring Boot to start adding beans based on classpath settings
   - @ComponentScan: Tells Spring to look for other components, configurations, and services in the current package

5. Q: How can you exclude auto-configuration classes in Spring Boot?
   A: You can exclude auto-configuration classes using the exclude attribute of @EnableAutoConfiguration or @SpringBootApplication annotations:
   ```java
   @SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
   ```

6. Q: What is the purpose of the Spring Boot Actuator?
   A: Spring Boot Actuator provides production-ready features for Spring Boot applications, such as health checks, metrics, and monitoring. It helps you monitor and manage your application in production.

7. Q: How can you change the default port of a Spring Boot application?
   A: You can change the default port in the application.properties file:
   ```
   server.port=8081
   ```
   Alternatively, you can set it programmatically or use command-line arguments.

8. Q: What is the difference between an embedded container and a WAR file deployment?
   A: An embedded container packages the server (like Tomcat) within the application JAR, making it self-contained and easy to run. A WAR file deployment requires an external server to deploy the application.

9. Q: How do you configure database settings in Spring Boot?
   A: Database settings can be configured in the application.properties or application.yml file:
   ```
   spring.datasource.url=jdbc:mysql://localhost:3306/mydb
   spring.datasource.username=user
   spring.datasource.password=password
   ```

10. Q: What is Spring Boot DevTools?
    A: Spring Boot DevTools is a set of tools that can make the development experience more pleasant. It includes features like automatic restart, live reload, and remote development.

11. Q: How can you use profiles in Spring Boot?
    A: Profiles in Spring Boot allow you to segregate parts of your application configuration and make it available only in certain environments. You can activate profiles using the `spring.profiles.active` property or programmatically.

12. Q: What is the purpose of the @RestController annotation?
    A: @RestController is a convenience annotation that combines @Controller and @ResponseBody. It's used to create RESTful web services and indicates that the class is a controller where every method returns a domain object instead of a view.

13. Q: How do you handle exceptions globally in a Spring Boot application?
    A: You can use the @ControllerAdvice annotation along with @ExceptionHandler to handle exceptions globally:
    ```java
    @ControllerAdvice
    public class GlobalExceptionHandler {
        @ExceptionHandler(Exception.class)
        public ResponseEntity<String> handleException(Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    ```

14. Q: What is Spring Boot Starter? Give some examples.
    A: Spring Boot Starters are a set of convenient dependency descriptors that you can include in your application. Examples include:
    - spring-boot-starter-web
    - spring-boot-starter-data-jpa
    - spring-boot-starter-security

15. Q: How can you secure a Spring Boot application?
    A: You can secure a Spring Boot application using Spring Security. Add the spring-boot-starter-security dependency and configure security settings in a class annotated with @Configuration and @EnableWebSecurity.

16. Q: What is the purpose of the application.properties file?
    A: The application.properties file is used to configure various settings for a Spring Boot application, such as server port, database connections, logging levels, and custom properties.

17. Q: How do you configure logging in Spring Boot?
    A: Spring Boot uses LogBack as the default logging framework. You can configure logging in the application.properties file:
    ```
    logging.level.root=WARN
    logging.level.org.springframework.web=DEBUG
    logging.file=myapp.log
    ```

18. Q: What is the difference between @Controller and @RestController?
    A: @Controller is used for traditional Spring MVC controllers that return views. @RestController combines @Controller and @ResponseBody, making it suitable for RESTful web services that return data directly.

19. Q: How can you use YAML instead of properties files in Spring Boot?
    A: Spring Boot supports both .properties and .yml file formats. You can simply create an application.yml file instead of application.properties. YAML allows for more human-readable and hierarchical configuration.

20. Q: What is the purpose of the @ConfigurationProperties annotation?
    A: @ConfigurationProperties allows you to bind external configurations (from properties files) to a Java bean. It's useful for grouping related properties and their mapping to objects.

21. Q: How do you implement pagination in Spring Boot?
    A: Spring Data provides the Pageable interface for pagination. You can use it in your repository methods:
    ```java
    Page<User> findAll(Pageable pageable);
    ```
    Then, in your controller:
    ```java
    public Page<User> getUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }
    ```

22. Q: What is the difference between @RequestParam and @PathVariable?
    A: @RequestParam is used to extract query parameters from the URL, while @PathVariable is used to extract values from the URI path.

23. Q: How can you schedule tasks in Spring Boot?
    A: You can use the @Scheduled annotation on methods to schedule tasks. Enable scheduling with @EnableScheduling on a configuration class:
    ```java
    @EnableScheduling
    @Configuration
    public class SchedulerConfig {
        @Scheduled(fixedRate = 5000)
        public void scheduleTask() {
            // Task logic
        }
    }
    ```

24. Q: What is the purpose of the CommandLineRunner interface?
    A: CommandLineRunner is an interface used to execute code after the Spring Boot application has fully started. It's useful for running specific code on application startup.

25. Q: How do you implement custom validations in Spring Boot?
    A: You can create custom validations by defining a custom annotation and implementing the ConstraintValidator interface. Then use the @Valid annotation on the object to be validated.

26. Q: What is the difference between @Component, @Service, and @Repository annotations?
    A: While all three are used for auto-detection of beans:
    - @Component is a generic stereotype for any Spring-managed component
    - @Service indicates that the class holds business logic
    - @Repository indicates that the class deals with data access (usually for DAOs)

27. Q: How can you consume a RESTful web service in Spring Boot?
    A: You can use RestTemplate or WebClient to consume RESTful services:
    ```java
    @Autowired
    private RestTemplate restTemplate;

    public User getUser(Long id) {
        return restTemplate.getForObject("http://example.com/users/" + id, User.class);
    }
    ```

28. Q: What is the purpose of the @Transactional annotation?
    A: @Transactional is used to specify that a method should be executed within a transaction. It ensures that all operations within the method are committed as a single unit or rolled back if an exception occurs.

29. Q: How do you implement caching in Spring Boot?
    A: Spring Boot provides caching support through the @EnableCaching annotation and various caching annotations like @Cacheable, @CachePut, and @CacheEvict.

30. Q: What is the purpose of the @Conditional annotation?
    A: @Conditional is used to conditionally create beans based on certain conditions. It allows for more flexible configuration based on the presence of classes, beans, or properties.

31. Q: How can you implement method-level security in Spring Boot?
    A: You can use annotations like @PreAuthorize, @PostAuthorize, @Secured, or @RolesAllowed for method-level security. Enable method security with @EnableGlobalMethodSecurity.

32. Q: What is the difference between constructor injection and setter injection?
    A: Constructor injection ensures that a bean is created with all its dependencies, making it immutable. Setter injection allows for optional dependencies and can be used to avoid circular dependencies.

33. Q: How do you handle CORS in Spring Boot?
    A: You can handle CORS in Spring Boot by using the @CrossOrigin annotation on controllers or by configuring CORS globally:
    ```java
    @Configuration
    public class WebConfig implements WebMvcConfigurer {
        @Override
        public void addCorsMappings(CorsRegistry registry) {
            registry.addMapping("/**").allowedOrigins("http://example.com");
        }
    }
    ```

34. Q: What is the purpose of the @ControllerAdvice annotation?
    A: @ControllerAdvice is used to define global exception handlers, bind global model attributes, or apply global @InitBinder configurations to all controllers.

35. Q: How can you implement file upload functionality in Spring Boot?
    A: You can use the MultipartFile interface in your controller method:
    ```java
    @PostMapping("/upload")
    public String handleFileUpload(@RequestParam("file") MultipartFile file) {
        // File handling logic
    }
    ```

36. Q: What is the difference between @RequestMapping and @GetMapping, @PostMapping, etc.?
    A: @RequestMapping is a general-purpose request handling annotation, while @GetMapping, @PostMapping, etc., are specialized shortcuts for @RequestMapping with a specific HTTP method.

37. Q: How do you implement custom health indicators in Spring Boot Actuator?
    A: You can create a custom health indicator by implementing the HealthIndicator interface:
    ```java
    @Component
    public class CustomHealthIndicator implements HealthIndicator {
        @Override
        public Health health() {
            // Health check logic
        }
    }
    ```

38. Q: What is the purpose of the @Lazy annotation?
    A: @Lazy is used to indicate that a bean should be initialized only when it's first requested, rather than at application startup. It can help improve startup time for large applications.

39. Q: How can you configure multiple data sources in Spring Boot?
    A: You can configure multiple data sources by creating separate @Configuration classes for each data source, each with its own DataSource, EntityManagerFactory, and TransactionManager beans.

40. Q: What is the purpose of the @Profile annotation?
    A: @Profile is used to indicate that a component is eligible for registration when one or more specified profiles are active. It allows for environment-specific bean creation and configuration.

41. Q: How do you implement asynchronous methods in Spring Boot?
    A: You can use the @Async annotation on methods and enable async processing with @EnableAsync:
    ```java
    @EnableAsync
    @Configuration
    public class AsyncConfig {}

    @Service
    public class AsyncService {
        @Async
        public CompletableFuture<String> asyncMethod() {
            // Async logic
        }
    }
    ```

42. Q: What is the purpose of the @ResponseStatus annotation?
    A: @ResponseStatus is used to specify the desired HTTP status code for the response. It can be used on exception classes or controller methods.

43. Q: How can you customize the embedded server in Spring Boot?
    A: You can customize the embedded server by creating a WebServerFactoryCustomizer bean:
    ```java
    @Bean
    public WebServerFactoryCustomizer<TomcatServletWebServerFactory> customizer() {
        return (factory) -> factory.addConnectorCustomizers(
            (connector) -> connector.setMaxPostSize(10000000));
    }
    ```

44. Q: What is the purpose of the @EnableConfigurationProperties annotation?
    A: @EnableConfigurationProperties is used to enable support for @ConfigurationProperties annotated beans. It allows you to use configuration properties classes in your application.

45. Q: How do you implement custom serialization/deserialization in Spring Boot?
    A: You can implement custom serialization/deserialization by creating custom JsonSerializer and JsonDeserializer classes and registering them with Jackson:
    ```java
    @JsonComponent
    public class CustomSerializer extends JsonSerializer<YourClass> {
        @Override
        public void serialize(YourClass value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
            // Custom serialization logic
        }
    }
    ```

46. Q: What is the purpose of the @ConditionalOnMissingBean annotation?
    A: @ConditionalOnMissingBean is used to conditionally create a bean only if a bean of the specified type doesn't already exist in the application context.

47. Q: How can you implement rate limiting in a Spring Boot application?
    A: You can implement rate limiting using libraries like Bucket4j or by creating a custom interceptor that tracks and limits requests based on client identifiers.

48. Q: What is the purpose of the @EnableJpaAuditing annotation?
    A: @EnableJpaAuditing is used to enable JPA Auditing in Spring Data JPA applications. It allows you to automatically populate fields like createdDate and lastModifiedDate.

49. Q: How do you implement WebSocket support in Spring Boot?
    A: You can implement WebSocket support by using the @EnableWebSocket annotation and implementing the WebSocketHandler interface:
    ```java
    @Configuration
    @EnableWebSocket
    public class WebSocketConfig implements WebSocketConfigurer {
        @Override
        public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
            registry.addHandler(new MyWebSocketHandler(), "/websocket");
        }
    }
    ```

50. Q: What is the purpose of the @ConfigurationPropertiesScan annotation?
    A: @ConfigurationPropertiesScan is used to scan for @ConfigurationProperties classes in a specified package. It's an alternative to using @EnableConfigurationProperties for each @ConfigurationProperties class.


======================================================================

Here is a **clear and detailed explanation of the Spring Boot lifecycle**, covering initialization, context creation, and shutdown phases:

---

### 🚀 **1. Application Startup**

When you run a Spring Boot application (using `SpringApplication.run()`), below sequence happens:

✅ **a. `SpringApplication` Initialization**

* Determines if it's a web application (Servlet-based or Reactive).
* Sets up default configurations.
* Loads **ApplicationContextInitializer** beans if present.

✅ **b. Listeners Setup**

* Loads **ApplicationListeners** to handle events like starting, environment prepared, context loaded, etc.

✅ **c. Banner Display**

* Displays the Spring Boot banner (`spring.banner`).

✅ **d. **Environment Preparation**

* Loads properties from `application.properties`, environment variables, command-line args.
* Creates a **ConfigurableEnvironment**.

✅ **e. Context Creation**

* Creates **ApplicationContext** (e.g., AnnotationConfigServletWebServerApplicationContext for web apps).
* Registers **BeanFactoryPostProcessors** and **BeanPostProcessors**.

✅ **f. Bean Definition Loading**

* Scans for `@Component`, `@Service`, `@Repository`, `@Controller`, `@RestController` annotated classes.
* Loads bean definitions.

✅ **g. Auto-configuration**

* Executes **@EnableAutoConfiguration** to configure beans based on classpath (e.g. DataSourceAutoConfiguration, WebMvcAutoConfiguration).

✅ **h. Context Refresh**

* Invokes `context.refresh()`:

  * Instantiates singleton beans.
  * Triggers **postConstruct** methods.
  * Executes `afterPropertiesSet()` if beans implement **InitializingBean**.
  * Runs **CommandLineRunner** and **ApplicationRunner** beans.

✅ **i. Application Ready**

* Publishes **ApplicationReadyEvent**.
* Application is now ready to accept requests.

---

### 🔄 **2. During Application Runtime**

* Handles requests (in web apps) or processes tasks (in batch/CLI apps).
* Beans can listen to events or process jobs based on business logic.

---

### 🛑 **3. Application Shutdown**

When the application is terminated (via `Ctrl+C` or shutdown signal):

✅ **a. Publishes Shutdown Events**

* **ContextClosedEvent** is published.

✅ **b. Bean Destruction**

* Calls `@PreDestroy` methods.
* Invokes `destroy()` on beans implementing **DisposableBean**.

✅ **c. Closes ApplicationContext**

* Releases resources, closes thread pools, connections, etc.

---

### 📝 **Summary Flow**

```
SpringApplication.run()
   ↓
Prepare Environment
   ↓
Create ApplicationContext
   ↓
Load Bean Definitions
   ↓
Refresh Context (instantiate beans)
   ↓
Run ApplicationRunners/CommandLineRunners
   ↓
Application Ready
   ↓
Runtime
   ↓
Shutdown Hook → ContextClosedEvent → Destroy Beans → Exit
```

---

### 💡 **Key Lifecycle Interfaces & Annotations**

| Interface / Annotation                    | Purpose                                                    |
| ----------------------------------------- | ---------------------------------------------------------- |
| **InitializingBean.afterPropertiesSet()** | Invoked after bean properties set                          |
| **DisposableBean.destroy()**              | Invoked during bean destruction                            |
| **@PostConstruct**                        | Method runs after bean initialization                      |
| **@PreDestroy**                           | Method runs before bean destruction                        |
| **CommandLineRunner**                     | Runs code after context initialization                     |
| **ApplicationRunner**                     | Similar to CommandLineRunner but with ApplicationArguments |

---

Here’s how you can **explain the Spring Boot lifecycle in a concise and interview-friendly way** — clear, structured, and impressive 👇

---

### 🎯 **Short Version (for quick interview answer — 1 minute)**

> The Spring Boot lifecycle starts when we call `SpringApplication.run()`.
> First, it prepares the **environment** by loading configurations from properties and environment variables.
> Then it creates and initializes the **ApplicationContext**, where all beans are scanned, created, and dependencies injected.
> After that, it triggers **auto-configuration**, sets up embedded servers (like Tomcat), and publishes lifecycle events such as `ApplicationStartedEvent` and `ApplicationReadyEvent`.
> Once the context is fully refreshed, beans implementing `CommandLineRunner` or `ApplicationRunner` run.
> Finally, when the application shuts down, Spring triggers a **graceful shutdown**, calling `@PreDestroy` or `DisposableBean.destroy()` methods to clean up resources.

---

### 🧠 **Medium Version (if interviewer asks “can you explain step-by-step?” — 2–3 minutes)**

> The Spring Boot lifecycle goes through several key phases:
>
> 1. **Initialization** – When we call `SpringApplication.run()`, Spring sets up the environment, application arguments, and listeners.
> 2. **Environment Preparation** – Loads `application.properties`, environment variables, and command-line arguments into the environment.
> 3. **Context Creation** – A suitable `ApplicationContext` (like `AnnotationConfigServletWebServerApplicationContext`) is created.
> 4. **Bean Definition Loading** – It scans packages for `@Component`, `@Service`, `@Repository`, etc., and registers them.
> 5. **Auto-Configuration** – Applies configurations automatically using classes under `META-INF/spring.factories`.
> 6. **Context Refresh** – Instantiates all singleton beans, runs `@PostConstruct`, `afterPropertiesSet()`, and initializes the embedded web server.
> 7. **Application Ready** – Publishes `ApplicationReadyEvent` and runs any `CommandLineRunner` or `ApplicationRunner`.
> 8. **Shutdown** – When the application stops, it triggers `ContextClosedEvent` and calls `@PreDestroy` or `DisposableBean.destroy()` to clean up.

---

### 🧩 **Key Interfaces / Annotations to Mention**

| Phase                   | Hook / Interface                                                         | Purpose                   |
| ----------------------- | ------------------------------------------------------------------------ | ------------------------- |
| After bean creation     | `@PostConstruct`, `InitializingBean.afterPropertiesSet()`                | Post-initialization logic |
| Before bean destruction | `@PreDestroy`, `DisposableBean.destroy()`                                | Cleanup logic             |
| After context ready     | `CommandLineRunner`, `ApplicationRunner`                                 | Startup logic             |
| Events                  | `ApplicationStartedEvent`, `ApplicationReadyEvent`, `ContextClosedEvent` | Lifecycle event hooks     |

---

### 💬 Example Summary Answer

> In short, the Spring Boot lifecycle involves environment setup, context creation, bean initialization, auto-configuration, running startup logic, and graceful shutdown.
> Spring provides multiple hooks like `@PostConstruct`, `CommandLineRunner`, and `@PreDestroy` to tap into these stages.

---
Excellent 👌 — below are **two core Spring Boot topics explained deeply but clearly for interviews**:

✅ **1️⃣ Spring AOP (Aspect-Oriented Programming)**
✅ **2️⃣ Spring Security (Architecture + Example)**

Each includes **concept**, **key annotations**, and **detailed example code**.

---

## 🧩 **1. Spring AOP (Aspect-Oriented Programming)**

### 🎯 **Concept**

Spring AOP is used to **separate cross-cutting concerns** (code common across modules like logging, auditing, transactions, security) from business logic.

Instead of repeating such code everywhere, we define it once in an **Aspect**.

---

### ⚙️ **Key Terms**

| Term          | Description                                                                          |
| ------------- | ------------------------------------------------------------------------------------ |
| **Aspect**    | Class that contains cross-cutting logic.                                             |
| **Advice**    | Action taken by the aspect (method to run before/after main logic).                  |
| **JoinPoint** | A point during execution (like a method call).                                       |
| **Pointcut**  | Expression defining which methods are intercepted.                                   |
| **Weaving**   | Process of linking aspect code with target objects. (done at runtime in Spring AOP). |

---

### 🧠 **Types of Advice**

| Annotation        | When It Runs                             |
| ----------------- | ---------------------------------------- |
| `@Before`         | Before method execution                  |
| `@After`          | After method execution (always)          |
| `@AfterReturning` | After successful return                  |
| `@AfterThrowing`  | On exception                             |
| `@Around`         | Before and after (can control execution) |

---

### 💻 **Example**

#### 📁 **1. Business Service**

```java
package com.example.service;

import org.springframework.stereotype.Service;

@Service
public class PaymentService {
    public void processPayment(String user, double amount) {
        System.out.println("Processing payment of ₹" + amount + " for " + user);
        if (amount > 10000) {
            throw new RuntimeException("Amount too large!");
        }
    }
}
```

---

#### 📁 **2. Aspect Class**

```java
package com.example.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    @Before("execution(* com.example.service.*.*(..))")
    public void logBefore(JoinPoint joinPoint) {
        System.out.println("[Before] Method called: " + joinPoint.getSignature().getName());
    }

    @AfterReturning(pointcut = "execution(* com.example.service.*.*(..))", returning = "result")
    public void logAfterReturn(JoinPoint joinPoint, Object result) {
        System.out.println("[AfterReturning] Method " + joinPoint.getSignature().getName() + " completed successfully");
    }

    @AfterThrowing(pointcut = "execution(* com.example.service.*.*(..))", throwing = "ex")
    public void logException(JoinPoint joinPoint, Exception ex) {
        System.out.println("[AfterThrowing] Exception in method: " + joinPoint.getSignature().getName() + " - " + ex.getMessage());
    }

    @After("execution(* com.example.service.*.*(..))")
    public void logAfter(JoinPoint joinPoint) {
        System.out.println("[After] Method finished: " + joinPoint.getSignature().getName());
    }
}
```

---

#### 📁 **3. Run Application**

```java
@SpringBootApplication
@EnableAspectJAutoProxy
public class AopDemoApplication {
    public static void main(String[] args) {
        var context = SpringApplication.run(AopDemoApplication.class, args);
        var service = context.getBean(PaymentService.class);
        service.processPayment("Nikhil", 5000);
    }
}
```

---

#### 🧾 **Output**

```
[Before] Method called: processPayment
Processing payment of ₹5000.0 for Nikhil
[AfterReturning] Method processPayment completed successfully
[After] Method finished: processPayment
```

✅ If exception occurs, `@AfterThrowing` runs instead of `@AfterReturning`.

---

### 💡 **Where AOP is Commonly Used**

* Logging / Auditing
* Transaction management
* Performance monitoring
* Security checks

---

## 🔐 **2. Spring Security (Detailed Explanation)**

### 🎯 **Concept**

Spring Security is a **powerful and customizable security framework** for authentication (who you are) and authorization (what you can access).

It adds a **filter chain** in front of every request — intercepting and validating before reaching controllers.

---

### ⚙️ **Core Components**

| Component                 | Description                                                               |
| ------------------------- | ------------------------------------------------------------------------- |
| **Authentication**        | Verifies identity (username/password, token, etc.)                        |
| **Authorization**         | Grants or denies access based on roles                                    |
| **SecurityFilterChain**   | Filters that check requests (replaces older WebSecurityConfigurerAdapter) |
| **UserDetailsService**    | Loads user info from DB or in-memory                                      |
| **PasswordEncoder**       | Hashes passwords (like BCrypt)                                            |
| **AuthenticationManager** | Coordinates authentication process                                        |

---

### 💻 **Example: Basic Authentication**

#### 📁 **1. Security Config**

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            .authorizeHttpRequests()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/user/**").hasAnyRole("USER", "ADMIN")
                .anyRequest().authenticated()
            .and()
            .httpBasic(); // Enables Basic Auth
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails user = User.withUsername("user")
                .password(passwordEncoder().encode("password"))
                .roles("USER")
                .build();
        UserDetails admin = User.withUsername("admin")
                .password(passwordEncoder().encode("admin123"))
                .roles("ADMIN")
                .build();
        return new InMemoryUserDetailsManager(user, admin);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

---

#### 📁 **2. Controller**

```java
@RestController
public class HelloController {

    @GetMapping("/user/hello")
    public String userHello() {
        return "Hello User!";
    }

    @GetMapping("/admin/hello")
    public String adminHello() {
        return "Hello Admin!";
    }
}
```

---

#### 📁 **3. Run and Test**

* URL: `http://localhost:8080/user/hello` → login as `user/password`
* URL: `http://localhost:8080/admin/hello` → login as `admin/admin123`

🧠 Access Control:

* `/user/**` → accessible to USER & ADMIN
* `/admin/**` → only ADMIN

---

### 🔄 **Authentication Flow**

1. Request hits Spring Security filter chain.
2. Credentials extracted from header or token.
3. AuthenticationManager calls UserDetailsService.
4. PasswordEncoder verifies password.
5. If valid → Authentication object created, stored in SecurityContext.
6. Controller executes if authorized.

---

### 💡 **Spring Security Integration Options**

* **JWT (JSON Web Token)** for stateless authentication.
* **OAuth2 / SSO** for third-party login.
* **Method-level security:**

  ```java
  @PreAuthorize("hasRole('ADMIN')")
  public void deleteUser() { ... }
  ```

---

### ⚙️ **Common Annotations**

| Annotation              | Purpose                                               |
| ----------------------- | ----------------------------------------------------- |
| `@EnableWebSecurity`    | Enables web security                                  |
| `@EnableMethodSecurity` | Enables method-level annotations like `@PreAuthorize` |
| `@PreAuthorize()`       | Role/permission check before execution                |
| `@Secured()`            | Similar to `@PreAuthorize`, simpler form              |

---
============================================


Perfect 👍 — here are the **Top 10 most asked Spring Boot interview questions** (2024–2025 relevant) with **short, clear answers** — ideal for a technical round or quick prep sheet 👇

---

### 🧩 **1. What is Spring Boot and why is it used?**

> Spring Boot simplifies Spring application setup by providing **auto-configuration**, **embedded servers (Tomcat/Jetty)**, and **starter dependencies** to eliminate boilerplate XML configuration.

---

### ⚙️ **2. Explain the Spring Boot application lifecycle.**

> Starts with `SpringApplication.run()` → prepares environment → creates `ApplicationContext` → scans and loads beans → applies auto-configuration → runs `CommandLineRunner` → ready for requests → on shutdown calls `@PreDestroy`/`DisposableBean`.

---

### 🧱 **3. What is the default scope of a Spring Bean?**

> **Singleton** — only one instance per Spring container.
> Other scopes: `prototype`, `request`, `session`, `application`, `websocket`.

---

### 🌱 **4. How to make a bean or class profile-based?**

> Use `@Profile("dev")` or `@Profile("prod")` annotation.
> Activate profile via:

```
spring.profiles.active=dev
```

---

### 🔁 **5. What is Spring Retry and how does it work?**

> Automatically re-executes failed methods.
> Use `@EnableRetry` + `@Retryable` + `@Recover`.
> Example:

```java
@Retryable(maxAttempts = 3, backoff = @Backoff(delay = 2000))
public void callApi() { ... }

@Recover
public void recover(Exception e) { ... }
```

---

### 🎯 **6. What is AOP in Spring Boot and why is it used?**

> **Aspect-Oriented Programming** helps separate cross-cutting concerns like logging, security, or audit.
> Main annotations:

* `@Aspect`
* `@Before`, `@After`, `@Around`
  Example:

```java
@Aspect
@Component
public class LoggingAspect {
  @Before("execution(* com.example.service.*.*(..))")
  public void logBefore() { ... }
}
```

---

### 🔐 **7. How does Spring Security work internally?**

> Spring Security uses a **filter chain** that intercepts HTTP requests before controllers.
> It authenticates users (via UserDetailsService, JWT, or OAuth2) and authorizes access using roles/authorities.

---

### 📊 **8. What is Spring Boot Actuator?**

> A monitoring tool providing built-in endpoints for health, metrics, and info.
> Common endpoints:

* `/actuator/health`
* `/actuator/metrics`
* `/actuator/info`
  Enable:

```
management.endpoints.web.exposure.include=*
```

---

### ⚡ **9. What is Auto-Configuration in Spring Boot?**

> It automatically configures beans based on classpath dependencies (e.g., if `spring-boot-starter-data-jpa` is present, configures `EntityManagerFactory` automatically).
> Driven by `@EnableAutoConfiguration` and `META-INF/spring.factories`.

---

### 🚀 **10. How do you handle application startup and shutdown events?**

> Use:

* **Startup:** `CommandLineRunner`, `ApplicationRunner`, `ApplicationReadyEvent`
* **Shutdown:** `@PreDestroy`, `DisposableBean`, `ContextClosedEvent`

Example:

```java
@Component
public class StartupTask implements CommandLineRunner {
  public void run(String... args) { System.out.println("App started!"); }
}

@PreDestroy
public void onExit() { System.out.println("Cleaning up..."); }
```

---

### 🧠 **Bonus Tips for Interview**

* Mention **Spring Boot starters** (like `spring-boot-starter-web`, `spring-boot-starter-data-jpa`).
* Know difference between **Spring vs Spring Boot** (Boot adds auto-config, embedded server, no XML).
* Mention **actuator + Prometheus** integration if asked about monitoring.
* Be ready to explain **dependency injection types**: constructor (recommended), setter, field.

---
==========================================




