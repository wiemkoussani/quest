app.controller('addFundShareholdingController',function($scope, $uibModalInstance,FundShareholding,Fund,entity,id){
	$scope.title = "Add Fund Shareholding";
	var fundShareholdingFactory = new FundShareholding();
	var fundFactory = new Fund();
	
	$scope.shareholdingParameters = {} ;
	$scope.investors = [] ;
	$scope.shareholdingToSave = {};
	
	fundShareholdingFactory.getFundShareholdingParameters().then(function(data){
		$scope.shareholdingParameters = data;
		$scope.investors = $scope.shareholdingParameters.investors;
		
		if(entity){
			$scope.title = "Edit Fund Shareholding";
			var vehicles = getVehiclesByInvestorId(entity.investor.id);
			$scope.shareholdingToSave = entity;
			$scope.shareholdingToSave.investor = {"investor" : entity.investor, 
												  "vehicles": vehicles};
			
			
		}else{
			$scope.title = "Add Fund Shareholding";
			fundFactory.getFund(id).then(function(data){
				$scope.shareholdingToSave.fund = data;
			})
		}
		
	})
	

	$scope.ok = function(){
		$scope.shareholdingToSave.investor = $scope.shareholdingToSave.investor.investor;
		fundShareholdingFactory.saveFundShareholding($scope.shareholdingToSave).then(function(data){
		$uibModalInstance.close(data);
		},function(error){
				console.log(error);
		})
    };
    
    var getVehiclesByInvestorId = function(investorId){
    	var investorVehicles = [];
    	var investors = $scope.investors;
    	for(var i in investors){
    		if(investors[i].investor.id == investorId)
    			investorVehicles = investors[i].vehicles;
    	}
    	return investorVehicles;
    };
	
	
	
	/** cancel **/
    $scope.cancel = function () {
        $uibModalInstance.dismiss('cancel');
    }; 
});