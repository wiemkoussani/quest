app.controller('financialsController', function($scope,Indicators,Portfolio,$uibModal,$timeout,RedirectionFactory,NotificationMsg,$location,AfricinvestEntity){
	$scope.filterElement = false ;
	$scope.showLastLevelSector=false;
	$scope.showPercentage=false;
	var portfolioFactory = new Portfolio();	
	var africinvestFactory = new AfricinvestEntity();
	$scope.comparator = {}
	$scope.years  = [];
	$scope.option = false;
	$scope.showGrid = false ;
	$scope.indicators = Indicators.getIndicators();
	$scope.financialAnalysis = {sectors : [], countries : [], companies : [], years : [], quarter : [], financialSector : [], financialStatus : undefined}
	$scope.analysis = {sectors : [], countries : [], companies : [], years : [], quarter : [], financialSector : [], financialStatus : undefined}
	$scope.getYears = function(){
		var year = new Date()
		year = year.getFullYear();
		for(var i=1970; i<=year;i++ ){
			$scope.years.push(i);
		}
	}
	$scope.getYears();
	$scope.quarter = ['Q1','Q2','Q3','Q4'];
	$scope.period  = ['Quarter','Annual'];
	var getComparatorId = function(){
		var params = $location.search();
		if(params && params.comparatorId){
			return params.comparatorId;
		}
		return null;
	};
	$scope.getParameters = function(){
		$scope.filterElement = !$scope.filterElement  ;
		portfolioFactory.getFinancialsParameters().then(function(data){
			$scope.param = data;
			$scope.comparatorId = getComparatorId();
			if($scope.comparatorId){
				portfolioFactory.getFinancialComparatorById($scope.comparatorId).then(function(data){
					$scope.financialAnalysis.sectors = [...data.sectorsGICS];
					$scope.financialAnalysis.financialSector = [...data.financialSectors];
					$scope.financialAnalysis.countries = [...data.countries];
					$scope.financialAnalysis.companies = [...data.companies];
					$scope.financialAnalysis.financialStatus = data.financialStatus;
					$scope.comparator = data;
					$scope.refreshGrid(true);
				})
			}else{
				$scope.refreshGrid(false);
			}
		})
	}

	$scope.refreshGrid = function(start){
		$scope.loaderPage = true ;
		
		for(var i = 0; i < $scope.financialAnalysis.sectors.length ; i++){
			$scope.analysis.sectors.push($scope.financialAnalysis.sectors[i].id);
		}
		if(start){
			if($scope.financialAnalysis.financialSector.length == 0){
				$scope.analysis.financialSector.push("banking");
				$scope.analysis.financialSector.push("classic");
				$scope.analysis.financialSector.push("insurance");
			}else{
				for(var i = 0; i < $scope.financialAnalysis.financialSector.length ; i++){
					$scope.analysis.financialSector.push($scope.financialAnalysis.financialSector[i].value);
				}
			}
			
		}
		for(var i = 0; i < $scope.financialAnalysis.countries.length ; i++){
			$scope.analysis.countries.push($scope.financialAnalysis.countries[i].id);
		}
		for(var i = 0; i < $scope.financialAnalysis.companies.length ; i++){
			$scope.analysis.companies.push($scope.financialAnalysis.companies[i].id);
		}
		$scope.analysis.financialStatus = $scope.financialAnalysis.financialStatus;
		portfolioFactory. getFinancials($scope.analysis).then(function(data){
			$scope.data = data;
			$scope.option = true;
			$scope.analysis = {sectors : [], countries : [], companies : [], years : [], quarter : [], financialSector : [], financialStatus : undefined}
			$scope.loaderPage = false ;
			if($scope.data.length > 0){
				$scope.showGrid = true ;
			}
    	});
		$scope.data =[];
	}
	
	
	/***	send upper content	***/
	$scope.test = function  (requestedVal) {
		console.log(requestedVal);
	} 
	
	$scope.goToAllFanancialComparators = function(){
		RedirectionFactory.redirectToAllFinancialComparator();
	}
	
	/********Comparison Save and get*******************************************************************************************/ 
	   $scope.saveComparatorParameters = function(listComparatorDowner){
		   var comparatorParam = { name : undefined,sectorsGICS : [], countries : [], companies : [], financialSectors : [], financialStatus : undefined, financialComparisonParameters : []};
		   if($scope.comparator){
			   comparatorParam = $scope.comparator;
		   }
		   comparatorParam.sectorsGICS = [...$scope.financialAnalysis.sectors];
		   comparatorParam.companies = [...$scope.financialAnalysis.companies];
		   comparatorParam.countries = [...$scope.financialAnalysis.countries];
		   comparatorParam.financialSectors = [...$scope.financialAnalysis.financialSector];
		   comparatorParam.financialStatus = $scope.financialAnalysis.financialStatus;
		   comparatorParam.financialComparisonParameters = [...listComparatorDowner];
		   var modalInstance = $uibModal.open({
		        templateUrl: 'addFinancial.html',
		        backdrop : false,
		        windowClass: 'modal-1',
		        controller : 'addFinancialController',
		        resolve : {
			        name : function(){
			        	if($scope.comparator.name)
			        		return $scope.comparator.name ;
			        	else
			        		return null;
			        }
		        }
			});
			
			modalInstance.result.then(function(result){
				if(result){
					comparatorParam.name = result;
					portfolioFactory.saveComparatorParameters(comparatorParam).then(function(data){
						$scope.goToAllFanancialComparators();
					});
				}
			})
		}
	$scope.getComparatorParameters = function(){
		portfolioFactory.getComparatorParameters($scope.id);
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
	/******/

});