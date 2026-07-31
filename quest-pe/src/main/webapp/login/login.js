angular.module('login', []);
angular.module('login').controller('loginCtrl',
		[ '$scope', '$location', function ($scope , $location)
		{
			$scope.typePassword=true;
			$scope.togglePassword = function () {
				$scope.typePassword = !$scope.typePassword;
				};
			$scope.helloMsg = "Hello AfricInvest !!";
			var url = window.location.href;

			if (url.lastIndexOf('lockedAccount') != -1) {
				$scope.lockedAccount = true;
			}
			else if (url.lastIndexOf('wrongCredentials') != -1) {
				$scope.wrongCredentials = true;
			}
		} ])
		.factory('authHttpResponseInterceptor',['$q','$location',function($q,$location){
	return {
		response: function(response){
			if (response.status === 401) {
				console.log("Response 401");
			}
			return response || $q.when(response);
		},
		responseError: function(rejection) {
			if (rejection.status === 401) {
				console.log("Response Error 401",rejection);
				$location.path('/login').search('returnTo', $location.path());
			}
			return $q.reject(rejection);
		}
	}
}])
.config(['$httpProvider',function($httpProvider) {
	//Http Intercpetor to check auth failures for xhr requests
	$httpProvider.interceptors.push('authHttpResponseInterceptor');
}]);