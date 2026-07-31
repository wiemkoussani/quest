//angular.module('account', [ 'ngResource' ]);
//angular.module('account').controller(
'use strict';
var app = angular.module('account', [ 'ngResource'])

.controller(
		'resetPasswordCtrl',
		[
			'$scope',
			'ResetPassword',
			'$location',
			'RedirectionFactory',
			function ($scope , ResetPassword , $location,RedirectionFactory)
			{
				var resetPasswordFactory = new ResetPassword;
				$scope.failed = false;
				var url = window.location.href;
				$scope.resetPassword = function (mail)
				{
					resetPasswordFactory.checkEmailExistance(mail).then(function(data){
						var failed =  data.response;
						if(failed){
							console.log("check your mail");
							resetPasswordFactory.sendResetPasswordUrl(mail);
						}else{
							//window.location.href = "/africinvest-erp/login.html";
							RedirectionFactory.redirectFromResetDefaultPasswordToLoginPage();
						}
					});
				};

			} ]);