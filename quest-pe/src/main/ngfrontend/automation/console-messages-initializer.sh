default=true
header='
********************************************
          First Name is the header of column 1
          Last Name  is the header of column 2

          ------------------------------
          |  First Name   |  Last Name  |
          ------------------------------
          |  Bilel       | Feki         |
          -------------------------------
          |  Achref      | Trabelsi     |
          -------------------------------
          |  Soufien     | thabet       |
          -------------------------------



********************************************

'
emptyLine='
'
dtoField='
********************************************
        firstName is a dtoField
        lastName is a dtoField

        [{
          "firstName": "bilel",
          "LastName": "feki"
        },
        {
          "firstName": "sofien",
          "LastName": "thabet"
        }]


        the dto field will guide the table to access the value

        ------------------------------
        |  First Name   |  Last Name  |
        ------------------------------
        |  bilel       | feki         |
        -------------------------------
        |  sofien      | thabet       |
        -------------------------------

********************************************
'


columnId='
********************************************
        please put a unique Id (template that refer to ng-template)
        this Id will be used by angular
        please choose a meaningful id
********************************************
'

dtoListMessage='
********************************************
            the dtoList is the list variable that contains table information

            dtoList =[{
                        "firstName": "bilel",
                        "LastName": "feki"
                      },
                      {
                        "firstName": "sofien",
                        "LastName": "thabet"
                      }];

            dtoList is a valid choice
********************************************
'


colNumberMessage="
please enter a valid number of columns
"
visibilityMessage="
Would you like to add visibility modification (true/false) [default: $default]:
"
sortMessage="
Include sort (true/false) [default: $default]:
"
searchMessage="
Is 'Search' enabled (true/false) [default: $default]:
"
paginationMessage="
Include pagination (true/false) [default: $default]:
"
