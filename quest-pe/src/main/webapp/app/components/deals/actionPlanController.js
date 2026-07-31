app.controller('actionPlanController',function($scope, $uibModal,$location,Deal,Company,NotificationMsg){
	
	/***	Initializartion		***/
	$scope.itemsPerPage = 20;
	var getDealId = function(){
		var params = $location.search();
		if(params && params.id){
			return params.id;
		}
		return null;
	};
	$scope.dealId = getDealId();
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	var companyFactory = new Company() ;
	var dealFactory=new Deal();
	
	$scope.actionPlan = {}
	$scope.actionPlan.history=[];
	$scope.actionPlanColumnDefs = [
		{
			field : 'deliverable',
			headerCellLabel :'Deliverable',
			displayName:'Deliverable',
			minWidth:'120',
			cellFilter:'htmlToPlaintext'
		},
		{
			field : 'standardPerformance.value',
			displayName:'Performance Standard',
			headerCellLabel :'Performance Standard',
			minWidth:'175'
		},
		{
			field : 'correctiveAction',
			headerCellLabel :'Corrective Action',
			displayName:'Corrective Action',
			minWidth:'160',
			cellFilter:'htmlToPlaintext'
		},
		{
			field : 'severity.value',
			displayName:'Severity',
			headerCellLabel :'Severity',
			displayName:'Severity',
			minWidth:'100'
		},
		{
			field : 'progress',
			headerCellLabel :'Progress',
			minWidth:'100'
		},
		{
			field : 'responsible',
			displayName:'Responsible',
			headerCellLabel :'Responsible',
			displayName:'Responsible',
			minWidth:'120'
		},
		{
			field : 'completionIndicator.value',
			displayName:'Completion indicator',
			headerCellLabel :'Completion indicator',
			displayName:'Completion indicator',
			minWidth:'170'
		},
		{
			field : 'plannedStartDate',
			headerCellLabel :'Start Date',
	    	type: 'date',
	    	cellFilter: 'date:\'dd/MM/yyyy\'',
			minWidth:'140'
		},
		{
			field : 'plannedCompletionDate',
	    	type: 'date',
	    	cellFilter: 'date:\'dd/MM/yyyy\'',
			headerCellLabel :'Planned Completion Date',
			minWidth:'190'
		},
		{
			field : 'reviewDate',
	    	type: 'date',
	    	cellFilter: 'date:\'dd/MM/yyyy\'',
			headerCellLabel :'Last Review Date',
			minWidth:'150'
		},
		{
			field : 'comment',
			headerCellLabel :'Comment',
			minWidth:'120',
			cellFilter:'htmlToPlaintext'
		}
	]
	
	$scope.showGrid = false ;
	$scope.refresh = function(page){
		$scope.loaderPage = true ;
		companyFactory.getESGActionPlanList($scope.dealId,page,$scope.itemsPerPage).then(function(data){
			$scope.actionPlanData = data.results;
			/***	define pagination option 	***/
    		$scope.paginationOptions = {
    				totalItems: data.count,
    				getPage:function(newPage,pageSize){
    					$scope.currentPage = newPage;
    				},
    				itemsPerPage : $scope.itemsPerPage
    		};
			
			$scope.loaderPage= false;
			$scope.showGrid = true;
		})
	}
	
	$scope.refresh(1) ;
	
 	$scope.options = { 
     		edit : function(entity){
     			$scope.addActionPlan(entity) ;
     		},
     		add : function () {
     			$scope.addActionPlan();
     		},
    		remove : function(row){
				var message="Do you really want to delete this Action Plan ?";
				var popupType = popupTypesEnum.CONFIRMATION;
    			var modalInstance = $uibModal.open({
    				templateUrl: 'alertDealList.html',
    				backdrop : false,
    				windowClass: 'modal-1',
    				controller :  'alertDealListController',
    				resolve :{
    					message:function(){
    						return message;
    					},
    					popupType: function(){
    						return popupType;
    					},
    				}
    			});
    			modalInstance.result.then(function(){
    				dealFactory.removeActionPlan(row.id).then(function(data){
    				$scope.showGrid = false ;
    				$scope.refresh($scope.currentPage) ;
    				})
    			})
				
			},
     		scrollable:true,
     		title : "action plan",
     		content: "action plan"
     };
	
	$scope.addActionPlan = function(actionPlanToEdit){
		if($scope.dealId){
			var modalInstance = $uibModal.open({
				templateUrl: 'addActionPlan.html',
				backdrop : false,
				windowClass: 'modal-1',
				controller : 'addActionPlanController',
		        resolve : {
			        dealId : function(){
			        	return $scope.dealId ;
			        },
			        actionPlanToEdit : function(){
			        	return angular.copy(actionPlanToEdit) ;
			        }
		        },
			});
			
			modalInstance.result.then(function(result){
				if(result){
					$scope.refresh(1) ;
					NotificationMsg.successMsg('Success','Action plan was successfully saved');
				}
			})
		}
	}
})