#!/usr/bin/env bash
mvn clean package -DskipTests
java -cp part-b-separate-jvm/target/part-b.jar com.assessment.PlayerServer &
sleep 1
java -cp part-b-separate-jvm/target/part-b.jar com.assessment.PlayerClient