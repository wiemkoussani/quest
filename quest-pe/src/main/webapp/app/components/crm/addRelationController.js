app.controller('addRelationController',function($scope,$uibModal,$uibModalInstance,$timeout,Relation,relation, AfricinvestEntity){
	
	/** Initialization **/
	$scope.relation ={
			name : undefined,
			role:undefined,
			description : undefined
	};
	
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        toolbarSticky: false,
	        charCounterCount: false,
	        placeholderText: '',
	}
	$scope.title ="Add relation";
	
	var relationFactory = new Relation();
	
	
	var africinvestEntityFactory = new AfricinvestEntity()
	
	relationFactory.getParameters().then(function(data){
		$scope.relationParameters = data ;
		if(relation){
			
			$scope.nameParameters.push(relation.name) ; 
			
			
			$scope.relation = relation
			$scope.title ="Edit relation";
		}
	})
	
	$scope.nameParameters = [] ; 
	$scope.refreshNameParameters = function(word){
		$scope.nameParameters = [];
		if(word){
			$scope.showNameSpinner = true ;
			africinvestEntityFactory.getFoundInvestorsFundsCompaniesOtherCompaniesContactsUsers(word).then(function(data){
				$scope.nameParameters= data ;
				$timeout(function(){					
					$scope.showNameSpinner = false ;
				},700)
			})
		}
	}
	
	$scope.addCompany = function(){
		var modalInstance = $uibModal.open({
	        templateUrl: 'addOtherCompany.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'addOtherCompanyController',
	      });
		modalInstance.result.then(function(result){
			if(result){
				var addedCompany = {id:result.id, name:result.name, type:"OTHER_COMPANY"};
				$scope.relation.name = addedCompany;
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
	      });
		
		modalInstance.result.then(function(result){
			if(result){
				
				var contact = {
					id : result.id,
					name : result.firstName+" "+result.lastName
				}
				
				$scope.relation.name = contact;
			}
		})
	}
	
	
	$scope.cancel = function(){
		$uibModalInstance.dismiss()
	}
	
	setTimeout(function () {
		$scope.draggableModal = {handle: ".modal-header", scroll:false } ;
		$('.modal-dialog').draggable($scope.draggableModal);
	},500);
	
	$scope.save = function(){
		$uibModalInstance.close($scope.relation);
	}
	/******************************************************************************************************************************************	
	 * **************************************************************************************************
	 * ***************************************************************************************************************************************/
	$scope.getTextEditor = function(field){
		var modalInstance = $uibModal.open({
	        templateUrl: 'froalaTextEditor.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'froalaTextEditorController',
	        resolve : {
	        	text: function(){
		        	var textToEdit = angular.copy($scope.relation[field]);
		        	return textToEdit;
		        }
	        },
	      });
		modalInstance.result.then(function(result){
			$scope.relation[field] = result;
		})
	}

})