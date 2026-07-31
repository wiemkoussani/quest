cd src/main/ngfrontend/ngerp-v2
export NODE_OPTIONS=--max_old_space_size=8192
update=false
build=false
lib=false

env=""

while getopts "b:ua" FLAG; do
  case "$FLAG" in
        b)  build=true
	    env=${OPTARG};;
        u)  update=true;;
		a)  lib=true;;

  esac
done

if [ "$lib" = true ] ; then
	echo "===================="
	echo "Adding libraries"
	echo "===================="

	npm run-script add-libraries
	echo "===================="
	echo "Adding libraries has finished"
	echo "===================="
fi
if [ "$update" = true ] ; then
	echo "===================="
	echo "Running npm install"
	echo "===================="
		npm install
	echo "===================="
	echo "npm install done"
	echo "===================="
fi
if [ "$build" = true ] ; then
	echo "===================="
	echo "Running build script"
	echo "===================="
	export NODE_ENV=$env
	npm run-script build
	echo "===================="
	echo "Build script has finished"
	echo "===================="
fi

ng serve
