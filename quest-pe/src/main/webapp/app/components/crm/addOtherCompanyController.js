app.controller('addOtherCompanyController',function($scope,$uibModalInstance,OtherCompany){
	
	/**	Initialization **/
	$scope.company={name:undefined,country : undefined,type : undefined};
	$scope.isFullPercentageLocation= false ;
	$scope.showPercentage=false;
	$scope.showLastLevelCountry=true;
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
	
	$scope.$watch('company.countries',function(newCompanyCountries){
		console.log("company.countries ",$scope.company.countries);
	})
	
	$scope.$watch('showPercentage',function(newShowPercentage){
		console.log($scope.showPercentage);
	})
	
	/** save **/
	$scope.save =function (){
//		for(var i=0; i<$scope.company.countries.length;i++){
//		     if(typeof($scope.company.countries[i].percent) == "undefined"){
//		    	 $scope.company.countries[i].percent=0;
//		     }
//		     $scope.company.countries[i]={id:"",locationDto:{id:$scope.company.countries[i].id,name:$scope.company.countries[i].name},percent:$scope.company.countries[i].percent};
//		}
		
		otherCompanyFactory.save($scope.company).then(function(data){
			$uibModalInstance.close(data)
		},function(error){
			console.log(error);
		})
	} 

})