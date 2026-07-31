tsOutputFile="output.ts"
htmlOutputFile="output.html"

createOutDirIfNotExist(){
  DIR="out"
  # Check if the directory exists
  if [ ! -d "$DIR" ]; then
    # If the directory does not exist, create it
    mkdir -p "$DIR"
    echo "Directory $DIR created."
  else
    echo "Directory $DIR already exists."
  fi
}
writeTsCode(){
  createOutDirIfNotExist
  {
      echo "$1"
      echo "
      "
      echo "$2"
  } > './out/'"$tsOutputFile"
echo "Configuration has been written to $tsOutputFile"

}

writeHtmlCode(){
  createOutDirIfNotExist
  {
      echo "$1"
  } > './out/'"$htmlOutputFile"
  echo "sTable call has been written to $htmlOutputFile"
}