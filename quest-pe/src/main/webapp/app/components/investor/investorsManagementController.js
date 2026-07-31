app.controller("investorsManagementController",function ($scope,$state,$location,Investor) {
	/** Initialization **/
	$scope.noSubMenuArrays = ["Funds","Fund Raising","Contacts","Activities"] ;
	$scope.principalMenu = true ;
	$scope.openSubMenu = function (menuItem){
		switch (menuItem) {
			case 'principalMenu': 
				$scope.principalMenu = true ;
				$scope.profileMenu =false ;
				$scope.contactsMenu = false ;
				$scope.fundsMenu = false;
				$scope.fundRaisingMenu = false;
				break;
			case 'profile' :
				$scope.principalMenu = true ;
				$scope.profileMenu = true ;
				$scope.fundRaisingMenu = false;
				$scope.contactsMenu = false ;
				$scope.fundsMenu = false;
				break;
			case 'editProfile' :
				$scope.principalMenu = true ;
				$scope.profileMenu = true ;
				$scope.fundRaisingMenu = false;
				$scope.contactsMenu = false ;
				$scope.fundsMenu = false;
				break;
			case 'funds' :
				$scope.principalMenu = true ;
				$scope.fundsMenu = true;
				$scope.fundRaisingMenu = false;
				$scope.profileMenu = false ;
				$scope.contactsMenu = false ;
				break;
			case 'contacts' : 
				$scope.principalMenu = true ;
				$scope.contactsMenu = true ;
				$scope.fundRaisingMenu = false;
				$scope.profileMenu = false ;
				$scope.fundsMenu = false;
				break;
			case 'fundRaising' : 
				$scope.principalMenu = true ;
				$scope.fundRaisingMenu = true;
				$scope.contactsMenu = false ;
				$scope.profileMenu = false ;
				$scope.fundsMenu = false;
				break;
		};
	};
	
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
	
	/** Get cuurent view when loading page **/
	$scope.getCurrentState = function () {
		var currentUrlArray = $state.$current.url.source.split("/") ;	
		
		if ($state.$current.params.name !== undefined)
			var currentView = $state.$current.params.name.config['value'] ;
		
		if(currentUrlArray.length >= 3)
			$scope.openSubMenu(currentUrlArray[2]);

		$scope.openView(currentView);
		$scope.isActive(currentView);
	}
	
	$scope.getCurrentState() ;
	
	/** Get investor id **/
	$scope.getId = function(){
		var params = $location.search();
		if(params && params.id){
			return Number(params.id);
		}
		return null;
	};
	$scope.title = "New Investor";
	var investorFactory = new Investor();
	$scope.investorId = $scope.getId() ; 
	if($scope.investorId){
		investorFactory.getInvestor($scope.investorId).then (function(data){
			$scope.title = data.institutionName;
		})
	}
});