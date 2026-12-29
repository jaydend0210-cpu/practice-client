#!/bin/sh
cd "$(dirname "$0")" && sh gradlew build && echo "Your mod is build/libs/practiceclient-1.0.0.jar"
