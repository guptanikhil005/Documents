# 20 Advanced Spring Boot Interview Questions and Answers

1. Q: Explain the concept of method injection in Spring and when you might use it instead of constructor or setter injection.
   A: Method injection is a less common form of dependency injection where Spring injects dependencies directly into a method rather than through constructors or setters. It's useful when you need to inject a new instance of a dependency each time a method is called, or when dealing with abstract methods that can't be instantiated. It's implemented using the @Lookup annotation:

   ```java
   public abstract class CommandManager {
       @Lookup
       protected abstract Command createCommand();
   
       public void process() {
           Command command = createCommand();
           command.execute();
       }
   }
   ```

   This is particularly useful when dealing with prototype-scoped beans in a singleton context.

2. Q: How can you implement custom auto-configuration in Spring Boot?
   A: To create custom auto-configuration:
   1. Create a configuration class with appropriate @Conditional annotations.
   2. Create a file named `spring.factories` in the `META-INF` directory.
   3. In `spring.factories`, add your configuration class:

   ```
   org.springframework.boot.autoconfigure.EnableAutoConfiguration=\
   com.example.MyAutoConfiguration
   ```

   Your auto-configuration will now be picked up by Spring Boot's auto-configuration mechanism.

3. Q: Describe the process of creating a custom Spring Boot starter.
   A: To create a custom starter:
   1. Create a new Maven project with naming convention `*-spring-boot-starter`.
   2. Add necessary dependencies and auto-configurations.
   3. Create a configuration class with beans you want to auto-configure.
   4. Create `spring.factories` file to register your auto-configuration.
   5. Optionally, create `additional-spring-configuration-metadata.json` for IDE support.
   6. Package and distribute your starter.

   This allows other developers to easily integrate your functionality by just including your starter as a dependency.

4. Q: How does Spring Boot's auto-configuration handle conditions and ordering?
   A: Spring Boot uses various @Conditional annotations to determine if a configuration should be applied:

   - @ConditionalOnClass: Applies if a class is present
   - @ConditionalOnMissingBean: Applies if a bean is not already configured
   - @ConditionalOnProperty: Applies based on the presence or value of a Spring Environment property
   - @AutoConfigureAfter/@AutoConfigureBefore: Controls ordering of auto-configuration classes

   The @Order annotation or Ordered interface can also be used to fine-tune the order of configuration application.

5. Q: Explain the concept of Spring Boot's relaxed binding and how it works.
   A: Relaxed binding in Spring Boot allows properties in configuration files to be bound to beans flexibly. It supports various formats:

   - Kebab case: `my-property-name`
   - Standard camel case: `myPropertyName`
   - Uppercase with underscores: `MY_PROPERTY_NAME`

   This allows for more flexible property naming in different configuration scenarios (system properties, YAML files, environment variables, etc.) while still binding correctly to Java beans.

6. Q: How can you implement dynamic bean registration in Spring Boot?
   A: Dynamic bean registration can be achieved using a BeanDefinitionRegistryPostProcessor:

   ```java
   @Component
   public class DynamicBeanRegistrar implements BeanDefinitionRegistryPostProcessor {
       @Override
       public void postProcessBeanDefinitionRegistry(BeanDefinitionRegistry registry) {
           GenericBeanDefinition beanDefinition = new GenericBeanDefinition();
           beanDefinition.setBeanClass(MyDynamicBean.class);
           registry.registerBeanDefinition("myDynamicBean", beanDefinition);
       }
   
       @Override
       public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
           // Not needed for this example
       }
   }
   ```

   This allows you to programmatically register beans based on runtime conditions or external configurations.

7. Q: Describe the process of implementing a custom PropertySource in Spring Boot.
   A: To implement a custom PropertySource:

   1. Create a class extending PropertySource:

   ```java
   public class MyCustomPropertySource extends PropertySource<String> {
       public MyCustomPropertySource(String name) {
           super(name);
       }
   
       @Override
       public Object getProperty(String propertyName) {
           // Custom logic to retrieve property
       }
   }
   ```

   2. Register your PropertySource:

   ```java
   @Configuration
   public class PropertySourceConfig {
       @Bean
       public static PropertySourcesPlaceholderConfigurer propertySourcesPlaceholderConfigurer() {
           PropertySourcesPlaceholderConfigurer configurer = new PropertySourcesPlaceholderConfigurer();
           configurer.setPropertySources(new MyCustomPropertySource("myCustomSource"));
           return configurer;
       }
   }
   ```

   This allows you to integrate custom property sources, such as databases or external services.

