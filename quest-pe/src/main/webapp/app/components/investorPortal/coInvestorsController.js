app.controller("coInvestorsController",function($scope,$uibModal,$location,CompanyAndDeals,NotificationMsg){
	/***	Initialization 	***/
	var companyFactory = new CompanyAndDeals() ;
	
	$scope.refresh = function(){
		if($scope.dealId){
			$scope.loaderPage = true ;
			$scope.showGrid = false ;
			companyFactory.getCoInvestorList($scope.dealId).then(function(data){
				$scope.DataInvestors = data ;
				$scope.showGrid = true; 
				$scope.loaderPage = false ;
			})
		}
	}
	
	var getDealId = function(){
		var params = $location.search();
		if(params && params.id){
			return params.id;
		}
		return null;
	};
	
	$scope.dealId = getDealId();
		
	$scope.refresh() ;

	
	/**** Co-investors ****/
	$scope.columnDefsInvestors = [
	                     {
	                    	 field: 'name.name',
	                    	 headerCellLabel : 'Name',
	                    	 type : 'string',
	                    	 minWidth:'120'
	                     },
	                     {
	                    	 field: 'currency.name',
	                    	 headerCellLabel : 'Currency',
	                    	 type : 'string',
	                    		 minWidth:'120'
	                     },
	                     {
	                    	 field: 'amount',
	                    	 headerCellLabel : 'Amount',
	                    	 type: 'string',
	                    	 minWidth:'130'
	                     },
	                     {
	                    	 field: 'instrument.name',
	                    	 headerCellLabel : 'Instrument',
	                    	 type : 'string',
	                    	 minWidth:'130'
	                     },
	                     {
	                    	 field: 'sourcedBy.name',
	                    	 headerCellLabel : 'Sourced by',
	                    	 type : 'string',
	                    	 minWidth:'145'
	                     }
	                     ];
	
		$scope.options = { 
	     		add : function () {
	     		},
	     		title: "co-investors" ,
	     		scrollable:true
	     };
	
	
	
	
})