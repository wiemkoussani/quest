app.controller("impactDataController",function($scope,CompanyAndDeals){
	/***	initialize grid	Contacts ***/
	var companyFactory = new CompanyAndDeals();
	$scope.itemPerPage = 20;
	$scope.columnDefs = [
		{
			field: 'financialSector.value',
		    headerCellLabel : 'Type',
		    type : 'string',
		    minWidth :'120'
		},
		{
			field: 'year',
		    headerCellLabel : 'Year',
		    type : 'string',
		    minWidth :'120'
		},
		{
			field: 'currency.name',
		    headerCellLabel : 'Currency',
		    type : 'string',
		    minWidth :'130'
		},
		];
			
		$scope.showGrid=false ;
		$scope.refresh = function(page){
			$scope.loaderPage = true ;
			companyFactory.getImpactDataByInvestor(page,$scope.itemPerPage).then(function(data){
			$scope.data = data.results;
			$scope.paginationOptions={
					totalItems: data.count,
					getPage:function(newPage,pageSize){
						$scope.refresh(newPage)
					},
					itemsPerPage : $scope.itemPerPage
			}
			$scope.showGrid = true ;
			$scope.loaderPage = false ;
			},function(error){
				console.log(error);
			});
			
		$scope.options = { 
	             		edit : function(entity){
	             			
	             		},
	             		add: function () {
	             			
	             		},
	             		scrollable:true,
	             		title : "impact data",
	             }
		}
		$scope.refresh(1);	
})