8. Q: How can you implement custom health indicators for complex systems in Spring Boot Actuator?
   A: To implement custom health indicators:

   1. Implement the HealthIndicator interface:

   ```java
   @Component
   public class CustomHealthIndicator implements HealthIndicator {
       @Override
       public Health health() {
           // Perform checks
           if (isHealthy()) {
               return Health.up().withDetail("message", "System is healthy").build();
           }
           return Health.down().withDetail("message", "System is unhealthy").build();
       }
   }
   ```

   2. For more complex scenarios, use CompositeHealthContributor:

   ```java
   @Component
   public class ComplexSystemHealthIndicator implements CompositeHealthContributor {
       private Map<String, HealthContributor> contributors = new HashMap<>();
   
       public ComplexSystemHealthIndicator() {
           contributors.put("database", new DatabaseHealthContributor());
           contributors.put("cache", new CacheHealthContributor());
       }
   
       @Override
       public HealthContributor getContributor(String name) {
           return contributors.get(name);
       }
   
       @Override
       public Iterator<NamedContributor<HealthContributor>> iterator() {
           return contributors.entrySet().stream()
               .map(entry -> NamedContributor.of(entry.getKey(), entry.getValue()))
               .iterator();
       }
   }
   ```

   This allows for detailed health checking of complex, multi-component systems.

9. Q: Explain the process of creating a custom Spring Boot Actuator endpoint.
   A: To create a custom Actuator endpoint:

   1. Create a class and annotate it with @Endpoint:

   ```java
   @Endpoint(id = "custom")
   @Component
   public class CustomEndpoint {
       @ReadOperation
       public String customOperation() {
           return "Custom endpoint response";
       }
   
       @WriteOperation
       public void writeOperation(@Selector String name) {
           // Write operation logic
       }
   }
   ```

   2. Enable in application.properties:

   ```
   management.endpoints.web.exposure.include=custom
   ```

   This creates a new `/actuator/custom` endpoint with both read and write operations.

10. Q: How can you implement custom metrics in Spring Boot Actuator?
    A: Custom metrics can be implemented using the Micrometer API:

    ```java
    @Component
    public class CustomMetrics {
        private final MeterRegistry meterRegistry;
    
        public CustomMetrics(MeterRegistry meterRegistry) {
            this.meterRegistry = meterRegistry;
            // Create a gauge
            Gauge.builder("custom.metric", this, CustomMetrics::calculateValue)
                .description("A custom metric")
                .register(meterRegistry);
        }
    
        private Double calculateValue() {
            // Logic to calculate the metric value
            return 42.0;
        }
    
        public void incrementCounter(String name) {
            // Create or increment a counter
            meterRegistry.counter(name).increment();
        }
    }
    ```

    This allows you to create custom gauges, counters, timers, and other metrics that integrate with Spring Boot Actuator's metrics endpoint.

11. Q: Describe the process of implementing a custom ArgumentResolver in Spring MVC within a Spring Boot application.
    A: To implement a custom ArgumentResolver:

    1. Create a class that implements HandlerMethodArgumentResolver:

    ```java
    public class CustomArgumentResolver implements HandlerMethodArgumentResolver {
        @Override
        public boolean supportsParameter(MethodParameter parameter) {
            return parameter.getParameterType().equals(CustomType.class);
        }
    
        @Override
        public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                      NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
            // Logic to resolve the argument
            return new CustomType();
        }
    }
    ```

    2. Register the resolver in a configuration class:

    ```java
    @Configuration
    public class WebConfig implements WebMvcConfigurer {
        @Override
        public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
            resolvers.add(new CustomArgumentResolver());
        }
    }
    ```

    This allows you to customize how controller method arguments are resolved, enabling more flexible request handling.

12. Q: How can you implement dynamic filtering of JSON responses in a Spring Boot RESTful service?
    A: Dynamic filtering can be implemented using Jackson's @JsonFilter and FilterProvider:

    1. Add @JsonFilter to your model:

    ```java
    @JsonFilter("dynamicFilter")
    public class User {
        private String username;
        private String password;
        // getters and setters
    }
    ```

    2. Implement dynamic filtering in your controller:

    ```java
    @RestController
    public class UserController {
        @GetMapping("/users")
        public MappingJacksonValue getUsers() {
            List<User> users = // ... fetch users
            SimpleBeanPropertyFilter filter = SimpleBeanPropertyFilter
                .filterOutAllExcept("username");
            FilterProvider filters = new SimpleFilterProvider()
                .addFilter("dynamicFilter", filter);
            MappingJacksonValue mapping = new MappingJacksonValue(users);
            mapping.setFilters(filters);
            return mapping;
        }
    }
    ```

    This approach allows you to dynamically control which properties are serialized based on runtime conditions.

