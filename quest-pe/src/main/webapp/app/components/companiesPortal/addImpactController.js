app.controller("addImpactController",function($scope,Companies,RedirectionCompaniesPortalFactory,$location,NotificationMsg){
/** Initialization **/
	
	var companyFactory = new Companies();
	$scope.template = 'impactClassic.html' ;
	/** Get Fund Url Params**/
	$scope.getId = function(){
		var params = $location.search();
		if(params && params.id){
			return Number(params.id);
		}
		return null;
	};
	$scope.dealId = $scope.getId() ;
	
	/** Get impactId Url Params**/
	$scope.getImpactId = function(){
		var params = $location.search();
		if(params && params.impactId){
			return params.impactId;
		}
		return null;
	};
	$scope.dealId = $scope.getId();
	$scope.idImpact =  $scope.getImpactId();
	companyFactory.getFinancialAndImpactParameters().then(function(data){
		$scope.financialParameters = data;
	})
	
	$scope.idImpact = $scope.getImpactId();
	$scope.years  = [];
	$scope.getYears = function(){
		var year = new Date()
		year = year.getFullYear();
		for(var i=1970; i<=year;i++ ){
			$scope.years.push(i);
		}
	}
	$scope.getYears(); 
	
	$scope.impactData = {};
	
	if($scope.idImpact != null){
		companyFactory.getImpactById($scope.idImpact).then(function(data){
			$scope.impactData = data;
			$scope.changeTemplate($scope.impactData.financialSector.value);
			$scope.loaderPage = true ; 
			if($scope.impactData.financialSector.value.toLowerCase()  == 'banking'){
				companyFactory.getImpactBankingById($scope.idImpact).then(function(data){
					data.company = $scope.impactData.company;
					$scope.impactData = data;
					$scope.loaderPage = false ;
				})
			}else if($scope.impactData.financialSector.value.toLowerCase()  == 'insurance'){
				companyFactory.getImpactInsuranceById($scope.idImpact).then(function(data){
					data.company = $scope.impactData.company;
					$scope.impactData = data;
					$scope.loaderPage = false ;
				})
			}else if($scope.impactData.financialSector.value.toLowerCase()  == 'classic'){
				companyFactory.getImpactClassicById($scope.idImpact).then(function(data){
					data.company = $scope.impactData.company;
					$scope.impactData = data;
					$scope.loaderPage = false ;
				})
			}
		})
	}else{
		companyFactory.getCompanyName($scope.dealId).then(function(data){
			$scope.impactData.company = data;
		})
	}
	
	$scope.changeModel = function(year) {
		$scope.impactData.year = year ;
	}
	
	$scope.changeTemplate = function(sector) {
		if(sector.toLowerCase() == 'banking'){
			$scope.template = "impactBanking.html" ;
		}
		else if(sector.toLowerCase() == 'insurance'){
			$scope.template = 'impactInsurance.html' ;
		}
		else if(sector.toLowerCase() == 'classic'){
			$scope.template = 'impactClassic.html' ;
		}
	}
	
	$scope.refresh = function(entity){
		RedirectionCompaniesPortalFactory.redirectToEditImpactPage($scope.dealId,entity.id);
	},
	
	$scope.save = function(){
		$scope.loaderPage = true ;
		if($scope.impactData.financialSector.value.toLowerCase()  == 'banking'){
			companyFactory.saveImpactBanking($scope.impactData).then(function(data){
				$scope.impactData = data ;
				$scope.loaderPage = false ;
				$scope.refresh(data);
				NotificationMsg.successMsg('Success','Financial Banking was successfully saved');
			})
		}
		else if($scope.impactData.financialSector.value.toLowerCase()  == 'insurance'){
			companyFactory.saveImpactInsurance($scope.impactData).then(function(data){
				$scope.impactData = data ; 
				$scope.loaderPage = false ;
				$scope.refresh(data);
				NotificationMsg.successMsg('Success','Financial Insurance was successfully saved');
			})
		}
		else if($scope.impactData.financialSector.value.toLowerCase()  == 'classic'){
			companyFactory.saveImpactClassic($scope.impactData).then(function(data){
				$scope.impactData = data ; 
				$scope.loaderPage = false ;
				$scope.refresh(data);
				NotificationMsg.successMsg('Success','Classic Financial was successfully saved');
			})
		}
		
	}
	
})