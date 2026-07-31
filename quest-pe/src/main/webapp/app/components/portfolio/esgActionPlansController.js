app.controller('esgActionPlansController', function($scope,$timeout,$uibModal,$window,Portfolio,NotificationMsg,AfricinvestEntity){
	/***	initialize grid	Contacts ***/
	$scope.showLastLevelCountry=false;
	var portfolioFactory = new Portfolio();	
	var africinvestFactory = new AfricinvestEntity();
	$scope.itemsPerPage = 20;
	$scope.isDataFiltered = false;
	$scope.filterDto = {companies : [], funds : [],countries : [],severityList : [],completionIndicatorList:[]};
	$scope.filter = {companies : [], funds : [],countries : [],severityList : [],completionIndicatorList:[]};
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	
	/*** Sort ***/
	var sortCategoriesMap = {
			"plannedStartDate": "Default sort",
			"company.name": "Company",
	};
	$scope.sortParam = {};
	$scope.sortCategories = ["plannedStartDate","company.name"];
	$scope.displayParam = function(param){
		return sortCategoriesMap[param];
	}
	
	
	$scope.hasAddActionPlansPermission = false;
	$scope.hasExportActionPlansPermission = false;
	$scope.roles=[];
	$scope.roles=JSON.parse($window.sessionStorage.getItem('roles'));
	if($scope.roles==null){
		$scope.roles=JSON.parse(localStorage.getItem('roles'));
	}
	for(var i = 0; i<$scope.roles.length;i++){
		if($scope.roles[i]=="addActionPlan"){
			$scope.hasAddActionPlansPermission=true;
		}
		if($scope.roles[i]=="exportActionPlansToExcel"){
			$scope.hasExportActionPlansPermission=true;
		}
	}
	
	/****/
	$scope.showGrid = false ; 
	$scope.refreshGrid = function(page,itemsPerPage,sortParam){
		$scope.showGrid = false ;
		$scope.loaderPage = true ;
		$scope.isDataFiltered = false;
		portfolioFactory.getActionPlans(page,itemsPerPage,sortParam).then(function(data){
			$scope.data = data.results;
    		/***	define pagination option 	***/
    		$scope.paginationOptions={
    				totalItems: data.count,
    				getPage:function(newPage,pageSize){
    					$scope.currentPage = newPage;
    					$scope.refreshGrid(newPage,$scope.paginationOptions.itemsPerPage,sortParam) ;
    				},
    				itemsPerPage : itemsPerPage
    		};
    		
    		$scope.loaderPage = false ;
    		$scope.showGrid = true ; 
    	});
	}
	$scope.refreshGrid(1,$scope.itemsPerPage,$scope.sortParam.value);
	$scope.columnDefs = [
	{
		field: 'company.shortName',
		displayName:'Company Name',
	    headerCellLabel : 'Company Name',
	    type : 'string',
	    minWidth:'140'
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
		minWidth: '150',
		cellFilter:'htmlToPlaintext'
	},
	{
		field : 'deliverabe',
		headerCellLabel :'Deliverabe',
		displayName:'Deliverabe',
		minWidth:'120',
		cellFilter:'htmlToPlaintext'
	},
	{
		field : 'severity.value',
		displayName:'Severity',
		headerCellLabel :'Severity',
		minWidth: '100'
	},
	{
		field : 'progress',
		headerCellLabel :'Progress',
		minWidth:'100'
	},
	{
		field : 'responsible.name',
		displayName:'Responsible',
		headerCellLabel :'Responsible',
		minWidth:'120'
	},
	{
		field : 'completionIndicator.value',
		displayName:'Completion indicator',
		headerCellLabel :'Completion indicator',
		minWidth:'170'
	},
	{
		field : 'plannedStartDate',
    	type: 'date',
    	cellFilter: 'date:\'dd/MM/yyyy\'',
		headerCellLabel :'Planned Start Date',
		minWidth:'155'
	},
	{
		field : 'plannedCompletionDate',
    	type: 'date',
    	cellFilter: 'date:\'dd/MM/yyyy\'',
		headerCellLabel :'Planned Completion Date',
		minWidth:'185'
	},
	{
		field : 'reviewDate',
    	type: 'date',
    	cellFilter: 'date:\'dd/MM/yyyy\'',
		headerCellLabel :'Last Review Date',
		minWidth:'145'
	},
	{
		field : 'comment',
		headerCellLabel :'Comment',
		minWidth:'110',
		cellFilter:'htmlToPlaintext'
	}
 ];
	$scope.options = { 
     		edit : function(entity){
     			
     			if($scope.hasAddActionPlansPermission){
     				$scope.addActionPlan(entity) ;
     			}else{
     				var message="Sorry you do not have permission to edit action plans";
					var popupType = popupTypesEnum.WARNING;
	    			var modalInstance = $uibModal.open({
	    				templateUrl: 'alertPortfolioList.html',
	    				backdrop : false,
	    				windowClass: 'modal-1',
	    				controller : 'alertPortfolioListController',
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
     		add : function () {
     			
     		},
     		remove : function(row){
				var message="Do you really want to delete this Action Plan ?";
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
    				portfolioFactory.removeActionPlan(row.id).then(function(data){
    				$scope.refreshGrid($scope.currentPage,$scope.itemsPerPage,$scope.sortParam.value) ;
    				})
    			})
				
			},
     		scrollable: true,
     		title : "action plans",
     		withFixedHeader: true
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
					//$scope.refreshGrid() ;
					$scope.refreshGrid(1,$scope.itemsPerPage,$scope.sortParam.value);
					NotificationMsg.successMsg('Success','Action plan was successfully saved');
				}
			})
		}
	
	$scope.exportData = function(){
			$scope.loaderPage = true ;
	    	portfolioFactory.exportAllActionPlan().then(function(data){
	    		var url = "/africinvest-erp/rest/erp/files/download/" + data.id;
	    		window.location.href = url;
	    		$scope.loaderPage = false ;
	    	})
    }
	
	$scope.getActionPlanParameters = function(){
		$scope.filterElement = !$scope.filterElement;
		portfolioFactory.getActionPlanParameters().then(function(data){
			$scope.filterParameters = data;
		})
	}
	
	//***	refresh funds 	****
	$scope.refreshFundParameters = function(word){
		$scope.funds =[];
		if(word){
			$scope.showSpinner = true ;
			africinvestFactory.getFoundFunds(word).then(function(data){
				$scope.funds = data;
				$timeout(function(){
					$scope.showSpinner = false ;
				},1500);
			})
		}
	} 
	
	//***	refresh company 	****
	$scope.refreshCompanyParameters = function(word){
		$scope.companies =[];
		if(word){
			$scope.showCompanySpinner = true ;
			africinvestFactory.getFoundCompanies(word).then(function(data){
				$scope.companies = data;
				$timeout(function(){
					$scope.showCompanySpinner = false ;
				},1500);
			})
		}
	} 
	
	$scope.showGrid=false ;
	$scope.filterResult = function(page,itemsPerPage){
		$scope.isDataFiltered = true;
		$scope.filterDto = {companies : [], funds : [],countries : [],severityList : [],completionIndicatorList:[]};
		for(var i = 0;i < $scope.filter.countries.length; i ++){
			$scope.filterDto.countries.push($scope.filter.countries[i].id);
		}
		for(var i = 0;i < $scope.filter.companies.length; i ++){
			$scope.filterDto.companies.push($scope.filter.companies[i].id);
		}
		for(var i = 0;i < $scope.filter.funds.length; i ++){
			$scope.filterDto.funds.push($scope.filter.funds[i].id);
		}
		for(var i = 0;i < $scope.filter.completionIndicatorList.length; i ++){
			$scope.filterDto.completionIndicatorList.push($scope.filter.completionIndicatorList[i].id);
		}
		for(var i = 0;i < $scope.filter.severityList.length; i ++){
			$scope.filterDto.severityList.push($scope.filter.severityList[i].id);
		}
		$scope.loaderPage = true ;
		portfolioFactory.getFilteredActionPlan($scope.filterDto,page,itemsPerPage).then(function(data){
			$scope.data = data.results ;
			
			/***	contacts grid initialization	***/
			$scope.paginationOptions={
					totalItems: data.count,
					getPage:function(newPage,pageSize){
						$scope.loaderPage = true ;
						portfolioFactory.getFilteredActionPlan($scope.filterDto,newPage,$scope.paginationOptions.itemsPerPage).then(function(pageData){
								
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
		})
		
	}
	
	$scope.resetFilter = function(){
		$scope.filter  = {companies : [], funds : [],countries : [],severityList : [],completionIndicatorList:[]};
		$scope.filterDto = {companies : [], funds : [],countries : [],severityList : [],completionIndicatorList:[]};
	}
	
	$scope.sort = function(){
		$scope.showGrid=false ;
		$scope.refreshGrid(1,$scope.itemsPerPage,$scope.sortParam.value);
	}
});