getHtmlCodeToGenerate(){
  echo "
<s-table [tableColumns]=\"tableColumns\"
           [sTableConfig]=\"sTableConfig\"
           [elements]=\"$1\">
</s-table>
"

}