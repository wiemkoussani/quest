app.controller('receivablesController', function($scope,$uibModal,$window,Portfolio,NotificationMsg,AfricinvestEntity,$timeout){
	var africinvestFactory = new AfricinvestEntity();
	$scope.displayReceivablesParam="all";
	$scope.allReceivablesSelected=true;
	$scope.showLastLevelCountry=false;
	$scope.previousReceivablesSelected=false;
	$scope.upcomingReceivablesSelected=false;
	$scope.filter = {
			companies : [],
			types : [],
			funds : [],
			locations : [],
			invoiceDate : undefined,
			paymentDate : undefined
	}
	$scope.initialFilter = {
			companies : [],
			types : [],
			funds : [],
			locations : [],
			invoiceDate : undefined,
			paymentDate : undefined
	}
	
	
	$scope.hasAddReceivablePermission = false;
	$scope.roles=[];
	$scope.roles=JSON.parse($window.sessionStorage.getItem('roles'));
	if($scope.roles==null){
		$scope.roles=JSON.parse(localStorage.getItem('roles'));
	}
	for(var i = 0; i<$scope.roles.length;i++){
		if($scope.roles[i]=="addReceivable"){
			$scope.hasAddReceivablePermission=true;
		}
	}
	
	
	$scope.filterElement = false ;
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	var portfolioFactory = new Portfolio();
	$scope.itemsPerPage = 20;
	
	/*** Sort ***/
	var sortCategoriesMap = {
			"invoiceDate": "Default sort",
			"deal.company.name": "Company",
			"fund.shortName": "Fund",
	};
	$scope.sortParam = {};
	$scope.sortCategories = ["invoiceDate","deal.company.name","fund.shortName"];
	$scope.displayParam = function(param){
		return sortCategoriesMap[param];
	}
	
	/****/
	$scope.showGrid = false ; 
	$scope.refreshGrid = function(page,itemsPerPage,sortParam,displayReceivablesParam){
		$scope.loaderPage = true ;
		
		portfolioFactory.getReceivables(page,itemsPerPage,sortParam,displayReceivablesParam).then(function(data){
			$scope.data = data.results;
			
    		
    		/***	define pagination option 	***/
    		$scope.paginationOptions={
    				totalItems: data.count,
    				getPage:function(newPage,pageSize){
    					$scope.currentPage = newPage;
    					$scope.refreshGrid(newPage,$scope.paginationOptions.itemsPerPage,sortParam,$scope.displayReceivablesParam) ;
    				},
    				itemsPerPage : itemsPerPage
    		};
    		$scope.loaderPage = false ;
    		$scope.showGrid = true ; 
    	});
	}
	$scope.refreshGrid(1,$scope.itemsPerPage,$scope.sortParam.value,$scope.displayReceivablesParam);
	
	$scope.getAllReceivables=function(){
		$scope.refreshGrid(1,$scope.itemsPerPage,$scope.sortParam.value,"all") ;
		$scope.displayReceivablesParam="all";
		$scope.allReceivablesSelected=true;
		$scope.previousReceivablesSelected=false;
		$scope.upcomingReceivablesSelected=false;
	}
	$scope.getPreviousReceivables=function(){
		$scope.refreshGrid(1,$scope.itemsPerPage,$scope.sortParam.value,"previous") ;
		$scope.displayReceivablesParam="previous";
		$scope.allReceivablesSelected=false;
		$scope.previousReceivablesSelected=true;
		$scope.upcomingReceivablesSelected=false;
	}
	$scope.getUpComingReceivables=function(){
		$scope.refreshGrid(1,$scope.itemsPerPage,$scope.sortParam.value,"upComing") ;
		$scope.displayReceivablesParam="upComing";
		$scope.allReceivablesSelected=false;
		$scope.previousReceivablesSelected=false;
		$scope.upcomingReceivablesSelected=true;
	}
	/***	initialize filter with parameter	***/
	portfolioFactory.getReceivableFilterParmeters().then(function(data){
		$scope.receivableParam = data;
		
	});

	$scope.getReceivableParameters = function(){
		$scope.filterElement = !$scope.filterElement  ;
	}
	/***	grid initialization 	***/
	$scope.columnDefs = [
        {
       	 field: 'fund.name',
       	 displayName: 'Fund',
       	 headerCellLabel : 'Fund',
       	 type : 'string',
       	 minWidth:'110'
        },
        {
    		field: 'company.shortName',
    	    headerCellLabel : 'Company',
    	    type : 'string',
    	    width:'10%',
    	},
    	{
          	 field: 'type.value',
          	 displayName: 'Type',
          	 headerCellLabel : 'Type',
          	 type : 'string',
          	 minWidth:'110'
        },
        {
       	 field: 'currency.name',
       	 displayName: 'Currency',
       	 headerCellLabel : 'Currency',
       	 type : 'string',
       	 minWidth:'110'
        },
        {
       	 field: 'amount',
       	 headerCellLabel : 'Amount',
       	 type: 'string',
       	 cellTemplate : '<span class="cell-height center-item">'+
 			   	'{{row.entity[col.field] | number}}'+
	    			   '</span>',
	    		minWidth:'100'
        },
        {
       	 field: 'validated',
       	 headerCellLabel : 'Validated',
       	 type : 'string',
       	 minWidth:'110'
        },
        {
       	 field: 'paid',
       	 headerCellLabel : 'Paid',
       	 type : 'string',
       	 minWidth:'100'
        },
        {
       	 field: 'invoiceDate',
       	 headerCellLabel : 'Date invoice',
       	 type: 'date',
       	 cellFilter: 'date:\'dd/MM/yyyy\'',
       	 minWidth:'130'
        },
        {
       	 field: 'paymentDate',
       	 headerCellLabel : 'Date payment',
       	 type: 'date',
       	 cellFilter: 'date:\'dd/MM/yyyy\'',
       	 minWidth:'140'
        },
        {
       	 field: 'description', 
       	 headerCellLabel : 'Description',
       	 type : 'string',
       	 minWidth:'130',
	         cellFilter: 'htmlToPlaintext',
        },
        ];
	
	$scope.options = { 
			edit : function(entity){
				if($scope.hasAddReceivablePermission){
					$scope.addReceive(entity) ;
				}else{
					var message="Sorry you do not have permission to edit receivables";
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
     		add : function () {
     			$scope.addReceive();
     		},
     		remove : function(row){
				var message="Do you really want to delete this Receivable ?";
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
    				portfolioFactory.removeReceivable(row.id).then(function(data){
    				$scope.refreshGrid($scope.currentPage,$scope.itemsPerPage,$scope.sortParam.value) ;
    				})
    			})
			},
     		scrollable:true,
			title : "receivables",
			content: "receivable",
			withFixedHeader: true,
     };
	
	/** Add Alerts Modal **/
	$scope.addReceive  = function(receivableToEdit){
			var modalInstance = $uibModal.open({
		        templateUrl: 'addReceivable.html',
		        backdrop : false,
		        windowClass: 'modal-1',
		        resolve : {
			        dealId : function(){
			        	return -1 ;
			        },
			        receivableToEdit : function(){
			        	return angular.copy(receivableToEdit) ;
			        }
		        },
		        controller : 'addReceivableController'
			});
			
			modalInstance.result.then(function(result){
				if(result){
					$scope.refreshGrid(1,$scope.itemsPerPage) ;
					NotificationMsg.successMsg('Success','The receivable was successfully saved');
				}
			})

    }
	
	$scope.sort = function(){
		$scope.showGrid=false ;
		$scope.refreshGrid(1,$scope.itemsPerPage,$scope.sortParam.value,$scope.displayReceivablesParam);
	}
	
	$scope.filterResult = function(itemsPerPage){
		$scope.isDataFiltered = true;
		$scope.initialFilter.companies = $scope.filter.companies;
		$scope.initialFilter.funds = $scope.filter.funds;
		$scope.initialFilter.locations = $scope.filter.locations;
		$scope.initialFilter.invoiceDate = $scope.filter.invoiceDate;
		$scope.initialFilter.paymentDate = $scope.filter.paymentDate;
		$scope.initialFilter.types = $scope.filter.types;
		$scope.loaderPage = true ;
		portfolioFactory.getFilteredReceivables($scope.initialFilter,1,itemsPerPage).then(function(data){
			
			$scope.data = data.results ;
				
			/***	impacts grid initialization	***/
			$scope.paginationOptions={
					totalItems: data.count,
					getPage:function(newPage,pageSize){
						$scope.loaderPage = true ;
						portfolioFactory.getFilteredReceivables($scope.initialFilter,newPage,$scope.paginationOptions.itemsPerPage).then(function(pageData){
								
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
				'types' : [],
				'funds' : [],
				'locations' : [],
				'invoiceDate' : undefined,
				'paymentDate' : undefined
		}}
	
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