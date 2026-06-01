FROM node:20-bookworm-slim AS frontend-build
WORKDIR /app/frontend

COPY frontend/package*.json ./
RUN npm ci

COPY frontend/ ./
RUN npm run build

FROM maven:3.9.9-eclipse-temurin-8 AS backend-build
WORKDIR /app

COPY backend/pom.xml backend/pom.xml
COPY backend/src backend/src

RUN rm -rf backend/src/main/resources/static/*
COPY --from=frontend-build /app/frontend/dist/. backend/src/main/resources/static/
RUN mvn -f backend/pom.xml -DskipTests package

FROM eclipse-temurin:8-jre-jammy
WORKDIR /app

COPY --from=backend-build /app/backend/target/forestry-backend-0.0.1-SNAPSHOT.jar /app/app.jar
COPY scripts/render-start.sh /app/render-start.sh

RUN chmod +x /app/render-start.sh

ENV PORT=10000
EXPOSE 10000

CMD ["/app/render-start.sh"]
