app.controller('addFundContactController', function ($scope, $uibModalInstance,Fund,FundContact,AfricinvestEntity,$uibModal, $timeout,entity,id){
	$timeout(function(){
		$scope.draggableModal = {handle: ".modal-header", scroll:false }
		$('.modal-dialog').draggable($scope.draggableModal);   
	},500);
	
	var fundContactFactory = new FundContact();
	var fundFactory = new Fund();
	var africinvestFactory = new AfricinvestEntity();
	$scope.fundContactParameters = {} ;
//	fundContactFactory.getFundContactParameters().then(function(data){
//		$scope.fundContactParameters = data;
//	});
	if(entity)
		$scope.fundContactToSave = entity;
	else{
		$scope.fundContactToSave = {fund : undefined,investor : undefined,typeCashflow :undefined}
		fundFactory.getFund(id).then(function(data){
			$scope.fundContactToSave.fund = data;
		})
	}
	$scope.ok = function () {
		fundContactFactory.saveFundContact($scope.fundContactToSave).then(function(data){
			$uibModalInstance.close(data);
			},function(error){
				console.log(error);
			});
    };

    $scope.cancel = function () {
        $uibModalInstance.dismiss('cancel');
    }; 
    
    $scope.showContactLoader = [];
  //***	refresh contacts 	****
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
	
	//***	refresh investors 	****
	$scope.refreshInvestorParameters = function(word){
		if(word){
			$scope.investors =[];
			$scope.showInvestorLoader = true ;
			africinvestFactory.getInvestors(word).then(function(data){
				$scope.investors = data;
				$timeout(function(){
					$scope.showInvestorLoader = false ;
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
	      });
		
		modalInstance.result.then(function(result){
			if(result){
				$scope.contacts.push(result);
			}
		})
	}
	
	})