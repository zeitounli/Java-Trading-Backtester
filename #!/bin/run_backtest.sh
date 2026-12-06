#!/bin/bash
# Compile the Java code
javac Main.java

# Run the backtest (sending '1' to select the backtest option, then '2' to exit)
printf "1\n2\n" | java Main
