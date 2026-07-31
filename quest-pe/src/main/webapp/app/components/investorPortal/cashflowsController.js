app.controller("cashflowsController",function($scope,Fund){
	/***	initialization	***/
	var fundCashflowFactory = new Fund();
	$scope.showGrid=false ;
	$scope.itemPerPage = 20;
	$scope.columnDefs = [
        {
       	 field: 'company.name',
       	 headerCellLabel : 'Company',
       	 type : 'string',
       	 minWidth:'120'
        },
        {
       	 field: 'date',
       	 headerCellLabel : 'Date',
       	 type : 'date',
       	 cellFilter: 'date:\'dd/MM/yyyy\'',
       	 minWidth:'120'
        },
        {
       	 field: 'transactionNature.code',
       	 headerCellLabel : 'Tansaction Nature',
       	 type : 'string',
       	 minWidth:'160'
        },
        {
       	 field: 'numberOfShares',
       	 headerCellLabel : 'Number Of Shares',
       	 type : 'string',
       	 minWidth:'160'
        },
        {
       	 field: 'pricePerShare',
       	 headerCellLabel : 'Price Per Share',
       	 type : 'string',
       	 minWidth:'140',
       	 cellTemplate : '<span class="cell-height center-item">'+
       	 				'{{row.entity[col.field] | number}}'+
       	 				'</span>'
        },
        {
       	 field: 'amountInLcy',
       	 headerCellLabel : 'Amount in Lcy',
       	 type : 'string',
       	 minWidth:'140',
       	 cellTemplate : '<span class="cell-height center-item">'+
       	 				'{{row.entity[col.field] | number}}'+
       	 				'</span>'
        },
        {
       	 field: 'amountInFcy',
       	 headerCellLabel : 'Amount in Fcy',
       	 type : 'string',
       	 minWidth:'140',
       	 cellTemplate : '<span class="cell-height center-item">'+
       	 				'{{row.entity[col.field] | number}}'+
       	 				'</span>'
        },
        {
       	 field: 'exchangeRate',
       	 headerCellLabel : 'Exchange Rate',
       	 type : 'string',
       	 minWidth:'140',
       	 cellTemplate : '<span class="cell-height center-item">'+
						'{{row.entity[col.field] | number:2}}'+
						'</span>'
        },
        {
       	 field: 'desciption',
       	 headerCellLabel : 'Description',
       	 type : 'string',
       	 minWidth:'120'
        }
        ];
	
	
	$scope.refresh = function(page){
		$scope.loaderPage = true ;
		fundCashflowFactory.getCashflowByInvestor(page,$scope.itemPerPage).then(function(data){
		console.log(data);
		$scope.data = data.results;
		$scope.paginationOptions={
				totalItems: data.count,
				getPage:function(newPage,pageSize){
					$scope.refresh(newPage)
				},
				itemsPerPage : $scope.itemPerPage
		}
		$scope.showGrid = true ;
		$scope.loaderPage = false;
		},function(error){
			console.log(error);
		});
		
	$scope.options = { 
             		add: function () {
             			//$scope.addFundCashflow();
             		},
             		title : "funds cashflow",
             		scrollable:true,
    				withFixedHeader: true
             }
	}
	$scope.refresh(1);
	
})