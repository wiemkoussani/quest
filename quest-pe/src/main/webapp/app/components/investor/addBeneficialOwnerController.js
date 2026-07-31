app.controller("addBeneficialOwnerController",function($scope,$uibModalInstance,$uibModal,AfricinvestEntity,beneficialToEdit,$timeout){
	/**	to enable modal draggable	**/
    setTimeout(function () {
    	$scope.draggableModal = {handle: ".modal-header", scroll:false } ;
    	$('.modal-dialog').draggable($scope.draggableModal);
    },500);
    
    var africinvestEntityFactory = new AfricinvestEntity();
    $scope.refreshNameList = function(word){
		$scope.nameListParameters = [];
		if(word){
			$scope.showNameSpinner = true ;
			africinvestEntityFactory.getFoundInvestorsFundsCompaniesOtherCompaniesContactsUsers(word).then(function(data){
				$scope.nameListParameters = data ;
				$timeout(function(){					
					$scope.showNameSpinner = false;
				},700);
			})
		}
	}
    if(beneficialToEdit)
    	$scope.beneficial = beneficialToEdit;
    $scope.beneficial = {}
    $scope.save = function(){
			$uibModalInstance.close($scope.beneficial);
	}	
    /**Close Modal**/
	 $scope.cancel = function(){
		 $uibModalInstance.dismiss()
	 };
	 
	 /***	add Other Company	***/
	 $scope.addOtherCompany = function () {
	    	var modalInstance = $uibModal.open({
		        templateUrl: 'addOtherCompany.html',
		        backdrop : false,
		        windowClass: 'modal-1 sub-modal',
		        controller : 'addOtherCompanyController',
		      });
	    	modalInstance.result.then(function(result){
				if(result){
					$scope.otherCompany={
							name : result.name,
							id : result.id,
							type : 'OTHER_COMPANY'

					};
					$scope.beneficial.name = $scope.otherCompany;
//					$scope.nameListParameters.push($scope.otherCompany);
				}
			})
			
	    }
	    /***	add Summarized Contact	***/
		$scope.addSummarizedContact=function(){
			var modalInstance = $uibModal.open({
		        templateUrl: 'addSummarizedContact.html',
		        backdrop : false,
		        windowClass: 'modal-1 sub-modal',
		        controller : 'addSummarizedContactController',
		        resolve : {
		        	investor : function(){
		        		return null;
			        }
		        }
		      });
			
			modalInstance.result.then(function(result){
				if(result){
					$scope.contact={
							name : result.firstName+' '+result.lastName,
							id : result.id,
							type : 'CONTACT'
					};
					$scope.beneficial.name = $scope.contact;
//					$scope.nameListParameters.push($scope.contact);
				}
			})
		}
});