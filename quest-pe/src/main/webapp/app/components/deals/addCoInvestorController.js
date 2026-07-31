app.controller('addCoInvestorController', function($scope,$uibModalInstance,$uibModal,$timeout,Company, dealId, coInvestorToEdit,AfricinvestEntity){
	/***	Initialization	***/
	
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        toolbarSticky: false,
	        charCounterCount: false,
	        placeholderText: '',
	}
	$scope.title = "Add co-investor" ;
	if(coInvestorToEdit)
		$scope.title = "Edit co-investor" ;
	
	$scope.coInvestor = {} ;
	var companyFactory = new Company() ;
	var africinvestEntityFactory = new AfricinvestEntity() ;
	
	/** get CoInvestor parameters**/
	companyFactory.getCoInvestorParameters().then(function(data){
		$scope.coInvestorParameters = data ;
		
		if(coInvestorToEdit){
			$scope.nameListParameters.push(coInvestorToEdit.name) ;
			$scope.coInvestor = coInvestorToEdit ; 
		}
	});
	
	/***	refresh name list	***/
	$scope.nameListParameters  = [] ;
	$scope.refreshNameListParameters = function(word){
		$scope.nameListParameters = [];
		if(word){
			$scope.showNameSpinner = true ;
			africinvestEntityFactory.getFoundInvestorsCompaniesOtherCompaniesContactsUsers(word).then(function(data){
				$scope.nameListParameters = data ;
				$timeout(function(){					
					$scope.showNameSpinner = false;
				},700);
			});
		}
	}
	
	/***	refresh source list parameters	***/
	$scope.sourcedByParameters = [] ;
	$scope.sourcedByListParameters = function(word){
		$scope.sourcedByParameters = [];
		if(word){
			$scope.showSourcedBy = true ;
			africinvestEntityFactory.getFoundInvestorsContacts(word).then(function(data){
				$scope.sourcedByParameters = data ;
				$timeout(function(){					
					$scope.showSourcedBy = false;
				},700);
			})
		}
	}
	
	/***	Save 	***/
	$scope.save = function(){
		companyFactory.saveCoInvestor(dealId, $scope.coInvestor).then(function(data){
			$uibModalInstance.close(data) ;
		}); 
	};
	
	/**Close Modal**/
	 $scope.cancel = function(){
		 $uibModalInstance.dismiss() ; 
	 };
	 
	 /**	to enable modal draggable	**/
    setTimeout(function () {
    	$scope.draggableModal = {handle: ".modal-header", scroll:false } ;
    	$('.modal-dialog').draggable($scope.draggableModal);
    },500);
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
					$scope.coInvestor.name = $scope.otherCompany;
					$scope.coInvestorParameters.names.push($scope.otherCompany);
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
					$scope.coInvestor.name = $scope.contact;
					$scope.coInvestorParameters.names.push($scope.contact);
				}
			})
		}
		 $scope.getTextEditor = function(field){
				var modalInstance = $uibModal.open({
			        templateUrl: 'froalaTextEditor.html',
			        backdrop : false,
			        windowClass: 'modal-1',
			        controller : 'froalaTextEditorController',
			        resolve : {
			        	text: function(){
				        	var textToEdit = angular.copy($scope.coInvestor[field]);
				        	return textToEdit;
				        }
			        },
			      });
				modalInstance.result.then(function(result){
					$scope.coInvestor[field] = result;
				})
			}
});