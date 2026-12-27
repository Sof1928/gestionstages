# syntax=docker/dockerfile:1

# Étape 1 : compilation avec le JDK. Les tests se lancent avant, avec ./mvnw clean verify.
FROM eclipse-temurin:21-jdk AS compilation
WORKDIR /projet
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
# Les dépendances ne sont téléchargées de nouveau que si le pom.xml change.
RUN --mount=type=cache,target=/root/.m2 sh mvnw -B -q dependency:go-offline
COPY src/ src/
RUN --mount=type=cache,target=/root/.m2 sh mvnw -B -q package -DskipTests
RUN java -Djarmode=tools -jar target/gestionstages-*.jar extract --layers --launcher --destination couches

# Étape 2 : exécution avec le seul JRE, sans Maven, sans code source et sans droits d'administration.
FROM eclipse-temurin:21-jre-alpine
WORKDIR /application
RUN addgroup -S spring && adduser -S spring -G spring
COPY --from=compilation /projet/couches/dependencies/ ./
COPY --from=compilation /projet/couches/spring-boot-loader/ ./
COPY --from=compilation /projet/couches/snapshot-dependencies/ ./
COPY --from=compilation /projet/couches/application/ ./
USER spring
EXPOSE 8080
HEALTHCHECK --interval=10s --timeout=3s --start-period=60s --retries=6 \
	CMD wget -q -O /dev/null http://127.0.0.1:8080/connexion || exit 1
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "org.springframework.boot.loader.launch.JarLauncher"]
