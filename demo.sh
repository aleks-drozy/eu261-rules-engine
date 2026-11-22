#!/bin/sh
cd "$(dirname "$0")"
java tools/JavaCheck.java || exit 3
java src/main/java/rights/Main.java demo "$@"
