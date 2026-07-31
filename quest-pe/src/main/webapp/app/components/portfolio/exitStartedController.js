app.controller('exitStartedController', function($scope,$uibModal,Portfolio,NotificationMsg,RedirectionFactory){
	/***	initialize grid	Contacts ***/
	var portfolioFactory = new Portfolio();	
	$scope.itemsPerPage = 20;
	$scope.refreshGrid = function(page,itemsPerPage){
		$scope.loaderPage = true ;
		$scope.showGrid = false ; 
		
		portfolioFactory.getExitStarted(page,itemsPerPage).then(function(data){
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
	
	$scope.columnDefs = [
	{
		field: 'name',
	    headerCellLabel : 'Company',
	    type : 'string',
	    minWidth:'120'
	},
	{
		field : 'dateStartProcess',
		type: 'date',
    	cellFilter: 'date:\'dd/MM/yyyy\'',
		headerCellLabel :'Date Start Process',
		minWidth:'160'
	},
	{
		field : 'potential',
		headerCellLabel :'Potential',
		minWidth:'160'
	},
	{
		field : 'expectedExitQuarter',
		headerCellLabel :'Expected Exit Quarter',
		minWidth:'174'
	},
	
 ];
	$scope.options = { 
     		edit : function(entity){
     			RedirectionFactory.redirectFromExitStartedToExitOutlook(entity.deal.id);
     		},
     		add : function () {
     			
     		},
     		scrollable:true,
     		title : "exit started",
     };
	
	$scope.addActionPlan = function(actionPlanToEdit){
			var modalInstance = $uibModal.open({
				templateUrl: 'addActionPlan.html',
				backdrop : false,
				windowClass: 'modal-1',
				controller : 'addActionPlanController',
		        resolve : {
			        dealId : function(){
			        	return -1 ;
			        },
			        actionPlanToEdit : function(){
			        	return angular.copy(actionPlanToEdit) ;
			        }
		        },
			});
			
			modalInstance.result.then(function(result){
				if(result){
					$scope.refreshGrid() ;
					NotificationMsg.successMsg('Success','The company was successfully saved');
				}
			})
		}
});