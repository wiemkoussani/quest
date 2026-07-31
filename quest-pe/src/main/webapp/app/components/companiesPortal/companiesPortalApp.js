var app=angular.module('africinvestCompaniesPortalApp',
		[
			'angucomplete-alt',
			'ui.select',
			'angucomplete-alt',
			'ui.select',
			'ui.grid', 'ui.grid.selection', 'ui.grid.exporter',
			'ui.bootstrap',
			'ngAnimate',
			'ngResource',
			'angularNotify',
			'ui.router',
			'duScroll',
			'ui.grid.grouping',
			'ui.grid.pagination',
			'ui.grid.resizeColumns',
			'ui.grid.autoResize',
			'ngSanitize',
			'ui.mask',
			'treeControl',
			'ui.uploader'
		])
.config(function($stateProvider, $urlRouterProvider){
	 $urlRouterProvider.otherwise('/');
	 $stateProvider
	 	  .state('allPortfolioCompanies',{
	 		  url: "/allPortfolioCompanies",
	    	  templateUrl: 'allPortfolioCompanies.html',
		      controller : 'allPortfolioCompaniesController'	 		  
	 	  })
	 	 .state('financials',{
	 		  url: "/financials?id",
	    	  templateUrl: 'financials.html',
		      controller : 'financialsController'	 		  
	 	  })
	 	 .state('allPortfolioCompaniesImpacts',{
	 		  url: "/allPortfolioCompaniesImpacts",
	    	  templateUrl: 'allPortfolioCompaniesImpacts.html',
		      controller : 'allPortfolioCompaniesImpactsController'	 		  
	 	  })
	 	 .state('impacts',{
	 		  url: "/impacts?id",
	    	  templateUrl: 'impacts.html',
		      controller : 'impactsController'	 		  
	 	  })
	 	 .state('addFinancial', {
	    	  url: '/addFinancial',
	    	  templateUrl: 'addFinancial.html',
	    	  controller : 'addFinancialController'
	     })
	   	 .state('addImpact', {
	    	  url: '/addImpact',
	    	  templateUrl: 'addImpact.html',
	    	  controller : 'addImpactController'
	     })

	 	 
	     
})
.value('ROOT', '/africinvest-erp/')
.service('authInterceptor', function($q,ROOT) {
    var service = this;

    service.responseError = function(response) {
        if (response.status == 401){
            window.location = ROOT + "login.html";
        }
        return $q.reject(response);
    };
})
.config(['$httpProvider', function($httpProvider) {
    $httpProvider.interceptors.push('authInterceptor');
}])
.controller('appCompaniesPortalController',function($rootScope,$scope,$window,$timeout,User){
	$scope.state  = false ;
	$scope.items = [false,true];
	$scope.open = function(idx){
		$scope.items[idx] = !$scope.items[idx] ;
	}
	
	/** Side Bar **/
	$scope.toggleSideBar = function() {
		$scope.state = !$scope.state;
		$timeout(function(){
			$scope.$broadcast('refreshGrid', $scope.state);
		},200)
	}
	
	/** user Name **/
	$scope.user={};
	var userFactory = new User();
	userFactory.getUser().then(function(data){
		$scope.user=data;
		if($scope.user.imageDto != null){
			$scope.user.imageDto.path="../files/"+ $scope.user.imageDto.uniqueName;
		}
		else {
			$scope.user.imageDto={};
			$scope.user.imageDto.path="../files/matureman1.png";
		}
		$scope.$on('image changed',function(event,data){
			$scope.user.imageDto.path=data;
		})
	})
	
})