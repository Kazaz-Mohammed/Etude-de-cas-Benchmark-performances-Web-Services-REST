#!/bin/bash
# Script to run Variant C (Spring Boot @RestController)

cd variant-c
mvn clean package
java -Xms2g -Xmx4g -XX:+UseG1GC -XX:MaxGCPauseMillis=200 \
     -jar target/variant-c-1.0.0.jar

