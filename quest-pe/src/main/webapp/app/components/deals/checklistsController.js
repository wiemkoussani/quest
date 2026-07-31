app.controller('checklistsController', function($scope,$location,Deal,RedirectionFactory){
	
	var dealFactory = new Deal() ;

	var getDealId = function(){
		var params = $location.search();
		if(params && params.id){
			return params.id;
		}
		return null;
	};
	$scope.dealId = getDealId(); 
	
	$scope.columnDefs = [
		{
			field: 'type',
		    headerCellLabel : 'Type',
		    type : 'string',
		    minWidth:'120'
		}
	];
	                 		
	$scope.options = { 
		edit : function(entity){
			RedirectionFactory.redirectFromDealToChecklistInTasksModule($scope.dealId,entity.id,entity.type) ;
		},
		add: function(){
			
		},
        title : "checklists",
        content : "checklist" ,
        scrollable:true
	};
		
	$scope.showGrid=false ;
	$scope.loaderPage = true;
	dealFactory.getDealCheckLists($scope.dealId ).then(function(data){
		$scope.data = data ;
		$scope.showGrid=true ;
		$scope.loaderPage = false;
	})
});
