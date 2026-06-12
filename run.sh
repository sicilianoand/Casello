#!/bin/bash
# Casello - Launcher
DIR="$(cd "$(dirname "$0")" && pwd)"
java -cp "$DIR/out" casello.Casello
