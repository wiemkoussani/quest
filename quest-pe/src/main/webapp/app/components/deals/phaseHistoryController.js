app.controller('phaseHistoryController',function($scope,$uibModal,$timeout,Deal,$location){
	
	var getDealId = function(){
		var params = $location.search();
		if(params && params.id){
			return Number(params.id);
		}
		return null;
	};
	var dealId = getDealId();
	var dealFactory = new Deal();
	dealFactory.getDealHistory(dealId).then(function(data){
		$scope.dealHistory = data ;
	})
});