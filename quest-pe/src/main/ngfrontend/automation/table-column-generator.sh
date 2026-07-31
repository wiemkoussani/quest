column=''
tableColumns='tableColumns:TableColumn[]=['

appendToTableColumnList() {
    tableColumns+="$column,"
}

createColumn() {
    local colHeader=$1
    local field=$2
    local uniqueId=$3
    column="new TableColumn('$colHeader','$field','$uniqueId')"
}
getGeneratedTableColumnCode(){
  echo "${tableColumns%,}]"
}