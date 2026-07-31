app.controller('teamController',function($scope,$uibModal,$timeout, Deal,$location,NotificationMsg){
	
	var getDealId = function(){
		var params = $location.search();
		if(params && params.id){
			return params.id;
		}
		return null;
	};
	$scope.dealId = getDealId(); 

	
	/** initialization **/
	$scope.team = {executiveManager : undefined}
	
	var dealFactory = new Deal() ;
	
	$scope.loaderPage = true ; 
	dealFactory.getDealTeamParameters().then(function(data){
		$scope.dealTeamParameters = data ; 
		
		if($scope.dealId){
			dealFactory.getDealTeam($scope.dealId).then(function(currentTeam){
				$scope.team = currentTeam ;
				$scope.loaderPage = false ; 
			})
		}
	}) 
	
	
	/****	save	***/
	$scope.save= function(){
		$scope.loaderPage = true ; 
		dealFactory.saveDealTeam(Number($scope.dealId), $scope.team).then(function(data){
			$scope.team = data ; 
			$scope.loaderPage = false ; 
			NotificationMsg.successMsg('Success','The team was successfully saved');
			
		})
	}
	
	
	
	
});