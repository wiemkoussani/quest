app.directive("pageLoader", function($timeout){
	return {
		restrict: 'E',
		templateUrl:'/africinvest-erp/v1/app/shared/pageLoader/pageLoader.html',
		scope: {
			showLoader : "="
		},controller : function ($scope,$timeout){
			
		}
	}
});