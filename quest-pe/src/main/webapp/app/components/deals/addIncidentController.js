app.controller('addIncidentController',function($scope, $uibModal,$uibModalInstance,incidentToEdit,uibDateParser, Company){
	
	var companyFactory = new Company() ; 
	companyFactory.getIncidentParameters().then(function(data){
		$scope.incidentParameters = data ; 
	})
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        toolbarSticky: false,
	        charCounterCount: false,
	        placeholderText: '',
	}
	/**	To enable modal draggable	**/
    setTimeout(function () {
    	$scope.draggableModal = {handle: ".modal-header", scroll:false } ;
    	$('.modal-dialog').draggable($scope.draggableModal);
    },500);
    $scope.dynamicPopover = {
    	    templateUrl: 'myPopoverTemplate.html',
    };
    
    $scope.selectTime = function (time) {
 	  $scope.time = time ;
    }
    
	var date = (new Date()).setHours(0,0,0,0);
	date=new Date(date);
	
	$scope.incident = {};
	if(incidentToEdit){
		$scope.title = "Edit Incidents/Accidents";
		$scope.incident = incidentToEdit;
		$scope.incident.date = new Date($scope.incident.date);
		date.setHours($scope.incident.date.getHours());
		date.setMinutes($scope.incident.date.getUTCMinutes());
		$scope.time =  date;
	}
	else{
		$scope.title = "Add Incidents/Accidents";
	    date.setHours( 0 );
	    date.setMinutes( 0 );
	    $scope.time = date;
	}
	
	
	$scope.cancel = function(){
		$uibModalInstance.dismiss()
	}
	
	$scope.save = function(){	
		$scope.incident.date.setHours($scope.time.getHours());
		$scope.incident.date.setMinutes($scope.time.getUTCMinutes());
		$uibModalInstance.close($scope.incident);
	}
	
	$scope.getTextEditor = function(field){
		var modalInstance = $uibModal.open({
	        templateUrl: 'froalaTextEditor.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'froalaTextEditorController',
	        resolve : {
	        	text: function(){
		        	var textToEdit = angular.copy($scope.incident[field]);
		        	return textToEdit;
		        }
	        },
	      });
		modalInstance.result.then(function(result){
			$scope.incident[field] = result;
		})
	}
})