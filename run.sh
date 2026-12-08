#!/bin/bash
export PGPORT=42049
java -cp src/bin:lib/pg73jdbc3.jar EmbeddedSQL Project $PGPORT $USER