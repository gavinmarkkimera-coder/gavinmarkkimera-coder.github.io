FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
COPY PartyServer.java .
RUN javac PartyServer.java
CMD ["java", "PartyServer"]