13. Q: Explain how to implement method-level caching in Spring Boot using a custom KeyGenerator.
    A: To implement method-level caching with a custom KeyGenerator:

    1. Create a custom KeyGenerator:

    ```java
    public class CustomKeyGenerator implements KeyGenerator {
        @Override
        public Object generate(Object target, Method method, Object... params) {
            return target.getClass().getSimpleName() + "_" +
                   method.getName() + "_" +
                   StringUtils.arrayToDelimitedString(params, "_");
        }
    }
    ```

    2. Configure caching with the custom KeyGenerator:

    ```java
    @Configuration
    @EnableCaching
    public class CacheConfig extends CachingConfigurerSupport {
        @Override
        public KeyGenerator keyGenerator() {
            return new CustomKeyGenerator();
        }
    }
    ```

    3. Use the custom KeyGenerator in your cached methods:

    ```java
    @Service
    public class UserService {
        @Cacheable(cacheNames = "users", keyGenerator = "customKeyGenerator")
        public User getUser(String username) {
            // Method implementation
        }
    }
    ```

    This allows for more flexible and customized cache key generation based on your specific requirements.

14. Q: How can you implement a custom validation annotation in Spring Boot?
    A: To implement a custom validation annotation:

    1. Create the annotation:

    ```java
    @Documented
    @Constraint(validatedBy = CustomValidator.class)
    @Target({ElementType.FIELD})
    @Retention(RetentionPolicy.RUNTIME)
    public @interface CustomValidation {
        String message() default "Invalid value";
        Class<?>[] groups() default {};
        Class<? extends Payload>[] payload() default {};
    }
    ```

    2. Implement the validator:

    ```java
    public class CustomValidator implements ConstraintValidator<CustomValidation, String> {
        @Override
        public void initialize(CustomValidation constraintAnnotation) {}
    
        @Override
        public boolean isValid(String value, ConstraintValidatorContext context) {
            // Custom validation logic
            return value != null && value.startsWith("valid");
        }
    }
    ```

    3. Use the annotation in your model:

    ```java
    public class MyDto {
        @CustomValidation
        private String field;
        // getter and setter
    }
    ```

    This allows you to create domain-specific validations that integrate seamlessly with Spring's validation framework.

15. Q: Describe how to implement a custom Jackson serializer and deserializer in a Spring Boot application.
    A: To implement custom Jackson serializer and deserializer:

    1. Create a custom serializer:

    ```java
    public class CustomSerializer extends JsonSerializer<CustomObject> {
        @Override
        public void serialize(CustomObject value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
            gen.writeStartObject();
            gen.writeStringField("customField", value.getCustomField());
            gen.writeEndObject();
        }
    }
    ```

    2. Create a custom deserializer:

    ```java
    public class CustomDeserializer extends JsonDeserializer<CustomObject> {
        @Override
        public CustomObject deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
            JsonNode node = p.getCodec().readTree(p);
            String customField = node.get("customField").asText();
            return new CustomObject(customField);
        }
    }
    ```

    3. Register the serializer and deserializer:

    ```java
    @Configuration
    public class JacksonConfig {
        @Bean
        public Module customModule() {
            SimpleModule module = new SimpleModule();
            module.addSerializer(CustomObject.class, new CustomSerializer());
            module.addDeserializer(CustomObject.class, new CustomDeserializer());
            return module;
        }
    }
    ```

    This allows for custom JSON serialization and deserialization of complex objects.

16. Q: How can you implement a custom HandlerInterceptor in Spring Boot for logging or modifying requests and responses?
    A: To implement a custom HandlerInterceptor:

    1. Create the interceptor:

    ```java
    public class CustomInterceptor implements HandlerInterceptor {
        @Override
        public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
            // Logic before the request is handled by the controller
            return true;
        }
    
        @Override
        public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) {
            // Logic after the request is handled by the controller, before the view is rendered
        }
    
        @Override
        public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
            // Logic after the complete request has finished
        }
    }
    ```

    2. Register the interceptor:

    ```java
    @Configuration
    public class WebConfig implements WebMvcConfigurer {
        @Override
        public void addInterceptors(InterceptorRegistry registry) {
            registry.addInterceptor(new CustomInterceptor());
        }
    }
    ```

    This allows you to intercept and modify requests and responses globally across your application.

17. Q: Explain how to implement a custom Spring Boot starter that auto-configures a complex library.
    A: To implement a custom starter for a complex library:

    1. Create a new Maven project for your starter.
    2. Add necessary dependencies,