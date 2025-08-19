
---

## 🧩 Arquitetura Híbrida com Microsserviços em Python e Java

A seguir, você encontrará uma versão híbrida da arquitetura em microsserviços, com:

* Um serviço em Python (users)
* Um serviço em Java (orders)
* Comunicação entre eles via HTTP (REST)
* Docker e Docker Compose para orquestração

Essa abordagem simula cenários reais de sistemas distribuídos, nos quais diferentes times usam tecnologias distintas para atender seus contextos específicos.

---

## 🛠 Estrutura do Projeto

```
pyjar/
├── users/                # Serviço em Python (Flask)
│   ├── app.py
│   └── Dockerfile
├── orders/               # Serviço em Java (Spring Boot)
│   ├── src/...
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/resources/application.properties
└── docker-compose.yml
```

---

## 1️⃣ Serviço `users` (Python + Flask)

📁 `users/app.py`

```python
from flask import Flask, jsonify

app = Flask(__name__)

users = [
    {"id": 1, "name": "João"},
    {"id": 2, "name": "Maria"}
]

@app.route("/users")
def get_users():
    return jsonify(users)

if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000)
```

📁 `users/Dockerfile`

```Dockerfile
FROM python:3.10-slim
WORKDIR /app
COPY . .
RUN pip install flask
CMD ["python", "app.py"]
```

---

## 2️⃣ Serviço `orders` (Java + Spring Boot)

📁 `orders/pom.xml`

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
                             http://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>

  <groupId>com.example</groupId>
  <artifactId>orders</artifactId>
  <version>1.0.0</version>
  <packaging>jar</packaging>

  <parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.1.0</version>
    <relativePath/> <!-- lookup parent from repository -->
  </parent>

  <properties>
    <java.version>17</java.version>
  </properties>

  <dependencies>
    <!-- Web (REST API) -->
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-web</artifactId>
    </dependency>

    <!-- JSON -->
    <dependency>
      <groupId>com.fasterxml.jackson.core</groupId>
      <artifactId>jackson-databind</artifactId>
    </dependency>
  </dependencies>

  <build>
    <plugins>
      <!-- Plugin para empacotar como .jar -->
      <plugin>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-maven-plugin</artifactId>
      </plugin>
    </plugins>
  </build>
</project>

```

📁 `orders/src/main/java/com/example/orders/OrdersApplication.java`

```java
package com.example.orders;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class OrdersApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrdersApplication.class, args);
    }
}
```

📁 `orders/src/main/java/com/example/orders/controller/OrderController.java`

```java
package com.example.orders.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import java.util.*;

@RestController
public class OrderController {

    static class Order {
        public int id;
        public int userId;
        public String item;

        public Order(int id, int userId, String item) {
            this.id = id;
            this.userId = userId;
            this.item = item;
        }
    }

    @GetMapping("/orders")
    public List<Map<String, Object>> getOrders() {
        List<Order> orders = Arrays.asList(
                new Order(101, 1, "Livro"),
                new Order(102, 2, "Notebook")
        );

        // 🔗 Comunicação com serviço users (Python)
        RestTemplate restTemplate = new RestTemplate();
        List<Map<String, Object>> users = restTemplate.getForObject("http://users:5000/users", List.class);

        List<Map<String, Object>> enriched = new ArrayList<>();

        for (Order order : orders) {
            users.stream()
                .filter(user -> ((Integer) user.get("id")) == order.userId)
                .findFirst()
                .ifPresent(user -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("order_id", order.id);
                    result.put("user_name", user.get("name"));
                    result.put("item", order.item);
                    enriched.add(result);
                });
        }

        return enriched;
    }
}
```

📁 `orders/src/main/resources/application.properties`

```properties
server.port=5001
server.address=0.0.0.0
```

📁 `orders/Dockerfile`

```Dockerfile
FROM maven:3.9.0-eclipse-temurin-17 AS build
WORKDIR /app
COPY . .
RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
COPY --from=build /app/target/orders-1.0.0.jar app.jar
EXPOSE 5001
ENTRYPOINT ["java", "-jar", "app.jar"]
```

---

## 3️⃣ Orquestração com Docker Compose

📁 `docker-compose.yml`

```yaml
services:
  users:
    build: ./users
    ports:
      - "5000:5000"

  orders:
    build: ./orders
    ports:
      - "5001:5001"
    depends_on:
      - users
```

---

## ▶️ Como Executar

Pré-requisitos:

* Docker e Docker Compose instalados

Passos:

```bash
git clone <repo>
cd <repo>
docker compose up -d --build
```

Testar no navegador:

* [http://localhost:5000/users](http://localhost:5000/users) → serviço Python
* [http://localhost:5001/orders](http://localhost:5001/orders) → serviço Java consumindo Python

## 🛑 Finalizando os Containers

Para parar os serviços e remover os containers:

```bash
docker compose down -v
```
---

## 🧠 Comentários sobre a Arquitetura

* Cada serviço usa uma linguagem diferente, garantindo independência tecnológica.
* Comunicação via HTTP entre serviços promove baixo acoplamento.
* Containers garantem isolamento de dependências e ciclos de vida.
* Ideal para equipes distribuídas com autonomia sobre seus serviços.

---

## 🤔 Quando usar uma arquitetura híbrida com múltiplas linguagens?

✅ Use quando:

* Os times são especialistas em tecnologias diferentes.
* Você quer aproveitar o melhor de cada ecossistema.
* Precisa integrar sistemas legados com novos serviços.
* A escalabilidade organizacional é prioridade.

🚫 Evite quando:

* O time é pequeno ou inexperiente.
* A complexidade de integração e operação supera os benefícios.
* Uma única linguagem pode resolver bem o problema.

---

📌 **Extensões possíveis**:

* Adicionar mensageria com RabbitMQ ou Kafka para comunicação assíncrona entre os serviços.

---
