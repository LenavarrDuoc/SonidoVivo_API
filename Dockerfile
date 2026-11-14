# ==========================================
# STAGE 1: Builder
# ==========================================
FROM maven:3.9.6-eclipse-temurin-21-alpine AS builder
WORKDIR /app

# Copiamos el POM padre y los fuentes de todos los módulos
COPY pom.xml .
COPY settings.xml .
COPY ms-usuarios/ ms-usuarios/
COPY ms-productos/ ms-productos/
COPY ms-carrito/ ms-carrito/
COPY ms-ventas/ ms-ventas/
COPY ms-auth/ ms-auth/

# Argumento para saber qué módulo estamos construyendo
ARG MODULE_NAME

#COMENTAR UNA OPCIÓN O LA OTRA:
# A) Compilamos SOLO el módulo específico y sus dependencias locales (-am)
#RUN mvn clean package -pl ${MODULE_NAME} -am -DskipTests

# B) Compilamos SOLO el módulo específico compartiendo la caché de Maven y limitando hilos
RUN --mount=type=cache,target=/root/.m2 \
    mvn clean package -s settings.xml -pl ${MODULE_NAME} -am -DskipTests \
    -Dmaven.artifact.threads=1 \
    -Dmaven.wagon.http.retryHandler.count=3
# ==========================================
# STAGE 2: Runner (Imagen final súper ligera)
# ==========================================
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

ARG MODULE_NAME

# Copiamos el JAR compilado desde el stage anterior
# Usamos un wildcard por si la versión cambia en el pom
COPY --from=builder /app/${MODULE_NAME}/target/*.jar app.jar

# Estandarizamos internamente todos los contenedores al puerto 8080
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]