app.controller('investmentAndCashflowsController', function($scope,$uibModal){
	/***	initialize grid	Contacts ***/
	$scope.columnDefs = [
	                     {
	                    	 field: 'company',
	                    	 headerCellLabel : 'Company',
	                    	 type : 'string'
	                     },
	                     {
	                    	 field: 'date',
	                    	 headerCellLabel : 'Date',
	                    	 type : 'string'
	                     },
	                     {
	                    	 field: 'transactionNature',
	                    	 headerCellLabel : 'Transaction Nature',
	                    	 type: 'string'
	                     },
	                     {
	                    	 field: 'nbrOfShares',
	                    	 headerCellLabel : 'Number of Shares',
	                    	 type : 'string'
	                     },
	                     {
	                    	 field: 'amoutLcy',
	                    	 headerCellLabel : 'Amount In LCY',
	                    	 type : 'string',
	                     },
	                     {
	                    	 field: 'amountFcy',
	                    	 headerCellLabel : 'Amount In FCY',
	                    	 type : 'string',
	                     },
	                     {
	                    	 field: 'exchangeRate',
	                    	 headerCellLabel : 'Exchange rate',
	                    	 type : 'string',
	                     },
	                     {
	                    	 field: 'description',
	                    	 headerCellLabel : 'Description',
	                    	 type : 'string',
	                     }
	                     ];
	
	$scope.Data = [];
	
	/** Add Investment And Cashflows Modal **/
	$scope.addInvestmentCashflows = function(){
		var modalInstance = $uibModal.open({
	        templateUrl: 'addInvestmentCashflows.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'addInvestmentCashflowsController'
	   });
    }
});