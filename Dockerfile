# Tomcat 9 on Java 17 (Temurin)
FROM tomcat:9.0-jdk17-temurin

# optional: remove default apps (docs, examples, ROOT page)
RUN rm -rf /usr/local/tomcat/webapps/*

# copy your WAR into Tomcat. 
# If you want the app at "/" use ROOT.war; if you prefer "/ctue", rename to ctue.war.
COPY ctue.war /usr/local/tomcat/webapps/ROOT.war

# Tomcat listens on 8080
EXPOSE 8080

# start tomcat in foreground
CMD ["catalina.sh", "run"]
