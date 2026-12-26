FROM eclipse-temurin:27-jdk-ubi10-minimal@sha256:0f5729a1966851de08fcef8980609ecba2532d5cebff2d3bcceb84f9e423686d AS tools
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

FROM eclipse-temurin:27-jre-ubi10-minimal@sha256:e583369ac197ef6e5b4fff1fcfa10e16745892e087cdb8ee6329a0df529e5c03
WORKDIR /app
COPY --from=build --chmod=0444 /anthill.jar .
USER 10001:10001
EXPOSE 3000
ENTRYPOINT ["java", "-jar", "anthill.jar"]
