'use strict';
var app = angular.module('account', [ 'ngResource','ui.bootstrap'])
.controller(
		'editPasswordCtrl',
		
			function ($scope , ResetPassword , $location , RedirectionFactory,$uibModal)
			{
				var resetPasswordFactory = new ResetPassword;
				var url = new URL($location.absUrl());
				$scope.login = url.searchParams.get("login");
				$scope.resetPassword = function ()
				{
					resetPasswordFactory.resetFirstPassword({"currentPassword":$scope.password.currentPassword, 
						"newPassword":$scope.password.newPassword,"login":$scope.login}).then(function(){
						//redirection must be done with Redirection Service !!!!!
						//window.location.href = "/africinvest-erp/login.html";
							console.log("popup!!!!");
							var modalInstance = $uibModal.open({
						        templateUrl: 'successRedirection.html',
						        backdrop : false,
						        windowClass: 'modal-1',
						        controller : 'successRedirectionController',
						      });
							
							modalInstance.result.then(function(result){
								if(result){
									console.log('Success','The company was successfully saved');
								}
							})
							
						//RedirectionFactory.redirectFromResetDefaultPasswordToLoginPage();
						console.log("Success !")
					},
					function(){
						console.log("Failure !");
						$scope.failed = true;
					});
				};

			} );