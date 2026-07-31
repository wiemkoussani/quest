app.controller('addAffiliateController',function($scope,$uibModalInstance,$uibModal,$timeout,Company,dealId,affiliateToEdit,AfricinvestEntity){

	/** Initialization **/

	$scope.title="Add affiliate"
	if(affiliateToEdit)
		$scope.title="Edit affiliate"
	
	$scope.affiliate = {};
	var companyFactory = new Company() ;
	var africinvestEntityFactory = new AfricinvestEntity() ;
	
	companyFactory.getAffiliatesParameters().then(function(data){
		$scope.affiliateParameters = data ;
		
		if(affiliateToEdit){
			$scope.nameListParameters.push(affiliateToEdit.name) ; 
			$scope.affiliate = affiliateToEdit ; 
		}
	}) 
	
	/***	refresh name list	***/
	$scope.nameListParameters = [] ;
	$scope.refreshNameList = function(word){
		$scope.nameListParameters = [];
		if(word){
			$scope.showNameSpinner = true ;
			africinvestEntityFactory.getFoundInvestorsCompaniesOtherCompaniesContactsUsers(word).then(function(data){
				$scope.nameListParameters = data ;
				$timeout(function(){
					$scope.showNameSpinner = false ;
				},700);
			})
		}
	}
	
	
	
	/**	to enable modal draggable	**/
	 setTimeout(function () {
		 $scope.draggableModal = {handle: ".modal-header", scroll:false }
		 $('.modal-dialog').draggable($scope.draggableModal);		
	 },500);

	$scope.save = function(){
		companyFactory.saveAffiliate(dealId, $scope.affiliate).then(function(data){
			$uibModalInstance.close(data) ;
		}) 
	}
	
	/** Close Modal **/
	$scope.cancel = function(){
		$uibModalInstance.dismiss();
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
					$scope.affiliate.name = $scope.otherCompany;
					$scope.affiliateParameters.affiliateNames.push($scope.otherCompany);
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
		        	company : function(){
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
					$scope.affiliate.name = $scope.contact;
					$scope.nameListParameters.push($scope.contact);
				}
			})
		}
});