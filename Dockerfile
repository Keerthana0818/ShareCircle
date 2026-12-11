# Multi-stage Dockerfile for ShareCircle (Apache Tomcat 10.1 + JDK 17)
FROM tomcat:10.1-jdk17 AS builder

WORKDIR /app
COPY src /app/src

RUN mkdir -p /app/stage/WEB-INF/classes \
    && cp -r /app/src/main/webapp/. /app/stage/ \
    && cp -r /app/src/main/resources/. /app/stage/WEB-INF/classes/ \
    && find /app/src/main/java -name "*.java" > /app/sources.txt \
    && javac --release 17 -encoding UTF-8 \
       -cp "/usr/local/tomcat/lib/*:/app/src/main/webapp/WEB-INF/lib/*" \
       -d /app/stage/WEB-INF/classes @/app/sources.txt \
    && jar -cf /app/ROOT.war -C /app/stage .

FROM tomcat:10.1-jdk17

RUN apt-get update \
    && apt-get install -y --no-install-recommends mariadb-server \
    && rm -rf /var/lib/apt/lists/* \
    && rm -rf /usr/local/tomcat/webapps/*

COPY --from=builder /app/ROOT.war /usr/local/tomcat/webapps/ROOT.war
COPY database /app/database
COPY docker-entrypoint.sh /usr/local/bin/docker-entrypoint.sh
RUN sed -i 's/\r$//' /usr/local/bin/docker-entrypoint.sh \
    && chmod +x /usr/local/bin/docker-entrypoint.sh

EXPOSE 8080

CMD ["/usr/local/bin/docker-entrypoint.sh"]
