app.controller('addShareholdersController',function(ROOT,uiUploader,$scope,$uibModalInstance,$timeout,$uibModal,$filter, shareholderToEdit, dealId,sharholders,allShareholders,Company, AfricinvestEntity){
	
	/** Initialization **/
	
	$scope.title ="Add Shareholders" ;
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        toolbarSticky: false,
	        charCounterCount: false,
	        placeholderText: '',
	}
	if(shareholderToEdit)
		$scope.title ="Edit Shareholders" ;
	$scope.shareholder= { type : undefined, date : (new Date()).setHours(0,0,0,0), shareholder : undefined, pep : false, integrityIssues : false};
	
	var companyFactory = new Company() ;
	var africinvestEntityFactory = new AfricinvestEntity() ;
	
	$scope.nameListParameters = [] ;
	$scope.refreshNameList = function(word){
		$scope.otherShareholder = {
				name : "Other shareholders",
				id : "",
				type : 'OTHER'
		};
		$scope.nameListParameters = [];
		$scope.other = [];
		$scope.other.push($scope.otherShareholder);
		$scope.nameListParameters = [...$scope.other];
		if(word){
			$scope.showNameSpinner = true ;
			africinvestEntityFactory.getFoundInvestorsFundsCompaniesOtherCompaniesContactsUsers(word).then(function(data){
				$scope.nameListParameters = data ; 
				$scope.nameListParameters.push(...$scope.other);
				$timeout(function(){					
					$scope.showNameSpinner = false;
				},700);
			})
		}
	}
	$scope.deleted = []
	var shareholdersToDelete = [];
	$scope.deleteShareholder = function(share){
		var modalInstance = $uibModal.open({
	        templateUrl: 'alert.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'alertController',
	     });
		modalInstance.result.then(function(result){
			if(result == true){
				$scope.deleted[share.id] = true;
				shareholdersToDelete.push(share.id);
			}
		})
	}
	
	companyFactory.getShareholderParameters().then(function(data){
		
		$scope.shareholderParameters = data ;
		$scope.history = [];
		if(shareholderToEdit){
			if(shareholderToEdit.shareholder)
				$scope.nameListParameters.push(shareholderToEdit.shareholder) ;
			else{
				shareholderToEdit.shareholder = {name:'',id:undefined,type:'OTHER'};
				shareholderToEdit.shareholder.name = "Other shareholders";
			}

			$scope.shareholder=shareholderToEdit ;
			for(var i = 0; i < allShareholders.length ; i++){
				if(allShareholders[i].shareholder != null && $scope.shareholder.shareholder != null){
					if(allShareholders[i].shareholder.name === $scope.shareholder.shareholder.name){
						$scope.history.push(allShareholders[i]);
					}
				}else if(allShareholders[i].shareholder == null && $scope.shareholder.shareholder.id == undefined){
					$scope.history.push(allShareholders[i]);
				}
			}
		}
	}) 
	
	/**	to enable modal draggable	**/
	setTimeout(function () {
		$scope.draggableModal = {handle: ".modal-header", scroll:false }
		$('.modal-dialog').draggable($scope.draggableModal);
	},500);
	
	/** Close Modal **/
	$scope.cancel = function(){
		 $uibModalInstance.dismiss()
	};
	
	$scope.existingName = function(item){
		for(var i = 0 ; i <  sharholders.length ; i++) {
			
		
			if(item.date.getTime){
				var itemDate = $filter('date')(new Date(item.date.getTime()),'MM/dd/yyyy');
			}else{
				itemDate = $filter('date')(new Date(item.date),'MM/dd/yyyy');
			}
			if(sharholders[i].shareholder != null && item.shareholder != null){
				if(sharholders[i].shareholder.name === item.shareholder.name && itemDate === ($filter('date')(new Date(sharholders[i].date),'MM/dd/yyyy')) ){
					return i;
				}
			}else if(sharholders[i].shareholder == null && item.shareholder.id == undefined){
				return i;
			}
		}
		return -1;
	}
	
	$scope.save = function(){
		if(typeof($scope.shareholder.sharesCount)=='undefined')
			$scope.shareholder.sharesCount=0;
		if(dealId){
			var index = $scope.existingName($scope.shareholder);
			$scope.companyShareholder = {};
			$scope.companyShareholder.shareholder = $scope.shareholder;
			$scope.companyShareholder.shareholdersToDelete = shareholdersToDelete;
			if(index == -1){
				companyFactory.saveShareholder(dealId,$scope.companyShareholder).then(function(data){
					$uibModalInstance.close(data);
				})
			}else{
				$scope.shareholder.id = sharholders[index].id;
				$scope.companyShareholder = {};
				$scope.companyShareholder.shareholder = $scope.shareholder;
				$scope.companyShareholder.shareholdersToDelete = shareholdersToDelete;
				companyFactory.saveShareholder(dealId,$scope.companyShareholder).then(function(data){
					$uibModalInstance.close(data);
				})
			}
		}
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
					$scope.shareholder.shareholder = $scope.otherCompany;
					$scope.nameListParameters.push($scope.otherCompany);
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
					$scope.shareholder.shareholder = $scope.contact;
					$scope.nameListParameters.push($scope.contact);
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
			        	var textToEdit = angular.copy($scope.shareholder[field]);
			        	return textToEdit;
			        }
		        },
		      });
			modalInstance.result.then(function(result){
				$scope.shareholder[field] = result;
			})
		}
		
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
	                if(!$scope.shareholder.documents)
	                	$scope.shareholder.documents=[];
	                file.documentDto = JSON.parse(response);
	                $scope.shareholder.documents.push(JSON.parse(response));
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
	    	var filtredArray = $scope.shareholder.documents.filter(function(item){
	    		if (item.id != documentId)
	    		 return  item;
	    	});
	    	 $scope.shareholder.documents = filtredArray;
	    }
	    
	    /***	remove from uploader	***/
	    $scope.removeFromUploader = function(file) {
	        uiUploader.removeFile(file);
	    };
		
});