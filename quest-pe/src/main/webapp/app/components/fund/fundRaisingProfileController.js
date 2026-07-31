app.controller("fundRaisingProfileController",function($scope,$uibModal,AfricinvestEntity,$timeout){
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        placeholderText: '',
	}
	var africinvestFactory = new AfricinvestEntity();
	$scope.getTextEditor = function(field){
		var modalInstance = $uibModal.open({
	        templateUrl: 'froalaTextEditor.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'froalaTextEditorController',
	        resolve : {
	        	text: function(){
		        	var textToEdit = angular.copy($scope.fundRaisingToSave[field]);
		        	return textToEdit;
		        }
	        },
	      });
		modalInstance.result.then(function(result){
			$scope.fundRaisingToSave[field] = result;
		})
	}
	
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
				$scope.fundRaisingToSave.source.push($scope.otherCompany);
			}
		})
		
    }
    
    /***	add Summarized Contact	***/
	$scope.addSummarizedContact=function(field){
		var modalInstance = $uibModal.open({
	        templateUrl: 'addSummarizedContact.html',
	        backdrop : false,
	        windowClass: 'modal-1 sub-modal',
	        controller : 'addSummarizedContactController',
	      });
		
		modalInstance.result.then(function(result){
			if(result){
				$scope.contact={
						name : result.firstName+' '+result.lastName,
						id : result.id,
						type : 'CONTACT'

				};
				if(field == "source"){
					$scope.fundRaisingToSave.source.push($scope.contact);
				}else if(field == "leadContacts"){
					$scope.fundRaisingToSave.leadContacts.push(result);
 				}
			}
		})
	}
	$scope.refreshOtherCompaniesContactsParameters = function(word,idx){
		if(word){
			$scope.showPlacementAgentLoader = true ;
			africinvestFactory.getFoundOtherCompaniesContacts(word).then(function(data){
				$scope.placementAgent =[];
				$scope.placementAgent = data;
				$timeout(function(){
					$scope.showPlacementAgentLoader = false ;
				},1500);
			})
		}
	}
	
});