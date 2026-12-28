# Imagen para publicar el portal (Railway u otro hosting con Docker).
# 1) Compila con Maven  2) Corre solo con Java (sin herramientas de compilación) y sin permisos de administrador.
FROM eclipse-temurin:21-jdk AS compilar
WORKDIR /app
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -q -B dependency:go-offline
COPY src src
RUN ./mvnw -q -B -DskipTests package && cp target/*.jar portal.jar

FROM eclipse-temurin:21-jre
RUN groupadd --system nidal && useradd --system --gid nidal --home /app nidal
WORKDIR /app
COPY --from=compilar /app/portal.jar portal.jar
COPY arrancar.sh /app/arrancar.sh
RUN chmod 755 /app/arrancar.sh
ENV SPRING_PROFILES_ACTIVE=prod \
    APP_DATOS_DIR=/datos \
    JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -Duser.timezone=America/Bogota"
EXPOSE 8080
ENTRYPOINT ["/app/arrancar.sh"]
