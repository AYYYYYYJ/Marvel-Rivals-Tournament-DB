#! /bin/bash
export PGDATA=/data/backup/$USER/myDB/data
export PGPORT=36945
echo "creating db named ... Project"
# createuser -h localhost -p $PGPORT --createdb "iaqui006"
createdb -h localhost -p $PGPORT "Project"
pg_ctl status