app.controller('investmentAndCashflowsController', function($scope,CompanyAndDeals,$uibModal,$timeout,NotificationMsg){
	/***	initialize grid	Cashflow ***/
	var dealFactory = new CompanyAndDeals();
	$scope.loaderPage = true ;
	$scope.showGrid=false ;
	$scope.dealId = $scope.getId();
	$timeout(function(){
		dealFactory.getDealById($scope.dealId).then(function(data){
				$scope.deal = data;
				$scope.fundId = data.fund.id;
				$scope.companyId = data.company.id;
				dealFactory.getDealInvestementsAndCashflows($scope.fundId,$scope.companyId ).then(function(data){
					$scope.data = data;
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
					                    	 minWidth:'160',
					                    	 cellTemplate : '<span class="cell-height center-item">'+
					        	 							'{{row.entity[col.field] | number}}'+
					        	 							'</span>'
					                     },
					                     {
					                    	 field: 'amountInLcy',
					                    	 headerCellLabel : 'Amount in Lcy',
					                    	 type : 'string',
					                    	 minWidth:'160',
					                    	 cellTemplate : '<span class="cell-height center-item">'+
					        	 							'{{row.entity[col.field] | number}}'+
					        	 							'</span>'
					                     },
					                     {
					                    	 field: 'amountInFcy',
					                    	 headerCellLabel : 'Amount in Fcy',
					                    	 type : 'string',
					                    	 minWidth:'160',
					                    	 cellTemplate : '<span class="cell-height center-item">'+
					        	 							'{{row.entity[col.field] | number}}'+
					        	 							'</span>'
					                     },
					                     {
					                    	 field: 'exchangeRate',
					                    	 headerCellLabel : 'Exchange Rate',
					                    	 type : 'string',
					                    	 minWidth:'160',
					                    	 cellTemplate : '<span class="cell-height center-item">'+
					        	 							'{{row.entity[col.field] | number:2}}'+
					        	 							'</span>'
					                     },
					                     {
					                    	 field: 'desciption',
					                    	 headerCellLabel : 'Description',
					                    	 type : 'string',
					                    	 minWidth:'150'
					                     },
					                     ];
					                 	
					$scope.showGrid=true ;
					$scope.loaderPage = false ;
					
				},function(error){
					console.log(error);
				});
			})
	})
	/***	initialize grid		***/
	$scope.options = { 
			add: function() {
			},
			title:"Investements & Cashflows",
			scrollable:true
	};
})