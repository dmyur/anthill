FROM eclipse-temurin:25-jdk-resolute@sha256:0b7981c0306dc94e3ecb33daa687a2c0f6f9b8f47b099c0b5f808e2cd84ebbd2 AS tools
ADD --checksum=sha256:42e0e1cae75a84e04413e6734fea8da540de3b3e3b64d7ee36c77c92f6af3420 \
    https://repo.maven.apache.org/maven2/org/virtuslab/scala-cli/cliBootstrapped/1.20.0/cliBootstrapped-1.20.0.jar /opt/scala-cli.jar
RUN chmod 644 /opt/scala-cli.jar
ENV COURSIER_REPOSITORIES=https://repo.maven.apache.org/maven2
WORKDIR /app
ENTRYPOINT ["java", "-jar", "/opt/scala-cli.jar"]

FROM tools AS build
COPY project.scala .
COPY src/main/ src/main/
RUN --mount=type=cache,target=/root/.cache \
    --mount=type=secret,id=java_options,env=JAVA_TOOL_OPTIONS \
    --mount=type=secret,id=truststore \
    java -jar /opt/scala-cli.jar --power package . --server=false \
    --assembly --preamble=false -o /anthill.jar

FROM eclipse-temurin:25-jre-resolute@sha256:1e7c7628a7039379d9c207e91f9532e13cfae43482c2f5c82b6efc901a0d853f
WORKDIR /app
COPY --from=build --chmod=0444 /anthill.jar .
USER 10001:10001
EXPOSE 3000
ENTRYPOINT ["java", "-jar", "anthill.jar"]
