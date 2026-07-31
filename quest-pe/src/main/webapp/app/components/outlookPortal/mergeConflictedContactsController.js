app.controller('mergeConflictedContactsController',function($scope,$uibModalInstance,uibDateParser,contact,identicalContact){
	
	$scope.conflictedContact = contact;
	$scope.identicalContact = identicalContact;
	$scope.mergedContact = {"firstName" : false,"lastName" : false,"employee" : false,"mainMail" : false,"phone" : false,"jobTitle" : false,"address" : false};
	$scope.choice = [];
	$scope.save = function(){
		$uibModalInstance.close($scope.mergedContact);
	}
	
	$scope.check = function(indx,field){
		$scope.mergedContact[field] = (1 === indx);
		$scope.choice[field]=!$scope.choice[field];
	}
	
	$scope.cancel = function(){
		$uibModalInstance.dismiss('cancel');
	};
	 
	setTimeout(function () {
		$scope.draggableModal = {handle: ".modal-header", scroll:false } ;
		$('.modal-dialog').draggable($scope.draggableModal);
	},500);
})