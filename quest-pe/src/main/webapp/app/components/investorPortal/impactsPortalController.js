app.controller('impactsPortalController',function($scope,CompanyAndDeals){
	
	/***	initialize grid	Contacts ***/
	var companyFactory = new CompanyAndDeals();
	$scope.dealId = $scope.getId();
	$scope.showGrid=false ;
	$scope.loaderPage = true ;
	
	$scope.columnDefs = [
		{
			field: 'financialSector.value',
		    headerCellLabel : 'Type',
		    type : 'string',
		    minWidth:'120'
		},
		{
			field: 'year',
		    headerCellLabel : 'Year',
		    type : 'string',
		    minWidth:'130'
		},
		{
			field: 'currency.name',
		    headerCellLabel : 'Currency',
		    type : 'string',
		    minWidth:'140'
		},
		];
			
	 companyFactory.getDealCompanyImpacts($scope.dealId).then(function(data){
		$scope.data = data;
		$scope.showGrid=true ;
		$scope.loaderPage = false ;
	 },function(error){
		console.log(error);
	 });
	 
	 $scope.options = {
	   add:function () {},
	   scrollable:true,
	   title:'Impacts',
	 }
})