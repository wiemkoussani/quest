app.controller("financialsController",function($scope,CompanyAndDeals){
	/***	initialize grid	Contacts ***/
	var companyAndDealsFactory = new CompanyAndDeals();
	$scope.showGrid=false ;
	$scope.itemPerPage = 20;
	
	
	$scope.columnDefs = [
	{
		field: 'financialSector.value',
	    headerCellLabel : 'Financial Sector',
	    type : 'string',
	    minWidth:'150'
	},
	{
		field: 'financialStatus.value',
	    headerCellLabel : 'Status',
	    type : 'string',
	    minWidth:'130'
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
	    minWidth:'120'
	}
	];
		
	
	$scope.refresh = function(page){
		$scope.loaderPage = true ;
		companyAndDealsFactory.getFinancialByInvestor(page,$scope.itemPerPage).then(function(data){
		console.log(data);
		$scope.data = data.results;
		$scope.paginationOptions={
				totalItems: data.count,
				getPage:function(newPage,pageSize){
					$scope.refresh(newPage)
				},
				itemsPerPage : $scope.itemPerPage
		}
		$scope.loaderPage = false ;
		$scope.showGrid = true ;
		},function(error){
			console.log(error);
		});
		
	$scope.options = { 
             		edit : function(entity){
             			
             		},
             		add: function () {
             			
             		},
             		title : "financial",
             		scrollable:true
             }
	}
	$scope.refresh(1);	
	
})