app.controller('capitalCallAndDistsController',function($scope,$uibModal,Fund,$timeout,NotificationMsg){
	
	/***	initialization	***/
	$scope.capitalToSave = {};
	$scope.loaderPage = true ;
	var currentPage =1 ;
	var capitalCallAndDistFactory = new Fund();
	$scope.showGrid=false ;
	$timeout(function(){
		
		capitalCallAndDistFactory.getCapitalCallAndDistByFundId($scope.id).then(function(data){
			
			$scope.data = data ;	
			$scope.options = { 
             		add : function () {
             		},
             		scrollable:true,
             		title : "capital calls & dist",
					};
			$scope.columnDefs = [
			                     {
			                    	 field: 'date',
			                    	 headerCellLabel : 'Date ',
			                    	 type : 'date',
			                    	 cellFilter: 'date:\'dd/MM/yyyy\'',
			                     },
			                     {
			                    	 field: 'investor.institutionName',
			                    	 headerCellLabel : 'Investor Name',
			                    	 type : 'string'
			                     },
			                     {
			                    	 field: 'typeCashflow.value',
			                    	 headerCellLabel : 'Type Cashflow',
			                    	 type: 'string'
			                     },
			                     {
			                    	 field: 'amount',
			                    	 headerCellLabel : 'Amount',
			                    	 type : 'string',
			                    	 cellTemplate : '<span class="cell-height center-item">'+
			        	 							'{{row.entity[col.field] | number}}'+
			        	 							'</span>'
			                     },
			                     {
			                    	 field: 'description',
			                    	 headerCellLabel : 'Description',
			                    	 type : 'string',
			                     },
			                     ];
			                 	
			$scope.showGrid=true ;
			$scope.loaderPage = false ;
			
		},function(error){
			console.log(error);
		});
		
	})
	
	
})