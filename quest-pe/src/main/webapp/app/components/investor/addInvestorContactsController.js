app.controller('addInvestorContactsController', function ($scope, $uibModalInstance,contactToEdit,investorId,AfricinvestEntity, $uibModal, $timeout, Investor){
	
	/***	Initialization	***/
	
	
	var investorFactory = new Investor() ;
	var africinvestFactory = new AfricinvestEntity();
	$timeout(function(){
		$scope.draggableModal = {handle: ".modal-header", scroll:false }
		$('.modal-dialog').draggable($scope.draggableModal);   
	},500);
	
	$scope.contact = {fund : undefined,investor : undefined,typeCashflow :undefined,acMember : [],proxyAcMember : [],signatory : [],monitoring : [],administration : [], capitalCalls : [], legal : [], fundRaising : []};
	if(contactToEdit){
		$scope.contact = angular.copy(contactToEdit);
		$scope.title = "Edit contact";
	}
	else{
		$scope.title = "Add contact";
	}
	

	$scope.save = function () {
		$uibModalInstance.close($scope.contact)
		investorFactory.saveFundContact(investorId,$scope.contact).then(function(data){
			$uibModalInstance.close(data);
		})
    };

    $scope.cancel = function () {
        $uibModalInstance.dismiss('cancel');
    };
    
  //***	refresh contacts 	****
    $scope.showContactLoader = [];
	$scope.refreshContactParameters = function(word,index){
		if(word){
			$scope.contacts =[];
			$scope.showContactLoader[index] = true ;
			africinvestFactory.getContacts(word).then(function(data){
				$scope.contacts = data;
				$timeout(function(){
					$scope.showContactLoader[index] = false ;
				},1500);
			})
		}
	} 
	
	//***	refresh funds 	****
	$scope.refreshFundParameters = function(word){
		if(word){
			$scope.funds =[];
			$scope.showFundLoader = true ;
			africinvestFactory.getFunds(word).then(function(data){
				$scope.funds = data;
				$timeout(function(){
					$scope.showFundLoader = false ;
				},1500);
			})
		}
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
				$scope.contacts.push(result);
			}
		})
	}
})