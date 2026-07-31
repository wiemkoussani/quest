#!/bin/bash
source console-messages-initializer.sh
source console-reader.sh
source html-generator.sh
source ts-generator.sh
source code-writer.sh

#read inputs from developer to create stable component
colNumber=$(columnNumberReader "$colNumberMessage")
readHeaderPropertiesForEveryColumn

visibilityModification=$(trueOrFalseReader "$visibilityMessage")

includeSort=$(trueOrFalseReader "$sortMessage")

isSearchEnabled=$(trueOrFalseReader "$searchMessage")

includePagination=$(trueOrFalseReader "$paginationMessage")
if [ "$includePagination" = "true" ]; then
  rowNumberPerPageReader
fi


dtoListReader

#generate stable code
generatedTableColumnsCode=$(getGeneratedTableColumnCode)
generatedTsCode=$(getTsCodeToGenerate ${visibilityModification} ${includePagination} ${rowNumberPerPage} ${includeSort} ${isSearchEnabled})
generatedHtmlCode=$(getHtmlCodeToGenerate ${dtoList})


#write generated code in files
writeTsCode   "$generatedTableColumnsCode" "$generatedTsCode"
writeHtmlCode "$generatedHtmlCode"
