#!/bin/sh
# Minimal Gradle wrapper launcher: runs the wrapper jar in gradle/wrapper/.
DIR=$(cd "$(dirname "$0")" && pwd)
if [ -n "$JAVA_HOME" ]; then JAVA="$JAVA_HOME/bin/java"; else JAVA=java; fi
exec "$JAVA" $JAVA_OPTS -classpath "$DIR/gradle/wrapper/gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain "$@"
