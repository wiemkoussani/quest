app.controller("investorPortalDealsManagementsController",function($scope,$uibModal,$timeout,$state,CompanyAndDeals,$location,RedirectionPortalFactory){
	/** Initialization **/
	$scope.noSubMenuArrays = ["Investment And Cashflows","Team","Exit Outlook","Checklists"] ;
	$scope.principalMenu = true ;
	$scope.profileMenu = false ;
	$scope.esgMenu = false ;
	$scope.alertsAndReceivables = false ;
	$scope.financialMenu = false ;
	$scope.openSubMenu = function (menuItem){		
		switch (menuItem) {
			case 'principalMenu': 
				$scope.principalMenu = true ;
				$scope.profileMenu =false ;
				$scope.esgMenu = false ;
		    	$scope.alertsAndReceivables = false ;
		    	$scope.financialMenu = false ;
				break;
			case 'profile':
				$scope.principalMenu = true ;
				$scope.profileMenu =true ;
				$scope.esgMenu = false ;
		    	$scope.alertsAndReceivables = false ;
		    	$scope.financialMenu = false ;
				break;
			case 'esg':
			    $scope.principalMenu = true ;
			    $scope.esgMenu = true ;
			    $scope.profileMenu = false ;
			    $scope.alertsAndReceivables = false ;
			    $scope.financialMenu = false ;
			    break;
			case 'financials' :
			    $scope.principalMenu = true ;
			    $scope.financialMenu = true ;
			    $scope.profileMenu = false ;
			    $scope.alertsAndReceivables = false ;	
			    $scope.esgMenu = false ;
		}
	}
	var dealFactory = new CompanyAndDeals();
	
	/** Active class **/
	$scope.openView = function (item) {
		if($scope.noSubMenuArrays.indexOf(item) > -1) {
			$scope.openSubMenu('principalMenu');
		}
		$scope.selected = item ; 
	}
	$scope.isActive = function(item) {
		return $scope.selected === item;
	}
	
	$scope.getCurrentState = function () {
		var currentUrlArray = $state.$current.url.source.split("/") ;	
		
		if ($state.$current.params.name !== undefined)
			var currentView = $state.$current.params.name.config['value'] ;
		
		if(currentUrlArray.length == 4 || currentUrlArray.length == 3)
			$scope.openSubMenu(currentUrlArray[2]);

		$scope.openView(currentView);
		$scope.isActive(currentView);
	}
	
	$scope.getCurrentState() ;
	
	/** Get Fund Url Params**/
	$scope.getId = function(){
		var params = $location.search();
		if(params && params.id){
			return Number(params.id);
		}
		return null;
	};
	$scope.dealId = $scope.getId() ;
	
	/** Get financialId Url Params**/
	$scope.getFinancialId = function(){
		var params = $location.search();
		if(params && params.financialId){
			return params.financialId;
		}
		return null;
	};
	/** show Investement **/
	$scope.checkCondition = function(){
		dealFactory. getDealById($scope.dealId).then(function(data){
			console.log(data)
			if(data.dealStatus == "IN_PORTFOLIO"){
				RedirectionPortalFactory.redirectToInvestementCashflows($scope.dealId);
				location.reload();
			}
			else{
				var msg  = "The deal status is not IN PORTFOLIO !";
				var type = popupTypesEnum.WARNING;
				$uibModal.open({
			        templateUrl: 'changeDealStatus.html',
			        backdrop : false,
			        windowClass: 'modal-1',
			        resolve : {
			        	messageToShow: function(){
				        	return msg;
				        },
						popupType: function(){
							return type;
						}
			        },
			        controller : 'changeDealStatusController',
			      });
			}
				
		})
	}
	
});