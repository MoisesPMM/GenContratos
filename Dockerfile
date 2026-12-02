FROM node:24-alpine AS frontend
WORKDIR /app
COPY frontend/package*.json ./
RUN npm ci
COPY frontend/ ./
RUN npm test && npm run build -- --base-href /api/v1/

FROM maven:3.9.11-eclipse-temurin-25 AS backend
WORKDIR /app
COPY backend/pom.xml ./
COPY backend/src ./src
COPY --from=frontend /app/dist/contratos/browser/ ./src/main/resources/static/
RUN mvn -B package

FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
RUN addgroup -S contracts && adduser -S contracts -G contracts
COPY --from=backend --chown=contracts:contracts /app/target/ContratosBackend-0.0.1-SNAPSHOT.jar app.jar
USER contracts
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
