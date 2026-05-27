#!/usr/bin/env bash
mvn clean package -DskipTests
java -jar part-a-same-jvm/target/part-a.jar