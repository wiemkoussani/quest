'use strict';

var app=angular.module('africinvestOutlookApp',
[
'angucomplete-alt',
'ui.select',
'ui.grid',
'ui.bootstrap',
'ngAnimate',
'ngResource',
'ui.router',
'duScroll',
'ngIntlTelInput',
'angularNotify',
'ui.grid.grouping',
'ui.grid.pagination',
'ui.grid.resizeColumns',
'ui.grid.autoResize',
'ui.grid.exporter',
'ngSanitize',
'ui.mask',
'ui.uploader',
'treeControl',
'froala'
])
.config(function($stateProvider, $urlRouterProvider , ngIntlTelInputProvider){
	 $urlRouterProvider.otherwise('/');
	 $stateProvider 
	 	 .state('conflictedContacts', {
	        url: '/conflictedContacts',
	        templateUrl: 'conflictedContacts.html',
	        controller : 'conflictedContactsController',
	      })
	      
	      ngIntlTelInputProvider.set({defaultCountry: 'tn',nationalMode:false});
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
 .controller('appOutlookController',function($rootScope,$scope,$window,$timeout,User,$state,$location){
	 
	 /** redirect to previous URL after success authentication**/
	 $scope.$on('$locationChangeSuccess', function(event, newUrl, oldUrl){
			$window.sessionStorage.setItem("previousUrl", $location.absUrl());
	 });
	 /*****************************/
	
	 $scope.state  = false ;
	 $scope.showContacts = false;
	 $scope.showPipeline = false;
	 $scope.showPortfolio = false;
	 $scope.showFund = false;
	 $scope.showFundRaising = false;
	 $scope.showInvestor = false;
	 $scope.showUserManagement = false;
	 $scope.showParameters = false;
	 $scope.showOutlook = false;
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
	$scope.items = [true,true,true,true,true,true,true,false,true];
	$scope.open = function(idx){
		$scope.items[idx] = !$scope.items[idx] ;
	}
	
//	$scope.getCurrentView = function(){
//		$timeout(function(){
//			if($state.current.name.toLowerCase() !== "dashboard"){				
//				$scope.items[0] = false;
//			}else {
//				$scope.items[0] = true;
//			}
//		},300);
//	}	
//	$scope.getCurrentView();
	
	/** Side Bar **/
	$scope.toggleSideBar = function() {
		$scope.state = !$scope.state;
		$timeout(function(){
			$scope.$broadcast('refreshGrid', $scope.state);
		},200)
	}
	
	/***** display contact Type in the multi-select component and the grid***/
	$scope.displayType = function(type){
		if (type == "IN_PORTFOLIO")
			return "In portfolio";
		else if (type == "PIPELINE")
			return "Pipeline";
		else 
			return type;
	};
		
//	/** user Name **/
//	$scope.user={};
//	var userFactory = new User();
//	userFactory.getUser().then(function(data){
//		$scope.user=data;
//		if($scope.user.imageDto != null){
//			$scope.user.imageDto.path="../files/"+ $scope.user.imageDto.uniqueName ;
//		}
//		else {
//			$scope.user.imageDto={};
//			$scope.user.imageDto.path="../files/matureman1.png";
//		}
//	})
});
