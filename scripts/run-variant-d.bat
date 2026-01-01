@echo off
REM Script to run Variant D (Spring Data REST)

cd variant-d
call mvn clean package
java -Xms2g -Xmx4g -XX:+UseG1GC -XX:MaxGCPauseMillis=200 -jar target\variant-d-1.0.0.jar

