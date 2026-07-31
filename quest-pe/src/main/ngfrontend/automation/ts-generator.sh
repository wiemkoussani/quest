getTsCodeToGenerate(){
  echo "sTableConfig: STableConfig = {
      includeVisibilityModification: $1,
      includePagination: $2,
      rowNumberPerPage: $3,
      includeSort: $4,
      isSearchEnabled: $5
  }"
}