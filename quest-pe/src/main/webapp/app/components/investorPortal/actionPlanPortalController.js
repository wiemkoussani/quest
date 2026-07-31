app.controller('actionPlanPortalController',function($scope, $uibModal,$location,CompanyAndDeals,NotificationMsg){
	/***	Initializartion		***/
	$scope.showGrid = false ;
	
	var getDealId = function(){
		var params = $location.search();
		if(params && params.id){
			return params.id;
		}
		return null;
	};
	$scope.dealId = getDealId();
	
	$scope.refresh = function(){
		$scope.loaderPage = true ;
		var companyFactory = new CompanyAndDeals() ;
		companyFactory.getESGActionPlanList($scope.dealId).then(function(data){
			$scope.actionPlanData = data;
			$scope.loaderPage= false;
			$scope.showGrid = true;
		})
	}
	
	$scope.refresh() ;
	
	$scope.actionPlanColumnDefs = [
		{
			field : 'item',
			headerCellLabel :'Item',
			minWidth:'120'
		},
		{
			field : 'correctiveAction',
			headerCellLabel :'Corrective action',
			minWidth:'150'
		},
		{
			field : 'severity.value',
			headerCellLabel :'Severity',
			minWidth:'120'
		},
		{
			field : 'progress',
			headerCellLabel :'Progress',
			minWidth:'130'
		},
		{
			field : 'responsible.name',
			headerCellLabel :'Responsible',
			minWidth:'120'
		},
		{
			field : 'completionIndicator.value',
			headerCellLabel :'Completion indicator',
			minWidth:'170'
		},
		{
			field : 'plannedStartDate',
	    	type: 'date',
	    	cellFilter: 'date:\'dd/MM/yyyy\'',
			headerCellLabel :'Plan.start date',
			minWidth:'140'
		},
		{
			field : 'plannedCompletionDate',
			headerCellLabel :'Plan.completion date',
	    	type: 'date',
	    	cellFilter: 'date:\'dd/MM/yyyy\'',
	    	minWidth:'170'
		},
		{
			field : 'reviewDate',
	    	type: 'date',
	    	cellFilter: 'date:\'dd/MM/yyyy\'',
			headerCellLabel :'Last Review Date',
			minWidth:'200'
		},
		{
			field : 'comment',
			headerCellLabel :'Comment',
			minWidth:'140'
		}
	];
	
	$scope.options = {
	  add :function (){},
	  title:'Actions plan',
	  scrollable:true,
	};
	
})