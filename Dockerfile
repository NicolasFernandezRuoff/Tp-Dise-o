# -- Etapa 1: BUILD -- #
# Usamos Java 17 en todos los módulos
FROM maven:3.8.5-openjdk-17 AS builder

# Variable para definir el nombre del modulo
ARG MODULE_NAME
ARG SENTRY_AUTH_TOKEN
ARG SENTRY_ORG
ARG SENTRY_PROJECT


# Aca es donde se va a guardar el archivo /agregador junto al target y el .jar
WORKDIR /app

#  Copiamos el POM PADRE
COPY pom.xml .

# Borramos todos los modulos hijos ya que todavía no los estamos testando
# sed es un comando de linux que borra las lineas que le pases entre ''
RUN sed -i '/<modules>/,/<\/modules>/d' pom.xml

RUN mvn install -N -DskipTests

# Copiamos el pom propio del servicio
COPY ${MODULE_NAME}/pom.xml ./${MODULE_NAME}/pom.xml

# Descargamos las dependencias
RUN mvn dependency:go-offline -B
# estos son
# Copiamos el código del servicio
COPY ${MODULE_NAME}/src ./${MODULE_NAME}/src

RUN sed -i '/<goal>uploadSourceBundle<\/goal>/d' ${MODULE_NAME}/pom.xml
# Compilamos el codigo
#RUN mvn clean package -pl ${MODULE_NAME} -am -DskipTests

RUN mvn clean package -f ${MODULE_NAME}/pom.xml -DskipTests \
    -Dsentry.auth.token=${SENTRY_AUTH_TOKEN} \
    -Dsentry.org=${SENTRY_ORG} \
    -Dsentry.project=${SENTRY_PROJECT} \
    -Dsentry.skip=false \
    spring-boot:repackage

# -- Etapa 2 -- #
FROM eclipse-temurin:17-jre-alpine

ARG MODULE_NAME
WORKDIR /app

# Copiamos el .jar que esta en el target del servicio
COPY --from=builder /app/${MODULE_NAME}/target/*.jar app.jar

COPY ${MODULE_NAME}/script_final.sql /app/script_final.sql

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
