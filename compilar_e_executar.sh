#!/bin/sh
# Compila e executa o PetCare sem precisar do NetBeans (requer JDK 17 ou superior).
# Coloque o driver mysql-connector-j-*.jar na pasta lib/ antes de executar.
cd "$(dirname "$0")"
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java") && java -cp "out:lib/*" petcare.Main
