angular.module('account', [ 'ngResource' ]);
angular.module('account').controller(
		'unlockAccountCtrl',
		[
			'$scope',
			'Account',
			'$location',
			function ($scope , Account , $location)
			{
				$scope.helloMsg = "Hello AfricInvest !!";
				var url = window.location.href;

				if (url.lastIndexOf('lockedAccount') != -1) {
					$scope.lockedAccount = true;
				}
				else if (url.lastIndexOf('wrongCredentials') != -1) {
					$scope.wrongCredentials = true;

				}
				
				if (url.lastIndexOf('failed') != -1) {
					$scope.failed = true;
				}

				$scope.unlockAccount = function (myToken)
				{
					$scope.unlockParams = {};
					var href = window.location.href;
					$scope.unlockParams.token = myToken;
					if(href.lastIndexOf('?')!=-1){
						$scope.unlockParams.uniqueUrl = href.substring(href
								.lastIndexOf('/') + 1,href.lastIndexOf('?')-1);
					}else{
						$scope.unlockParams.uniqueUrl = href.substr(href
								.lastIndexOf('/') + 1);
					}
					Account.save($scope.unlockParams).$promise.then(function(data){
						var failed =  data.failed;
						console.log();	
						if(failed){
							if(!$scope.failed)
							window.location.href = href + "?failed=true";
						}else{
							window.location.href = "/africinvest-erp/login.html";
						}
					});
				};

			} ]);