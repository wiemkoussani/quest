app.controller('alertsAndReceivablesAlertsController',function($scope,$uibModal,$timeout,$location, Company,Deal,NotificationMsg){
	
	/***	Initialization	***/
	var dealFactory= new Deal();
	var companyFactory = new Company() ; 
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	var getDealId = function(){
		var params = $location.search();
		if(params && params.id){
			return params.id;
		}
		return null;
	};
	$scope.showFilterButton=false;
	var displayAlertsParam="all";
	$scope.allAlertsSelected=true;
	$scope.previousAlertsSelected=false;
	$scope.upcomingAlertsSelected=false;
	$scope.dealId = getDealId();
	$scope.itemsPerPage = 20;
	/***	refresh  ***/
	$scope.showGrid = false ; 
	$scope.refresh = function(page){
		if($scope.dealId != null){
			$scope.showGrid = false ; 
			$scope.loaderPage = true ;
			companyFactory.getAlertList($scope.dealId,page,$scope.itemsPerPage,displayAlertsParam).then(function(data){
				$scope.data = data.results ; 
				if($scope.data.length>0)
					$scope.showFilterButton=true;
				else
					$scope.showFilterButton=false;
				/***	define pagination option 	***/
	    		$scope.paginationOptions = {
	    				totalItems: data.count,
	    				getPage:function(newPage,pageSize){
	    					$scope.currentPage = newPage;
//	    					$scope.refresh(newPage);
	    				},
	    				itemsPerPage : $scope.itemsPerPage
	    		};
				$scope.loaderPage = false ;
				$scope.showGrid = true ; 
			})
		}
	}
	$scope.refresh(1);
	
	$scope.data = [];
	/***	initialize grid	 ***/
	$scope.columnDefs = [
	                     {
	                    	 field: 'type.value',
	                    	 displayName: 'Type',
	                    	 headerCellLabel : 'Type',
	                    	 type : 'string',
	                    	 minWidth:'110'
	                     },
	                     {
	                    	 field: 'fund.name',
	                    	 displayName:'Fund',
	                    	 headerCellLabel : 'Fund',
	                    	 type : 'string',
	                    	 minWidth:'110'
	                     },
	                     {
	                    	 field: 'startDate',
	                    	 headerCellLabel : 'Start Date',
	                    	 type: 'date',
	                    	 cellFilter: 'date:\'dd/MM/yyyy\'',
	                    	 minWidth:'130'
	                     },
	                     {
	                    	 field: 'endDate',
	                    	 headerCellLabel : 'End Date',
	                    	 type: 'date',
	                    	 cellFilter: 'date:\'dd/MM/yyyy\'',
	                    	 minWidth:'130'
	                     },
	                     {
	                    	 field: 'description',
	                    	 headerCellLabel : 'Description',
	                    	 type : 'string',
	                    	 minWidth:'140',
	         		         cellFilter: 'htmlToPlaintext',
	                     },
	                     {
	                    	 field: 'reminderBefore',
	                    	 headerCellLabel : 'Reminder before',
	                    	 type : 'number',
	                    	 minWidth:'145'
	                     }
	                     ];
	
	$scope.options = { 
     		edit : function(entity){
     			$scope.addAlert(entity) ;
     		},
     		add: function () {
    			$scope.addAlert();
    		},
    		remove : function(row){
				var message="Do you really want to delete this Alert ?";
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
    				dealFactory.removeAlert(row.id).then(function(data){
    				$scope.showGrid = false ;
    				$scope.refresh($scope.currentPage);
    				})
    			})
				
			},
    		scrollable:true,
    		title : "alerts" , 
    		content : "alert",
    		withFixedHeader: true,
     };

	/** Add Alerts Modal **/
	$scope.addAlert = function(alertToEdit){
		if($scope.dealId){
			var modalInstance = $uibModal.open({
				templateUrl: 'addAlert.html',
				backdrop : false,
				windowClass: 'modal-1',
				controller : 'addAlertController',
				resolve : {
					dealId : function(){
						return $scope.dealId ;
					},
		        alertToEdit : function(){
		        	return angular.copy(alertToEdit) ;
		        }
				},
			});
			modalInstance.result.then(function(result){
				if(result){
					$scope.refresh(1) ;
					NotificationMsg.successMsg('Success','The alert was successfully saved');
				}
			})	
		}
    }
	
	$scope.getAllAlerts=function(){
		displayAlertsParam="all";
		$scope.refresh(1,$scope.itemsPerPage,"all") ;
		$scope.allAlertsSelected=true;
		$scope.previousAlertsSelected=false;
		$scope.upcomingAlertsSelected=false;
	}
	$scope.getPreviousAlerts=function(){
		displayAlertsParam="previous";
		$scope.refresh(1,$scope.itemsPerPage,"previous") ;
		$scope.allAlertsSelected=false;
		$scope.previousAlertsSelected=true;
		$scope.upcomingAlertsSelected=false;
	}
	$scope.getUpComingAlerts=function(){
		displayAlertsParam="upComing";
		$scope.refresh(1,$scope.itemsPerPage,"upComing") ;
		$scope.allAlertsSelected=false;
		$scope.previousAlertsSelected=false;
		$scope.upcomingAlertsSelected=true;
	}
});