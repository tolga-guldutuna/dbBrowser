#!/usr/bin/env sh
# Compiles the app and tests the database code. Needs JDK 11 or newer, Maven and a throwaway MySQL 8.0 server.
# Set TEST_DB_URL and TEST_DB_PASSWORD first. The JavaFX window itself is not opened.
set -eu
cd "$(dirname "$0")/.."
out=build/test
mkdir -p "$out/lib" "$out/classes"
for artifact in junit:junit:4.12 org.hamcrest:hamcrest-core:1.3 \
  org.openjfx:javafx-base:17.0.13:jar:linux org.openjfx:javafx-graphics:17.0.13:jar:linux \
  org.openjfx:javafx-controls:17.0.13:jar:linux org.openjfx:javafx-fxml:17.0.13:jar:linux; do
  mvn -B -ntp -q dependency:copy -Dartifact="$artifact" -DoutputDirectory="$PWD/$out/lib"
done
classpath="$out/lib/*:externals/mysql-connector-java-5.1.48.jar"
javac -nowarn -encoding UTF-8 -cp "$classpath" -d "$out/classes" $(find src test -name '*.java')
java -cp "$out/classes:$classpath" org.junit.runner.JUnitCore models.ModelTest
