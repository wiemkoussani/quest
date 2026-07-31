#!/bin/bash

# ./quest-build.sh <client-name>

client=$1

#build erp
cd ./src/main/ngfrontend/ngerp-v2
export NODE_ENV=$client &&
export NODE_OPTIONS=--max_old_space_size=8192 && 
npm run-script build &&

#build investor portal
cd ../investor-portal
export NODE_ENV=$client &&
export NODE_OPTIONS=--max_old_space_size=8192 && 
npm run-script build &&

#build jar
cd ../../../../
mvn clean &&
mvn install -Dserver.test.skip=true;



