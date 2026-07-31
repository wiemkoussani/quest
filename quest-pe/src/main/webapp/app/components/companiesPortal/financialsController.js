app.controller("financialsController",function($scope,Companies,$timeout,$uibModal,$location,RedirectionCompaniesPortalFactory){
	
	/***	initialize grid	Contacts ***/
	$scope.showGrid = false ;
	var companiesFactory = new Companies();
	$scope.itemPerPage = 20;
	
	$scope.columnDefs = [
	{
		field: 'financialSector.value',
	    headerCellLabel : 'Financial Sector',
	    type : 'string',
	    minWidth: '150'
	},
	{
		field: 'financialStatus.value',
	    headerCellLabel : 'Status',
	    type : 'string',
	    minWidth: '150'
	},
	{
		field: 'consolidated',
	    headerCellLabel : 'Consolidated',
	    type: 'string',
	    minWidth: '150'
	},
	{
		field: 'financialType.value',
	    headerCellLabel : 'Type',
	    type : 'string',
	    minWidth: '150'
	},
	{
		field: 'year',
	    headerCellLabel : 'Year',
	    type : 'string',
	    minWidth: '150'
	},
	{
		field: 'currency.name',
	    headerCellLabel : 'Currency',
	    type : 'string',
	    minWidth: '150'
	}
	];
		
	
	/** Get Fund Url Params**/
	$scope.getId = function(){
		var params = $location.search();
		if(params && params.id){
			return Number(params.id);
		}
		return null;
	};
	$scope.dealId = $scope.getId() ;
	
	$scope.refresh = function(page){
		companiesFactory.getFinancialsByCompany($scope.dealId,page,$scope.itemPerPage).then(function(data){
		$scope.data = data.results;
		$scope.paginationOptions={
				totalItems: data.count,
				getPage:function(newPage,pageSize){
					$scope.refresh(newPage)
				},
				itemsPerPage : $scope.itemPerPage
		}
		$scope.showGrid = true ;
		},function(error){
			console.log(error);
		});
		
	$scope.options = { 
             		edit : function(entity){
             			RedirectionCompaniesPortalFactory.redirectToEditFinancialPage($scope.dealId,entity.id);
             		},
             		add: function () {
             			
             			
             		},
             		title : "financial",
             		scrollable:true
             }
	}
	$scope.data=[];
	$scope.refresh(1);	
	
	/** Add Financial Modal **/
	$scope.add = function(){
		RedirectionCompaniesPortalFactory.redirectToAddFinancialPage($scope.dealId);
	}
			
})