app.controller('addOtherCompanyController',function($scope,$uibModalInstance,OtherCompany){
	$scope.showLastLevelCountry=true;
	/**	Initialization **/
	$scope.company={name:undefined,country : undefined,type : undefined};
	
	var otherCompanyFactory = new OtherCompany() ;
	otherCompanyFactory.getParameters().then(function(data){
  	  $scope.otherCompanyParameters = data;
    }) ;
	
	/** Cancel **/
	$scope.cancel = function(){
		//$uibModalInstance.close()
	     $uibModalInstance.dismiss()
	};
	
	/**	to enable modal draggable	**/
	setTimeout(function () {
		$scope.draggableModal = {handle: ".modal-header", scroll:false } ;
		$('.modal-dialog').draggable($scope.draggableModal);
	},500);
	
	
	/** save **/
	$scope.save =function (){
		otherCompanyFactory.save($scope.company).then(function(data){
			$uibModalInstance.close(data)
		},function(error){
			console.log(error);
		})
	} 

})