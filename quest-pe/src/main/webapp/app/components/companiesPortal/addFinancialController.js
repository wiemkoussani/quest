app.controller("addFinancialController",function($scope,Companies,$window,$document,$timeout,NotificationMsg,$location,RedirectionCompaniesPortalFactory){
	/** Initialization **/
	
	var companyFactory = new Companies();
	
	/** Get Fund Url Params**/
	$scope.getId = function(){
		var params = $location.search();
		if(params && params.id){
			return Number(params.id);
		}
		return null;
	};
	$scope.dealId = $scope.getId();
	$scope.isClassic = false;
	
	/** Get financialId Url Params**/
	$scope.getFinancialId = function(){
		var params = $location.search();
		if(params && params.financialId){
			return params.financialId;
		}
		return null;
	};
	$scope.idFinancial =  $scope.getFinancialId();
	companyFactory.getFinancialAndImpactParameters().then(function(data){
		$scope.financialParameters = data;
	})
	$scope.disabled = false;
	$scope.years  = [];
	$scope.getYears = function(){
		var year = new Date()
		year = year.getFullYear();
		for(var i=1970; i<=year;i++ ){
			$scope.years.push(i);
		}
	}
	$scope.getYears(); 
	
	$scope.financials = {};
	$scope.financials.consolidated = false;
	
	if($scope.idFinancial != null){
		$scope.loaderPage = true ; 
		companyFactory.getFinancialById($scope.idFinancial).then(function(data){
			$scope.financials = data;
			$scope.changeTemplate($scope.financials.financialSector.value);
			if($scope.financials.financialSector.value.toLowerCase()  == 'banking'){
				companyFactory.getFinancialBankingById($scope.idFinancial).then(function(data){
					$scope.financials = data;
					$scope.disabled = ($scope.financials.period == 'Annual');
					$scope.loaderPage = false ;
				})
			}else if($scope.financials.financialSector.value.toLowerCase()  == 'insurance'){
				companyFactory.getFinancialInsuranceById($scope.idFinancial).then(function(data){
					$scope.financials = data;
					$scope.disabled = ($scope.financials.period == 'Annual');
					$scope.loaderPage = false ;
				})
			}else if($scope.financials.financialSector.value.toLowerCase()  == 'classic'){
				companyFactory.getFinancialClassicById($scope.idFinancial).then(function(data){
					$scope.financials = data;
					$scope.disabled = ($scope.financials.period == 'Annual');
					$scope.loaderPage = false ;
				})
			}
		})
	}
	
	$scope.changeModel = function(year) {
		$scope.financials.year = year ;
	}
	
	$scope.isDisabled = function(period) {
		$scope.disabled = (period == 'Annual');
		$scope.financials.quarter = undefined ;
	}
	
	$scope.changeTemplate = function(sector,form) {
		if(sector){
		if(sector.toLowerCase() == 'banking'){
			$scope.isClassic = false;
			$scope.template = "financialBanking.html" ;
			$scope.header = "bankingHeader.html";
		}
		else if(sector.toLowerCase() == 'insurance'){
			$scope.isClassic = false;
			$scope.template = 'financialInsurance.html' ;
			$scope.header = "insuranceHeader.html";
		}
		else if(sector.toLowerCase() == 'classic'){
			$scope.isClassic = true;
			if(form){
				$scope.template = 'ReducedFinancialClassic.html' ;
				$scope.header = "classicHeader.html";
			}else{
				$scope.template = 'classicFinancials.html' ;
				$scope.header = "classicHeader.html";
			}
		}
		}
		
	}
	
	/***	Scroll between accordions ***/
	var container = angular.element($window) ;
	$scope.scrollToOffset = 78 ;
	container.bind("scroll",function(){
		if (this.pageYOffset >100)			
			angular.element(".header-navigation").addClass("fixed-header-nav");
		else {			
			angular.element(".header-navigation").removeClass("fixed-header-nav").removeClass("full-header");  
			$scope.scrollToOffset = 78 ;
		}
	});
	
	$scope.scrollToContainer =  function(){
		if($document.scrollTop() > 100)
			$scope.scrollToOffset = 35 ;
	};
	
	$scope.refresh = function(entity){
		RedirectionCompaniesPortalFactory.redirectToEditFinancialPage($scope.dealId,entity.id);
	}
	
	$scope.disabled = ($scope.financials.quarter == 'Annual');
	
	$scope.save = function(){
		$scope.loaderPage = true ;
		if($scope.financials.financialSector.value.toLowerCase()  == 'banking'){
				companyFactory.saveFinancialBanking($scope.dealId,$scope.financials).then(function(data){
					$scope.financials = data;	
					$scope.refresh(data);
					NotificationMsg.successMsg('Success','Financial Banking was successfully saved');
					$scope.loaderPage = false ;
				})
		}
		else if($scope.financials.financialSector.value.toLowerCase()  == 'insurance'){
				companyFactory.saveFinancialInsurance($scope.dealId,$scope.financials).then(function(data){
					$scope.financials = data;
					$scope.refresh(data);
					NotificationMsg.successMsg('Success','Financial Insurance was successfully saved');
					$scope.loaderPage = false ;
				})
		}
		else if($scope.financials.financialSector.value.toLowerCase()  == 'classic'){
				companyFactory.saveFinancialClassic($scope.dealId,$scope.financials).then(function(data){
					$scope.financials = data;
					$scope.refresh(data);
					NotificationMsg.successMsg('Success','Classic Financial was successfully saved');
					$scope.loaderPage = false ;
			})
		}
		
	}
	
})