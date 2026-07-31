'use strict';
var app=angular.module('africinvestCalendarApp',
[
'ui.calendar',
'ui.bootstrap',
'ngAnimate',
'ngResource',
'ui.router',

])
.config(function($stateProvider, $urlRouterProvider){
	 $urlRouterProvider.otherwise('/');
	 $stateProvider
	    .state('tasks', {
	        url: '/calendar',
	        templateUrl: 'calendar.html',
	        controller : 'calendarController',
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
.filter('htmlToPlaintext', function() {
    return function(text) {
      return  text ? String(text).replace(/(<[^>]+>)|/gm, '').replace(/&nbsp;/gm, ' ') : '';
    };
 })
.config(['$httpProvider', function($httpProvider) {
	$httpProvider.defaults.headers.common["X-Requested-With"] = 'XMLHttpRequest';
    $httpProvider.interceptors.push('authInterceptor');
}])
.controller('appCalendarController',function($rootScope,$scope,$state,$window,$timeout,User,$location){
	
	 /** redirect to previous URL after success authentication**/
	 $scope.$on('$locationChangeSuccess', function(event, newUrl, oldUrl){
		 	$window.sessionStorage.clear();
		    $window.sessionStorage.setItem("previousUrl", $location.absUrl());
	 });
	$scope.state  = false ;
	$scope.items = [true,true,true,true,true,true,true,true,true,false];
	$scope.open = function(idx){
		$scope.items[idx] = !$scope.items[idx] ;
	}
	
	
	$scope.showContacts = false;
	 $scope.showPipeline = false;
	 $scope.showPortfolio = false;
	 $scope.showFund = false;
	 $scope.showFundRaising = false;
	 $scope.showInvestor = false;
	 $scope.showUserManagement = false;
	 $scope.showParameters = false;
	 $scope.showOutlook= false;
	 $scope.showCalendar = false;
		$scope.roles=[];
		$scope.roles=JSON.parse($window.sessionStorage.getItem('roles'));
		if($scope.roles==null){
			$scope.roles=JSON.parse(localStorage.getItem('roles'));
		}
		for(var i = 0; i<$scope.roles.length;i++){
			if($scope.roles[i]=="showContactModule"){
				$scope.showContacts=true;
			}
			if($scope.roles[i]=="showPipelineModule"){
				$scope.showPipeline=true;
			}
			if($scope.roles[i]=="showPortfolioModule"){
				$scope.showPortfolio=true;
			}
			if($scope.roles[i]=="showFundModule"){
				$scope.showFund=true;
			}
			if($scope.roles[i]=="showFundRaisingModule"){
				$scope.showFundRaising=true;
			}
			if($scope.roles[i]=="showInvestorModule"){
				$scope.showInvestor=true;
			}
			if($scope.roles[i]=="showUserManagementModule"){
				$scope.showUserManagement=true;
			}
			if($scope.roles[i]=="showParametersModule"){
				$scope.showParameters=true;
			}
			if($scope.roles[i]=="showOutlookModule"){
				$scope.showOutlook=true;
			}
			if($scope.roles[i]=="showCalendarModule"){
				$scope.showCalendar=true;
			}
		}
	
	$scope.getCurrentView = function(){
		$timeout(function(){
			if($state.current.name.toLowerCase() !== "dashboard"){				
				$scope.items[0] = false;
			}else {
				$scope.items[0] = true;
			}
		},300);
	}	
	$scope.getCurrentView();
	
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
