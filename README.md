# App Check Service

Test Spring Boot app (Java 17).  
Port **8484**.

**Run:**

```bash
mvn clean compile test
mvn spring-boot:run
```

Or run the JAR: 
```bash
java -jar target/app-check-service-1.0.0-SNAPSHOT.jar
```

To trigger error cases for log verification:  
```bash
./scripts/trigger-error.sh
./scripts/trigger-error.sh [1...8|all]
```
