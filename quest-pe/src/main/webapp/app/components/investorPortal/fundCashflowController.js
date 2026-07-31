app.controller('fundCashflowController', function($scope,$uibModal,Fund,$timeout,NotificationMsg){
	/***	initialization	***/
	$scope.fundCashflowToSave = {};
	$scope.loaderPage = true ;
	var fundCashflowFactory = new Fund();
	$scope.showGrid=false ;
	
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
       	 minWidth:'150'
        },
        {
       	 field: 'amountInLcy',
       	 headerCellLabel : 'Amount in Lcy',
       	 type : 'string',
       	 minWidth:'150',
       	 cellTemplate : '<span class="cell-height center-item">'+
	   				   '{{row.entity[col.field] | number}}'+
	   				   '</span>'
        },
        {
       	 field: 'amountInFcy',
       	 headerCellLabel : 'Amount in Fcy',
       	 type : 'string',
       	 minWidth:'150',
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
       	 minWidth:'160'
        },
        ];
	
	$scope.options = {
			add : function(){
     		},
     		scrollable:true,
     		title:"Cashflows",
	}
	$timeout(function(){
		$scope.showGrid=false ;
		$scope.loaderPage = true ;
		fundCashflowFactory.getFundCashflowByFundId($scope.id).then(function(data){
			$scope.data = data;
			$scope.showGrid=true ;
			$scope.loaderPage = false ;
			
		},function(error){
			console.log(error);
		});
		
	})
	
	
})