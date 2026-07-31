app.controller("fundDetailsController",function($scope,$uibModal,$state,$timeout,$location){	
	/********* Breadcrumbs      *******/
	$scope.noSubMenuArrays = ["Profile","Capital Calls & Dist","Fund Cashflow",'Valuation'] ;
	$scope.principalMenu = true ;
	$scope.subMenu = true ;
	$scope.fundsRaisingMenu = false ;
	$scope.openSubMenu = function (menuItem){
		switch (menuItem) {
			case 'principalMenu': 
				$scope.principalMenu = true ;
				$scope.fundsRaisingMenu = false ;
				break;
		    case 'fundsRaising':
		    	$scope.principalMenu = true ;
		    	$scope.fundsRaisingMenu = true ;
		}
	}
	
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
		
		if(currentUrlArray.length == 4 || currentUrlArray.length == 3  )			
			$scope.openSubMenu(currentUrlArray[2]);
		else if (currentUrlArray.length == 5)			
			$scope.openSubMenu(currentUrlArray[3]);
		
		$scope.openView(currentView);
		$scope.isActive(currentView);
	}

	$scope.getCurrentState() ;
	
	/**********************************/
	/** Get Fund Url Params**/
	$scope.fundId = function(){
		var params = $location.search();
		if(params && params.id){
			return params.id;
		}
		return null;
	};
	
	$scope.id = $scope.fundId();
})