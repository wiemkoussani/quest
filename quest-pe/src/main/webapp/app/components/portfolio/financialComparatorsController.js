app.controller('financialComparatorsController', function($scope,Portfolio,$uibModal,RedirectionFactory){
	$scope.filterElement = false ;
	var portfolioFactory = new Portfolio();
	$scope.itemsPerPage = 20;
	$scope.refreshGrid = function(page,itemsPerPage){
		$scope.loaderPage = true ;
		$scope.showGrid = false ; 		
		portfolioFactory.getAllFinancialComparator(page,itemsPerPage).then(function(data){
			$scope.data = data.results;
    		/***	define pagination option 	***/
    		$scope.paginationOptions={
    				totalItems: data.count,
    				getPage:function(newPage,pageSize){
    					$scope.refreshGrid(newPage,$scope.paginationOptions.itemsPerPage) ;
    				},
    				itemsPerPage : itemsPerPage
    		};
    		
    		$scope.loaderPage = false ;
    		$scope.showGrid = true ; 
    	});
	}
	$scope.refreshGrid(1,$scope.itemsPerPage);
	
	/***	refresh function ***/

	
	/***	grid initialization 	***/
	$scope.columnDefs = [
			{
				field: 'name',
			    headerCellLabel : 'Name',
			    type : 'string',
			    minWidth:'140'
			}
		];
	
	
	$scope.options = { 
     		edit : function(entity){
     			RedirectionFactory.redirectToPortfolioFinancial(entity.id);
     		},
     		add: function () {
			},
			scrollable:true,
			title : "financial comparator",
			content: "financial comparator"
     };

});