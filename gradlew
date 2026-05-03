#!/bin/sh
# Minimal gradlew shim: uses system `gradle` if available, otherwise instructs user to install Gradle
if command -v gradle >/dev/null 2>&1; then
  exec gradle "$@"
else
  echo "Gradle wrapper not found and system 'gradle' is not installed."
  echo "Please install Gradle or run 'gradle wrapper' on a machine with Gradle to generate the wrapper files."
  exit 1
fi
