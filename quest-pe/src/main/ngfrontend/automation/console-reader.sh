source table-column-generator.sh

dtoList='dtoList'
defaultRowNumberPerPage=20
rowNumberPerPage=$defaultRowNumberPerPage

columnNumberReader(){
  while true; do
      read -p "$1" colnumber
      # Check if the input is empty
      if [ -z "$colnumber" ]; then
          continue
      fi
      # Check if the input is a number
      if ! [[ "$colnumber" =~ ^[0-9]+$ ]]; then
          continue
      fi
      # If the input is a valid number
      break
  done
  echo "$colnumber"
}

trueOrFalseReader(){
  while true; do
      read -p "$1" includePagination
      includePagination=${includePagination:-$default}
      if [[ "$includePagination" == "true" || "$includePagination" == "false" ]]; then
        break
      fi
  done
  echo $includePagination
}

rowNumberPerPageReader(){

while true; do
    read -p "Row number per page [default: $defaultRowNumberPerPage]: " userRowNumberPerPage
    # If user input is empty, set it to default value
    if [ -z "$userRowNumberPerPage" ]; then
        rowNumberPerPage=$defaultRowNumberPerPage
        break
    fi

    # Check if the input is a number
    if ! [[ "$userRowNumberPerPage" =~ ^[0-9]+$ ]]; then
        echo "Please enter a valid number."
        continue
    fi

    # Check if the input is within the range 1-100
    if (( userRowNumberPerPage >= 1 && userRowNumberPerPage <= 100 )); then
        rowNumberPerPage=$userRowNumberPerPage
        break
    else
        echo "Please enter a number between 1 and 100."
    fi
done

}

dtoListReader(){
  while true; do
      read -p " $emptyLine Enter dto list variable $dtoListMessage : " dtoList
      # Check if the input is empty
      if [ -z "$dtoList" ]; then
          echo "DTO list variable cannot be empty. Please enter a non-empty value."
          continue
      fi
      break
  done
}
readHeaderPropertiesForEveryColumn(){
  for ((i=1; i<=colNumber; i++))
  do
      read -p " $emptyLine Enter the column header for column $i : $header"  colHeader
      read -p " $emptyLine Enter the DTO field for column $i : $dtoField" field
      read -p " $emptyLine Enter the unique ID for column $i : $columnId" uniqueId

      createColumn "$colHeader" "$field" "$uniqueId"
      appendToTableColumnList
  done
}
