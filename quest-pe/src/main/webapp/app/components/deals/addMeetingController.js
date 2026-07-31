app.controller('addMeetingController', function($scope,$uibModalInstance,$uibModal,Company,uiUploader, meetingToEdit,ROOT, $timeout,dealId){
	
	 /***		initialization		***/
	$scope.title = "Add meeting";
	if(meetingToEdit)
		$scope.title = "Edit meeting";
		 
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        toolbarSticky: false,
	        charCounterCount: false,
	        placeholderText: '',
	}
	$scope.meeting = {id : undefined,type : undefined, meetingDate : (new Date()).setHours(0,0,0,0), subject : undefined, attachment : undefined} ;
	
	var companyFactory = new Company();
	companyFactory.getMeetingParameters().then(function(data){
		$scope.meetingParameters=data ;
		
		if(meetingToEdit)
			$scope.meeting = meetingToEdit ;
	})
	
	 /**Close Modal**/
	 $scope.cancel = function(){
		 uiUploader.removeAll();
		 $uibModalInstance.dismiss()
	 };
	 /***	save 	***/
	 $scope.save= function(){
		 companyFactory.saveMeeting(dealId,$scope.meeting).then(function(data){
			 $uibModalInstance.close(data);
		 },function(error){
			 console.log(error);
		 });
	 }

	 /**	to enable modal draggable	**/
	 setTimeout(function () {
		 $scope.draggableModal = {handle: ".modal-header", scroll:false }
		 $('.modal-dialog').draggable($scope.draggableModal);
	 },500);
	 
	 
	 	/***	Uploading document 	***/
	    $scope.filesToUpload = [];
	    
	    $scope.uploadFiles = function() {
	        uiUploader.startUpload({
	            url: ROOT+'/rest/erp/files/upload',
	            concurrency: 2,
	            onProgress: function(file) {
	                $scope.$apply();
	            },
	            onCompleted: function(file, response) {
	                file.documentDto = JSON.parse(response);
	                $scope.meeting.attachment = JSON.parse(response);
	                $scope.filesToUpload = [];
	                uiUploader.files=[];
	                uiUploader.removeFile(file);
	                $scope.$apply();
	                
	            }
	        });
	    };
	    
	    /*** to select files tp upload	****/
	    $timeout(function(){    	
	    	var element = document.getElementById('file');
	    	element.addEventListener('change', function(e) {
	    		var files = e.target.files;
	    		uiUploader.addFiles(files);
	    		$scope.filesToUpload = uiUploader.getFiles();
	    		$scope.$apply();
	    	});
	    });
	    
	    /***	delete document***/
	    $scope.deleteDocument=function(documentId){
	    	$scope.meeting.attachment = undefined;
	    }
	    
	    /***	remove from uploader	***/
	    $scope.removeFromUploader = function(file) {
	        uiUploader.removeFile(file);
	    };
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
			        	var textToEdit = angular.copy($scope.meeting[field]);
			        	return textToEdit;
			        }
		        },
		      });
			modalInstance.result.then(function(result){
				$scope.meeting[field] = result;
			})
		}
})