FROM node:24-alpine AS angular
WORKDIR /app
COPY frontend/package*.json ./
RUN npm ci
COPY frontend/ ./
RUN npm test && npm run build

FROM maven:3.9.11-eclipse-temurin-25 AS maven
WORKDIR /app
COPY backend/pom.xml ./
COPY backend/src ./src
RUN mvn -B package

FROM eclipse-temurin:25-jre-alpine AS backend
WORKDIR /app
RUN mkdir -p /gencontratos/files/logs && addgroup -S contracts && adduser -S contracts -G contracts && chown contracts:contracts /gencontratos/files/logs
COPY --from=maven --chown=contracts:contracts /app/target/ContratosBackend-0.0.1-SNAPSHOT.jar app.jar
USER contracts
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

FROM nginx:alpine AS frontend
COPY frontend/nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=angular /app/dist/contratos/browser/ /usr/share/nginx/html/
