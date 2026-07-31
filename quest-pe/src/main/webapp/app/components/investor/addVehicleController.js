app.controller('addVehicleController',function($scope,$uibModalInstance,$timeout,Investor,vehicleToEdit,investorId){
	
	
	/** Initialization **/
	$scope.vehicle = {};
	var investorFactory = new Investor() ;
	
	investorFactory.getVehiculeParameters().then(function(data){
		$scope.vehiculeParameters = data ; 
	})
	
	if (vehicleToEdit){
		$scope.title = "Edit vehicle";
		$scope.vehicle = vehicleToEdit;
	}
	else{
		$scope.title = "Add vehicle";
	}
	
	
	$scope.cancel = function(){
		$uibModalInstance.dismiss()
	}
	
	setTimeout(function () {
		$scope.draggableModal = {handle: ".modal-header", scroll:false };
		$('.modal-dialog').draggable($scope.draggableModal);
	},500);
	
	$scope.save = function(){
		investorFactory.saveVehicle(investorId,$scope.vehicle).then(function(data){
			$uibModalInstance.close(data);
		})
	}
	

})