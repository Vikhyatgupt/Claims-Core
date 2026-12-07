
# ==========================================
# STAGE 1: BUILD REACT FRONTEND
# ==========================================
FROM node:22-alpine AS frontend-build

WORKDIR /frontend

# Copy package files first for Docker caching
COPY frontend/frontend/package*.json ./

# Install frontend dependencies
RUN npm ci

# Copy frontend source code
COPY frontend/frontend/ ./

# Build React application
RUN npm run build


# ==========================================
# STAGE 2: BUILD SPRING BOOT BACKEND
# ==========================================
FROM eclipse-temurin:21-jdk AS backend-build

WORKDIR /app/backend/backend

# Copy Maven wrapper and project configuration
COPY backend/backend/.mvn .mvn
COPY backend/backend/mvnw ./mvnw
COPY backend/backend/pom.xml ./pom.xml

# Set Maven wrapper permissions
RUN sed -i 's/\r$//' mvnw \
    && chmod +x mvnw

# Download Maven dependencies
RUN ./mvnw -B -q dependency:go-offline

# Copy backend source code
COPY backend/backend/src ./src

# Copy React production build into Spring Boot static resources
RUN mkdir -p src/main/resources/static

COPY --from=frontend-build /frontend/dist/ \
    ./src/main/resources/static/

# Package Spring Boot application
RUN ./mvnw -B -DskipTests package


# ==========================================
# STAGE 3: RUN COMPLETE APPLICATION
# ==========================================
FROM eclipse-temurin:21-jre

WORKDIR /app

# Copy packaged Spring Boot JAR
COPY --from=backend-build /app/backend/backend/target/*.jar ./app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
