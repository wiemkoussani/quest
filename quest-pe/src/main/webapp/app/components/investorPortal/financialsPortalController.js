app.controller("financialsPortalController",function($scope,CompanyAndDeals,$timeout,$uibModal){
	/***	initialize grid	Contacts ***/
	$scope.showGrid = false ;
	var companyAndDealsFactory = new CompanyAndDeals();
	$scope.itemPerPage = 20;
	$scope.dealId = $scope.getId();
	
	$scope.columnDefs = [
		{
			field: 'financialSector.value',
		    headerCellLabel : 'Financial Sector',
		    type : 'string',
		    minWidth:'140'
		},
		{
			field: 'financialStatus.value',
		    headerCellLabel : 'Status',
		    type : 'string',
		    minWidth:'120'
		},
		{
			field: 'consolidated',
		    headerCellLabel : 'Consolidated',
		    type: 'string',
		    minWidth:'130'
		},
		{
			field: 'financialType.value',
		    headerCellLabel : 'Type',
		    type : 'string',
		    minWidth:'120'
		},
		{
			field: 'year',
		    headerCellLabel : 'Year',
		    type : 'string',
		    minWidth:'120'
		},
		{
			field: 'currency.name',
		    headerCellLabel : 'Currency',
		    type : 'string',
		    minWidth:'130'
		}
	];
	
	companyAndDealsFactory.getDealCompanyFinancials($scope.dealId).then(function(data){
		$scope.data = data;
		$scope.showGrid=true ;
		$scope.loaderPage = false ;				
	},function(error){
		console.log(error);
	});
	

		
	$scope.options = { 
      add: function () {
             			
      },
      title : "financials",
      scrollable:true
    }
	
			
	
})