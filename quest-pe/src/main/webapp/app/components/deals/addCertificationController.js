app.controller('addCertificationController',function($scope,$uibModalInstance,certificationToEdit, Company,$location){
	
	/** Initialization **/
	var getDealId = function(){
		var params = $location.search();
		if(params && params.id){
			return params.id;
		}
		return null;
	};
	$scope.dealId = getDealId(); 
	var companyFactory = new Company() ; 
	
	if($scope.dealId){
		companyFactory.getCertificationParameters($scope.dealId).then(function(data){
			$scope.cerificationParameters = data ; 
		}) 
	}
	
	
	$scope.getYears = function(){
		var year = new Date()
		year = year.getFullYear();
		for(var i=1970; i<=year;i++ ){
			$scope.years.push(i);
		}
	};
	
	$scope.years = [];
	$scope.certification = {};
	var date = (new Date()).setHours(0,0,0,0);
	var date=new Date(date);
	$scope.getYears();
	
	
	/**	to enable modal draggable	**/
    setTimeout(function () {
    	$scope.draggableModal = {handle: ".modal-header", scroll:false } ;
    	$('.modal-dialog').draggable($scope.draggableModal);
    },500);
    
	$scope.certification.year = date.getFullYear();
	
	if(certificationToEdit){
		$scope.title = "Edit certification";
		$scope.certification = certificationToEdit;
	}
	else{
		$scope.title = "Add certification";
	}
	
	
	$scope.cancel = function(){
		$uibModalInstance.dismiss()
	}
	
	$scope.save = function(){
		$uibModalInstance.close($scope.certification);
	}
})