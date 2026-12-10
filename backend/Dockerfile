# Etapa 1: compila el backend con Maven y genera el .jar. Las pruebas corren en Jenkins, por eso aquí se omiten.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
# Descarga las dependencias antes de copiar el código para aprovechar la caché de Docker.
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B package -DskipTests

# Etapa 2: imagen final solo con Java (JRE) y el .jar.
FROM eclipse-temurin:21-jre
WORKDIR /app
# El proceso corre con un usuario sin privilegios, no como root.
RUN useradd --system --uid 10001 sunkan
COPY --from=build /app/target/sunkan-backend-*.jar /app/app.jar
USER sunkan
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
