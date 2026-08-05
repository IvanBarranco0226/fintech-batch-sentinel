# 1. Usamos una imagen ligera de Java 8 (JRE)
FROM eclipse-temurin:8-jre-alpine

# 2. Definimos nuestra carpeta de trabajo dentro del contenedor
WORKDIR /app

# 3. Copiamos el archivo compilado .jar desde la carpeta target
COPY target/fintech-api-1.0.0-SNAPSHOT.jar app.jar

# 4. Copiamos nuestro archivo de prueba para que la API lo encuentre
COPY transacciones_prueba.csv transacciones_prueba.csv

# 5. Exponemos el puerto 8081
EXPOSE 8081

# 6. El comando que encenderá Spring Boot
ENTRYPOINT ["java", "-jar", "app.jar"]
