'use strict';

var app=angular.module('africinvestSearchApp',
[
//'angucomplete-alt',
'ui.select',
'ui.grid',
'ui.bootstrap',
'ngAnimate',
'ngResource',
'ui.router',
'duScroll',
'angularNotify',
'ui.grid.grouping',
'ui.grid.resizeColumns',
'ui.grid.autoResize',
'ui.grid.exporter',
'ngSanitize',
'ui.mask',
])
.config(function($stateProvider, $urlRouterProvider){
	 $urlRouterProvider.otherwise('/');
	 $stateProvider
	      .state('globalSearch', {
	    	  url: '/globalSearch',
	    	  templateUrl: 'globalSearch.html',
	    	  controller : 'globalSearchController'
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
	$httpProvider.defaults.headers.common["X-Requested-With"] = 'XMLHttpRequest';
    $httpProvider.interceptors.push('authInterceptor');
}])
.controller('appSearchController',function($rootScope,$scope,$window,$timeout,User,$location){
	
	 /** redirect to previous URL after success authentication**/
	 $scope.$on('$locationChangeSuccess', function(event, newUrl, oldUrl){
		 	$window.sessionStorage.clear();
		    $window.sessionStorage.setItem("previousUrl", $location.absUrl());
	 });
	 /*****************************/
	 
	$scope.state  = false ;
	
	$scope.items = [true,true,true,true,true,true,true,true];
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
			$scope.user.imageDto.path="../files/"+ $scope.user.imageDto.uniqueName ;
		}
		else {
			$scope.user.imageDto={};
			$scope.user.imageDto.path="../files/matureman1.png";
		}
	})
});
