#!/bin/bash
# Script to run Variant A (Jersey + Hibernate)

cd variant-a
mvn clean package
java -Xms2g -Xmx4g -XX:+UseG1GC -XX:MaxGCPauseMillis=200 \
     -jar target/variant-a-1.0.0.war

