# Multi-stage build: the image is built from source so anyone can reproduce it with `docker build .`
FROM eclipse-temurin:21-jdk AS build
WORKDIR /src
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline
COPY src src
RUN ./mvnw -B -q package -DskipTests && cp target/nook-*.jar /src/nook.jar

FROM eclipse-temurin:21-jre
ARG REVISION=unknown
ARG VERSION=dev
LABEL org.opencontainers.image.title="nook" \
      org.opencontainers.image.revision="${REVISION}" \
      org.opencontainers.image.version="${VERSION}"
RUN groupadd --system nook && useradd --system --gid nook nook
WORKDIR /app
COPY --from=build /src/nook.jar /app/nook.jar
ENV NOOK_REVISION=${REVISION} NOOK_VERSION=${VERSION}
USER nook
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/nook.jar"]
