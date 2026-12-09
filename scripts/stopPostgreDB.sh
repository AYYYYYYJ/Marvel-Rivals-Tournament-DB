#! /bin/bash
folder=/data/backup/$USER
export PGDATA=$folder/myDB/data
export PGSOCKETS=$folder/myDB/sockets
export PGPORT=42049
pg_ctl -D /data/backup/$USER/myDB/data  -o "-c unix_socket_directories=$PGSOCKETS -p $PGPORT"  stop