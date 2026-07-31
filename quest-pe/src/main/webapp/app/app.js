'use strict';

var app=angular.module('africinvestApp',
[
'angucomplete-alt',
'ui.select',
'ui.grid',
'ui.bootstrap',
'ngAnimate',
'ngResource',
'ui.router',
'ui.grid.grouping',
'ui.grid.pagination',
'ui.grid.resizeColumns',
'ui.grid.pinning',
'ngSanitize',
])
.run(function($rootScope) {
	$rootScope.test="fd";
 })
.value('ROOT', '/africinvest-erp/')
.config(function($stateProvider, $urlRouterProvider){
	 $urlRouterProvider.otherwise('/');
	 $stateProvider
	    .state('company', {
	        url: '/company',
	        templateUrl: 'app/components/company/company.html',
	        controller : 'companyCtrl',
	      })
	    .state('activity', {
	        url: '/activity',
	        templateUrl: 'app/components/activity/activity.html',
	        controller : 'activityCtrl',
	      })
})
.controller('appCtrl',function($rootScope,$scope,$window,$timeout,ROOT,Contact){
	$window.sessionStorage.removeItem("previousUrl");
	var contactFactory = new Contact();
	$scope.roles=[];
	
	contactFactory.getRoles().then(function(data){
		for(var i = 0; i<data.length;i++){
			$scope.roles.push(data[i].operation);
		}
	 $rootScope.roles=$scope.roles;
	 $window.sessionStorage.setItem('roles',JSON.stringify($scope.roles));
	 localStorage.setItem('roles',JSON.stringify($scope.roles));
 });
	
	 var link = $window.sessionStorage.getItem("previousUrl");
	 if(link != null){
		 $window.sessionStorage.removeItem("previousUrl");
	 }else{
		 link = ROOT+"/rest/erp/crm/crmIndex.html#/dashboard";
	 }	 
	 $window.location.href = link;
	 
	 

})