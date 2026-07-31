app.controller('alertsController', function($scope,Portfolio,$uibModal,$window,NotificationMsg,AfricinvestEntity,$timeout){
	$scope.showLastLevelCountry=false;
	var africinvestFactory = new AfricinvestEntity();
	var displayAlertsParam="all";
	$scope.allAlertsSelected=true;
	$scope.previousAlertsSelected=false;
	$scope.upcomingAlertsSelected=false;
	$scope.filterElement = false ;
	
	$scope.hasAddAlertsPermission = false;
	$scope.roles=[];
	$scope.roles=JSON.parse($window.sessionStorage.getItem('roles'));
	if($scope.roles==null){
		$scope.roles=JSON.parse(localStorage.getItem('roles'));
	}
	for(var i = 0; i<$scope.roles.length;i++){
		if($scope.roles[i]=="addAlert"){
			$scope.hasAddAlertsPermission=true;
		}
	}
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	
	$scope.filter = {
			companies : [],
			types : undefined,
			startDate : undefined,
			endDate : undefined,
			locations : [],
			funds : []
	}
	$scope.initialFilter = {
			companies : [],
			types : [],
			startDate : undefined,
			endDate : undefined,
			locations : [],
			funds : []
	}
	var portfolioFactory = new Portfolio();
	$scope.itemsPerPage = 20;
	$scope.showGrid = false ; 
	$scope.refreshGrid = function(page,itemsPerPage,displayAlertsParam){
		$scope.loaderPage = true ;
		portfolioFactory.getAlerts(page,itemsPerPage,displayAlertsParam).then(function(data){
			$scope.data = data.results;
    		/***	define pagination option 	***/
    		$scope.paginationOptions={
    				totalItems: data.count,
    				getPage:function(newPage,pageSize){
    					$scope.currentPage = newPage;
    					$scope.refreshGrid(newPage,$scope.paginationOptions.itemsPerPage,displayAlertsParam) ;
    				},
    				itemsPerPage : itemsPerPage
    		};
    		
    		$scope.loaderPage = false ;
    		$scope.showGrid = true ; 
    	});
	}
	$scope.refreshGrid(1,$scope.itemsPerPage,displayAlertsParam);
	$scope.getAllAlerts=function(){
		$scope.refreshGrid(1,$scope.itemsPerPage,"all") ;
		displayAlertsParam="all";
		$scope.allAlertsSelected=true;
		$scope.previousAlertsSelected=false;
		$scope.upcomingAlertsSelected=false;
	}
	$scope.getPreviousAlerts=function(){
		$scope.refreshGrid(1,$scope.itemsPerPage,"previous") ;
		displayAlertsParam="previous";
		$scope.allAlertsSelected=false;
		$scope.previousAlertsSelected=true;
		$scope.upcomingAlertsSelected=false;
	}
	$scope.getUpComingAlerts=function(){
		$scope.refreshGrid(1,$scope.itemsPerPage,"upComing") ;
		displayAlertsParam="upComing";
		$scope.allAlertsSelected=false;
		$scope.previousAlertsSelected=false;
		$scope.upcomingAlertsSelected=true;
	}
	
	
		
	
	/***	refresh function ***/

	
	/***	grid initialization 	***/
	$scope.columnDefs = [
			{
				field: 'company.shortName',
				displayName: 'Company',
			    headerCellLabel : 'Company',
			    type : 'string',
			    minWidth:'120'
			},
			{
				field: 'type.value',
				displayName: 'Type',
	       	 	headerCellLabel : 'Type',
	       	 	type : 'string',
	       	 	minWidth:'100'
	        },
	        {
	       	 	field: 'fund.name',
	       	 	displayName: 'Fund',
	       	 	headerCellLabel : 'Fund',
	       	 	type : 'string',
	       	 	minWidth:'120'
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
	       	 	minWidth:'120',
		        cellFilter: 'htmlToPlaintext',
	        },
	        {
	       	 	field: 'reminderBefore',
	       	 	headerCellLabel : 'Reminder before',
	       	 	type : 'number',
	       	 	minWidth:'150'
	        }
		];
	
	
	$scope.options = { 
     		edit : function(entity){
     			if($scope.hasAddAlertsPermission){
     				$scope.addAlert(entity) ;
     			}else{
     				var message="Sorry you do not have permission to edit alerts";
    				var popupType = popupTypesEnum.WARNING;
        			var modalInstance = $uibModal.open({
        				templateUrl: 'alertPortfolioList.html',
        				backdrop : false,
        				windowClass: 'modal-1',
        				controller :  'alertPortfolioListController',
        				resolve :{
        					message:function(){
        						return message;
        					},
        					popupType: function(){
        						return popupType;
        					},
        				}
        			});
     			}
     		},
     		add: function() {
     			$scope.addAlert();
			},
			remove : function(row){
				var message="Do you really want to delete this Alert ?";
				var popupType = popupTypesEnum.CONFIRMATION;
    			var modalInstance = $uibModal.open({
    				templateUrl: 'alertPortfolioList.html',
    				backdrop : false,
    				windowClass: 'modal-1',
    				controller :  'alertPortfolioListController',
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
    				portfolioFactory.removeAlert(row.id).then(function(data){
    				$scope.refreshGrid($scope.currentPage,$scope.itemsPerPage) ;
    				})
    			})
				
			},
			scrollable:true,
    		title : "alerts" , 
    		content : "alert",
			withFixedHeader: true,

     };
	
	/***	initialize filter with parameter	***/
	portfolioFactory.getAlertFilterParmeters().then(function(data){
		$scope.alertParam = data;
		
	});
	
	$scope.getAlertParameters = function(){
		$scope.filterElement = !$scope.filterElement  ;
	}
	
	$scope.filterResult = function(itemsPerPage){
		$scope.isDataFiltered = true;
		$scope.initialFilter.startDate = $scope.filter.startDate;
		$scope.initialFilter.endDate = $scope.filter.endDate;
		$scope.initialFilter.companies = $scope.filter.companies;
		$scope.initialFilter.types = $scope.filter.types;
		$scope.initialFilter.funds = $scope.filter.funds;
		$scope.initialFilter.locations = $scope.filter.locations;
		$scope.loaderPage = true ;
		portfolioFactory.getFilteredAlerts($scope.initialFilter,1,itemsPerPage).then(function(data){
			
			$scope.data = data.results ;
				
			/***	impacts grid initialization	***/
			$scope.paginationOptions={
					totalItems: data.count,
					getPage:function(newPage,pageSize){
						$scope.loaderPage = true ;
						portfolioFactory.getFilteredAlerts($scope.initialFilter,newPage,$scope.paginationOptions.itemsPerPage).then(function(pageData){
								
							$scope.data = pageData.results ;
							
							$scope.loaderPage = false ;
						},function(error){
							console.log(error);
						});
					},
					itemsPerPage : itemsPerPage
			};
				
			$scope.showGrid=true ;
			$scope.loaderPage = false ;
				
		});
	}

	$scope.resetFilter = function(){
		$scope.filter = {
				'companies' : [],
				'types' : undefined,
				'startDate' : undefined,
				'endDate' : undefined,
		}}
	/** Add Alerts Modal **/
	$scope.addAlert = function(alertToEdit){
			var modalInstance = $uibModal.open({
				templateUrl: 'addAlert.html',
				backdrop : false,
				windowClass: 'modal-1',
				controller : 'addAlertController',
				resolve : {
					dealId : function(){
						return -1 ;
					},
		        alertToEdit : function(){
		        	return angular.copy(alertToEdit) ;
		        }
				},
			});
			modalInstance.result.then(function(result){
				if(result){
					$scope.refreshGrid(1,$scope.itemsPerPage) ;
					NotificationMsg.successMsg('Success','The alert was successfully saved');
				}
			})	
    }

	$scope.refreshFundParameters = function(word){
		$scope.funds =[];
		if(word){
			$scope.showFundyLoader = true;
			africinvestFactory.getFoundFunds(word).then(function(data){
				$scope.funds = data;
				$timeout(function(){
					$scope.showFundyLoader = false ;
				},1500);
			})
		}
	} 
	
	$scope.refreshCompaniesParameters = function(word){
		$scope.funds =[];
		if(word){
			$scope.showSecondFundyLoader = true;
			africinvestFactory.getFoundCompanies(word).then(function(data){
				$scope.companies = data;
				$timeout(function(){
					$scope.showSecondFundyLoader = false ;
				},1500);
			})
		}
	} 
	
	
});