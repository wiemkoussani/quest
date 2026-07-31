app.controller('addOtherCompanyController',function($scope,$uibModalInstance,OtherCompany){
	
	/**	Initialization **/
	$scope.showLastLevelCountry=true;
	$scope.company={name:undefined,country : undefined,type : undefined};
	
	var otherCompanyFactory = new OtherCompany() ;
	otherCompanyFactory.getParameters().then(function(data){
  	  $scope.otherCompanyParameters = data;
    }) ;
	
	/** Cancel **/
	$scope.cancel = function(){
	     $uibModalInstance.dismiss()
	};
	
	/**	to enable modal draggable	**/
	setTimeout(function () {
		$('.modal-dialog').draggable();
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