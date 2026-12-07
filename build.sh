#!/bin/sh
# Builds SchedulingSimulator.jar from the src folder.
# Needs a JDK (javac and jar must be on the PATH).
set -e
cd "$(dirname "$0")"
rm -rf out
mkdir out
javac -encoding UTF-8 -d out $(find src -name "*.java")
jar cfe SchedulingSimulator.jar scheduler.Main -C out .
echo "Built SchedulingSimulator.jar - run it with: java -jar SchedulingSimulator.jar"
