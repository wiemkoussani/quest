app.controller("spvController",function ($scope,$state,$location,SPV) {
	/** Initialization **/

	$scope.principalMenu = true ;
	var spvFactory = new SPV();

	/** Get spv Url Params**/
	$scope.getId = function(){
		var params = $location.search();
		if(params && params.id){
			return Number(params.id);
		}
		return null;
	};
	/** Get financialId Url Params**/
	$scope.getFinancialId = function(){
		var params = $location.search();
		if(params && params.financialId){
			return params.financialId;
		}
		return null;
	};
	$scope.spvId = $scope.getId() ;
	$scope.spv=spvFactory.getSPVDetails($scope.spvId).then(function(data){
		$scope.title=data.shortName;
	});
	/** Active class **/
	$scope.openView = function (item) {
		$scope.selected = item ; 
	}
	
	$scope.isActive = function(item) {
		return $scope.selected === item;
	}
	$scope.getCurrentState = function () {
		var currentUrlArray = $state.$current.url.source.split("/") ;
		
		if ($state.$current.params.name !== undefined)
			var currentView = $state.$current.params.name.config['value'] ;
		
		$scope.openView(currentView);
		$scope.isActive(currentView);
	}
	
	$scope.getCurrentState() ;
});