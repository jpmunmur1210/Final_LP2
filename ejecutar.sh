#!/bin/sh
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name '*.java') && java -cp out predios.Main predios.csv
