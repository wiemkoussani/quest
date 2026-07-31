app.controller('impactController', function($scope,Company,Portfolio,$timeout,$uibModal,RedirectionFactory,Impact,ROOT,AfricinvestEntity){
	var companyFactory = new Company();
	var impactFactory = new Impact();
	$scope.showLastLevelCountry=false;
	$scope.filterElement = false ;
	var africinvestFactory = new AfricinvestEntity();
	var portfolioFactory = new Portfolio();
	$scope.itemsPerPage = 20;$scope.filterElement = false;
	var currentPage=1;
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	
	$scope.filter = {
			companies : [],
			firstYear : undefined,
			lastYear : undefined,
			locations : [],
			fund : []
	}
	$scope.initialFilter = {
			companies : [],
			firstYear : undefined,
			lastYear : undefined,
			locations : [],
			fund : []
	}
	
	
	/*** Sort ***/
	var sortCategoriesMap = {
			creationDate: "Default sort",
			"company.shortName": "Company Name",
	};
	$scope.sortCategories = ["creationDate","company.shortName"];
	$scope.displayParam = function(param){
		return sortCategoriesMap[param];
	}
	
	/***/
	
	/***	refresh related to in filter ***/
	$scope.fundParameters= [] ;
	$scope.years  = [];
	$scope.getYears = function(){
		var year = 2027;
		for(var i=1970; i<=year;i++ ){
			$scope.years.push(i);
		}
	}
	$scope.getYears();
	
	$scope.showGrid = false ;
	$scope.refreshGrid = function(page,itemsPerPage,sortParam){
		$scope.loaderPage = true ;
		
		portfolioFactory.getImpacts(page,itemsPerPage,sortParam).then(function(data){
			$scope.data = data.results;
		
    		/***	define pagination option 	***/
    		$scope.paginationOptions={
    				totalItems: data.count,
    				getPage:function(newPage,pageSize){
    					currentPage=newPage;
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
				field: 'company.shortName',
				displayName:'Company',
			    headerCellLabel : 'Company',
			    type : 'string',
			    minWidth:'110'
			},
			{
				field: 'financialSector.value',
				displayName:'Type',
			    headerCellLabel : 'Type',
			    type : 'string',
			    minWidth:'110'
			},
			{
				field: 'year',
			    headerCellLabel : 'Year',
			    type : 'string',
			    minWidth:'110'
			},
			{
				field: 'currency.name',
				displayName:'Currency',
			    headerCellLabel : 'Currency',
			    type : 'string',
			    minWidth:'110'
			},
		];
	
	
	$scope.options = { 
     		edit : function(entity){
     			RedirectionFactory.redirectToEditImpactPage(-1,entity.id);
     		},
     		add: function () {
			},
			remove : function(row){
				var message="Do you really want to delete this Impact ?";
				var popupType = popupTypesEnum.CONFIRMATION;
				var modalInstance = $uibModal.open({
		    		templateUrl: 'alertPortfolioList.html',
		    		backdrop : false,
		    		windowClass: 'modal-1',
		    		controller : 'alertPortfolioListController',
		    		resolve :{
		    			message:function(){
		    				return message;
		    			},
		    			popupType:function(){
		    				return popupType;
		    			}
		    		}
		    	});
				modalInstance.result.then(function(){
					companyFactory.removeImpact(row.id).then(function(){
						//$scope.refresh();
						$scope.refreshGrid(currentPage,$scope.itemsPerPage);
					});
				});
    		},
			
			scrollable:true,
			title : "impacts",
			content: "impact",
			withFixedHeader:true
     };
	/***	initialize filter with parameter	***/
	impactFactory.getimpactFilterParmeters().then(function(data){
		$scope.impactParam = data;
		
	});
	
	$scope.getimpactParameters = function(){
		$scope.filterElement = !$scope.filterElement  ;
	}
	
	/***	refresh employed by list in filter	****/
	$scope.companiesParameters = [] ;
	
	$scope.refreshcompaniesParameters = function(word){
		$scope.companiesParameters = [];
		if(word){
			$scope.companiesLoader = true ;
			africinvestEntityFactory.getFoundInvestorsCompaniesOtherCompanies(word).then(function(data){
				$scope.companiesParameters= data ; 
				$timeout(function(){
					$scope.companiesLoader = false ;
				},1500);
			})
		}
	}
	
	$scope.refreshcompaniesParameters = function(word){
		$scope.companiesParameters = [];
		if(word){
			$scope.companiesLoader = true ;
			africinvestEntityFactory.getFoundInvestorsCompaniesOtherCompanies(word).then(function(data){
				$scope.companiesParameters= data ; 
				$timeout(function(){
					$scope.companiesLoader = false ;
				},1500);
			})
		}
	}
	/*** Sort ***/
	
	$scope.displayParam = function(param){
		return sortCategoriesMap[param];
	}
	
	/***/
	
	/***	refresh related to in filter ***/
	$scope.fundParameters= [] ;
	$scope.companiesParameters = [] ;
	
	$scope.showGrid=false ;
	$scope.filterResult = function(itemsPerPage){
		$scope.isDataFiltered = true;
		$scope.initialFilter.firstYear = $scope.filter.firstYear;
		$scope.initialFilter.lastYear = $scope.filter.lastYear;
		$scope.initialFilter.companies = $scope.filter.companies;
		$scope.initialFilter.fund = $scope.filter.fund;
		$scope.initialFilter.locations = $scope.filter.locations;
		$scope.loaderPage = true ;
		impactFactory.getFilteredImpacts($scope.initialFilter,1,itemsPerPage).then(function(data){
			
			$scope.data = data.results ;
				
			/***	impacts grid initialization	***/
			$scope.paginationOptions={
					totalItems: data.count,
					getPage:function(newPage,pageSize){
						$scope.loaderPage = true ;
						impactFactory.getFilteredImpacts($scope.initialFilter,newPage,$scope.paginationOptions.itemsPerPage).then(function(pageData){
								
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
				'firstYear' : undefined,
				'lastYear' : undefined,
				'locations' : [],
				'fund' : []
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
	
	  $scope.showGrid=false ;
		var refresh = function(page,itemsPerPage,sortParam) {
			$scope.isDataFiltered = false;
			$scope.loaderPage = true;
				portfolioFactory.getImpacts(page,itemsPerPage,sortParam).then(function(data){
					
					$scope.data = [] ;
					angular.forEach(data.results, function(item){
						var modifiedDeal = item;
						modifiedDeal.totalDealSize = 0;
						modifiedDeal.funds = [] ;
						if(item.investmentEntities){
			    			if(item.investmentEntities.firstInvestment){
			    				modifiedDeal.totalDealSize += item.investmentEntities.firstInvestment.investmentSize;
			    				modifiedDeal.funds.push(item.investmentEntities.firstInvestment.investmentEntity) ;
			    			}
			    			if(item.investmentEntities.secondInvestment){
			    				modifiedDeal.totalDealSize += item.investmentEntities.secondInvestment.investmentSize;
			    				modifiedDeal.funds.push(item.investmentEntities.secondInvestment.investmentEntity);
			    			}
						}
						$scope.data.push(modifiedDeal);
					});
					$scope.paginationOptions={
							totalItems: data.count,
							getPage:function(newPage,pageSize){
								refresh(newPage,$scope.paginationOptions.itemsPerPage,sortParam);
							},
							itemsPerPage : itemsPerPage,
							sortParam : sortParam
					}
					$scope.loaderPage = false;
					$scope.showGrid=true ;
				})
		}
	
	$scope.sort = function(){
		$scope.showGrid=false ;
		refresh(1,$scope.itemsPerPage,$scope.filter.sortParam);
	}

});