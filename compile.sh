#!/bin/bash
mkdir -p src/bin
javac -cp .:lib/pg73jdbc3.jar -d src/bin src/EmbeddedSQL.java
echo "Compiled src/EmbeddedSQL.java -> src/bin/EmbeddedSQL.class"