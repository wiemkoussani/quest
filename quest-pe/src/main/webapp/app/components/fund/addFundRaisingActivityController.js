app.controller('addFundRaisingActivityController',function($scope,$uibModalInstance,uibDateParser,uiUploader,$timeout,Fund,FundRaisingActivity,Activity,immediatelySaveActivity,activity,id,$uibModal,ROOT,AfricinvestEntity){
	
	/**	Initialization **/
	
	var fundFactory = new Fund();
	var africinvestEntityFactory = new AfricinvestEntity() ;
	var activityFactory = new Activity();
	$scope.fund = false;
	$scope.activity = { introducedDate : (new Date()).setHours(0,0,0,0),type : undefined,fundRaising: true, externalParticipants : [], internalParticipants : [], relatedTo: [], subject: undefined, notes : undefined ,introducer:undefined, documents:[]};
	if(!activity)
		$scope.title = "Add fund raising activity";
	else
		$scope.title = "Edit fund raising activity";
	
	
	
	activityFactory.getActivityTypes().then(function(data){
		$scope.types = data ;
		if(activity){
			$scope.activity=activity;
		}
		if(id != -1 && $scope.activity.relatedTo.length == 0){
			$scope.fund = !$scope.fund;
			fundFactory.getFund(id).then(function(data){
				data.status='inactive';
				$scope.activity.relatedTo.push(data);
			})
		}
	});
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        toolbarSticky: false,
	        charCounterCount: false,
	        placeholderText: ''
	}
	/***	refresh related to list	****/
	$scope.relatedToList = [] ;
	
	$scope.refreshRelatedTo = function(word){
		$scope.relatedToList = [];
		if(word){
			$scope.showRelatedToLoader = true ;
			africinvestEntityFactory.getFoundInvestorsCompaniesOtherCompaniesContactsTagsFunds(word).then(function(data){
				$scope.relatedToList = data ;
				$timeout(function(){
					$scope.showRelatedToLoader = false ;
				},1700);
			})
		}
	}
	
	$scope.refreshExternalParticipants = function(word){
		$scope.externalParticipantsList = [];
		if(word){
			$scope.externalParticipantLoader = true ;
			africinvestEntityFactory.getContacts(word).then(function(data){
				$scope.externalParticipantsList = data ;
				$timeout(function(){					
					$scope.externalParticipantLoader = false ;
				},1500);
			})
		}
	}
	$scope.refreshInternalParticipants = function(word){
		$scope.internalParticipantsList = [];
		if(word){
			$scope.internalParticipantLoader = true ;
			africinvestEntityFactory.getUsers(word).then(function(data){
				$scope.internalParticipantsList = data ;
				$timeout(function(){					
					$scope.internalParticipantLoader = false ;
				},1500);
			})
		}
	}
	
	$scope.createdByList = [];
	$scope.refreshCreatedBy = function(word){
		if(word){
			$scope.showSpinner = true ;
			africinvestEntityFactory.getFoundUsers(word).then(function(data){
				$scope.createdByList = [];
				$scope.createdByList = data ;
				$timeout(function(){					
					$scope.showSpinner = false ;
				},700);
			})
		}
	}
	/**	transform tag to related to object**/
	  $scope.transformTagTorelatedToObject = function (newTag) {
		  if(newTag.startsWith("#")){
			  var item = { id:null, name: newTag};
			  return item;
		  }
		  return null;
	  };
	
	/**	date picker**/
	$scope.changeModal = function(date){
		  $scope.activity.introducedDate = date ;
	}
	
	 /**Close Modal**/
	 $scope.cancel = function(){
		 uiUploader.removeAll();
		 $uibModalInstance.dismiss()
	 };
	 
	 /** save **/
	 $scope.save = function(){
		 uiUploader.removeAll();
		 if(immediatelySaveActivity==false){
			 /**	don't save directly and return the activity to add contact interface 	**/
			 $uibModalInstance.close($scope.activity);
		 }else if (immediatelySaveActivity==true){
			 activityFactory.save($scope.activity).then(function(data){
				 $uibModalInstance.close(data);
			 },function(error){
				 alert(error);
			 });
		 }
	 };
	
	 /**	to enable modal draggable	**/
    setTimeout(function () {
    	$scope.draggableModal = {handle: ".modal-header", scroll:false };
    	$('.modal-dialog').draggable($scope.draggableModal);
    },500);
    
    
   /***	Up loading files 	****/
    
    $scope.filesToUpload = [];
    
    $scope.uploadFiles = function() {
        uiUploader.startUpload({
            url: ROOT+'rest/erp/files/upload',
            concurrency: 2,
            onProgress: function(file) {
                $scope.$apply();
            },
            onCompleted: function(file, response) {
                if(!$scope.activity.documents)
                	$scope.activity.documents=[];
                file.documentDto = JSON.parse(response);
                $scope.activity.documents.push(JSON.parse(response));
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
    	var filtredArray = $scope.activity.documents.filter(function(item){
    		if (item.id != documentId)
    		 return  item;
    	});
    	 $scope.activity.documents = filtredArray;
    }
    
    /***	remove from uploader	***/
    $scope.removeFromUploader = function(file) {
        uiUploader.removeFile(file);
    };
    
    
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
				$scope.activityParameters.externalParticipantsList.push(result);
				$scope.activity.externalParticipants.push(result);
			}
		})
	}
	
	/***	Related To	***/
	$scope.selectItem = function(){
		angular.element("#related-to span.ui-select-match-item").each(function(){
			if ($(this).context.children[1].textContent.startsWith('#'))
				$(this).addClass('hashtags-item');
		});
	}
	 $scope.getTextEditor = function(field){
			var modalInstance = $uibModal.open({
		        templateUrl: 'froalaTextEditor.html',
		        backdrop : false,
		        windowClass: 'modal-1',
		        controller : 'froalaTextEditorController',
		        resolve : {
		        	text: function(){
			        	var textToEdit = angular.copy($scope.activity[field]);
			        	return textToEdit;
			        }
		        },
		      });
			modalInstance.result.then(function(result){
				$scope.activity[field] = result;
			})
		}
	 
	
})