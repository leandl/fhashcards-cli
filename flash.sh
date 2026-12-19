#!/usr/bin/env bash
mvn -q compile exec:java -Dexec.args="$*"