FROM eclipse-temurin:21-jdk-alpine

WORKDIR /app

# Copy source, libraries, and resources
COPY src ./src
COPY lib ./lib
COPY resources ./resources

# Compile Java sources and bundle resources into bin/
RUN mkdir -p bin \
    && cp -r resources/* bin/ \
    && find src -name "*.java" > sources.txt \
    && javac -encoding UTF-8 -cp "lib/*" -d bin @sources.txt \
    && rm -f sources.txt

# Render / Railway / Koyeb inject PORT; defaults to 8080
ENV PORT=8080
EXPOSE 8080

CMD ["java", "-cp", "bin:lib/*", "com.medcare.web.WebServer"]
