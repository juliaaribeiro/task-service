# Imagem de runtime do task-service.
# O .jar é gerado na etapa "Build" do pipeline (mvn package) e apenas copiado aqui,
# evitando compilar o projeto duas vezes.
# Para rodar localmente:  mvn package && docker build -t task-service .
FROM eclipse-temurin:21-jre-alpine

ARG APP_VERSION=dev
ENV APP_VERSION=${APP_VERSION} \
    JAVA_OPTS="-XX:MaxRAMPercentage=75"

# Usuário sem privilégios (boa prática de segurança em containers)
# (UID numérico porque o Kubernetes usa runAsNonRoot e precisa verificar o UID)
RUN addgroup -S -g 1001 app && adduser -S -u 1001 -G app app
WORKDIR /app
COPY target/task-service.jar app.jar
USER 1001

EXPOSE 8080
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
