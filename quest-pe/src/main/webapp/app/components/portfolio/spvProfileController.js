app.controller("spvProfileController",function ($scope,$location,SPV,AfricinvestEntity,$timeout,$uibModal,$filter,NotificationMsg) {
	/** Initialization **/
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	var spvFactory = new SPV();
	var africinvestFactory = new AfricinvestEntity();
	var getSpvId = function(){
		var params = $location.search();
		if(params && params.id){
			return params.id;
		}
		return null;
	};
	var spvId = getSpvId(); 
	/** get spv Parameters **/
	spvFactory.getSPVParameters().then(function(data){
		$scope.spvParameters = data;
	});
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        placeholderText: '',
	}
	
$scope.refresh = function(){
	$scope.loaderPage = true ; 
	spvFactory.getSPVDetails(spvId).then(function(data){
 		$scope.loaderPage = false ; 
	});
};
$scope.refresh() ; 
$scope.bankAccounts=[];
$scope.banksColumnDefs=[	
	{
		field : 'beneficiaryName',
	    headerCellLabel :'Beneficiary name',
	    minWidth:'150'
	},
	{
		field : 'beneficiaryBank',
	    headerCellLabel :'Benificiary bank',
	    minWidth:'145'
	},
	{
		field : 'accountNumber',
	    headerCellLabel :'Account number',
	    type : 'number',
	    minWidth:'145'
	},
	{
		field : 'adress',
	    headerCellLabel :'Bank\'s adress',
	    type : "string",
	    minWidth:'140',
        cellFilter: 'htmlToPlaintext',
	},
	{
		field : 'codeSWIFT',
	    headerCellLabel :'Code SWIFT',
	    minWidth:'140'
	},
	];

$scope.banksOptions= {
		edit : function(entity){
			$scope.addBank(entity);
		},
		add : function () {
			$scope.addBank();
		},
		remove: function (row) {
			$scope.removeBankAccount(row);
		},
		scrollable:true,
		title : "accounts",
		content : "account",
		withFixedHeaderSmall: true
}

$scope.columnDefsDocumentList = [
                     {
                    	 field: 'name',
                    	 headerCellLabel : 'Document',
                    	 type: 'string',
                    	 minWidth:'130'
                     },
                     {
                    	 field: 'description',
                    	 headerCellLabel : 'Description',
                    	 type : 'string',
                    	 minWidth:'120'
                     },
                     {
                    	  field: 'attachment',
                    	  headerCellLabel : 'Attachement',
                    	  type : 'button',
                    	  cellTemplate : '<div class="ui-grid-cell-contents" ng-show="row.entity.id" style="margin: 0 auto;padding-bottom: 0;padding-top: 2px;">'+
                    	  				'<a class="btn btn-default btn-action" title="Edit" ng-href="/africinvest-erp/rest/erp/files/download/{{row.entity.id}}"><i class="fa fa-download" aria-hidden="true"></i></a>'+
                    	  				'</div>',
                    	  minWidth:'100'
                     }
                     ];

$scope.DataDocumentList = [];
$scope.dataBanking = [];

$scope.documentGridOptions = {
		add: function () {
			$scope.addDocument();
		},
		remove: function (row) {
			$scope.removeDocument(row);
		},
		scrollable:true,
		title: "documents", 
		content: "document",
		withFixedHeaderSmall: true
}
$scope.addDocument = function(){
	
	var modalInstance = $uibModal.open({
		templateUrl: 'addDocuments.html',
		backdrop : false,
		windowClass: 'modal-1',
		controller : 'addDocumentsController',
		resolve : {
			id : function(){
				return $scope.spvid;
			},
		},
	});
	
	modalInstance.result.then(function(result){
		if(result){
			$scope.spvToSave.documents=$scope.spvToSave.documents.concat(result);
			//$scope.refresh() ;
			NotificationMsg.successMsg('Success','Your changes are saved with success');
		}
	})

}

$scope.removeDocument = function(entity){
	var documents=[];
	documents =	$filter("filter")($scope.spvToSave.documents,{id:entity.id});
	if(documents.length >0){
		index=$scope.spvToSave.documents.findIndex(x => x.id==documents[0].id);
		if (index > -1) 
			$scope.spvToSave.documents.splice(index, 1);
	}
}

$scope.addBank = function(bank){
	var modalInstance = $uibModal.open({
        templateUrl: 'addBankAccountSpv.html',
        backdrop : false,
        resolve : {
        	bankToEdit : function(){
        		return angular.copy(bank);
        	}
        },       
        windowClass: 'modal-1',
        controller : 'addBankAccountSpvController',
      });
	
	modalInstance.result.then(function(resultBank){
		if(resultBank){
			var bank=[];
			bank =	$filter("filter")($scope.spvToSave.bankAccounts,{id:resultBank.id});
			if(bank.length >0){
				index=$scope.spvToSave.bankAccounts.findIndex(x => x.id==bank[0].id);
				if (index > -1) 
					$scope.spvToSave.bankAccounts.splice(index, 1);
			}
			$scope.spvToSave.bankAccounts.push(resultBank);
			NotificationMsg.successMsg('Success','Bank account saved successfully');
		}
	})	
}
$scope.removeBankAccount = function(entity){
	spvFactory.removeBankAccount(entity.id).then(function(data){
		spvFactory.getSPVDetails(spvId).then(function(data){
			$scope.spvToSave.bankAccounts=data.bankAccounts;
		})
		
	})
	
}

$scope.documentControl = {addFunction: $scope.addDocument};	
$scope.bankControl = {addFunction: $scope.addBank};	

	
	$scope.getTextEditor = function(field){
		var modalInstance = $uibModal.open({
	        templateUrl: 'froalaTextEditor.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'froalaTextEditorController',
	        resolve : {
	        	text: function(){
		        	var textToEdit = angular.copy($scope.spvToSave[field]);
		        	return textToEdit;
		        }
	        },
	      });
		modalInstance.result.then(function(result){
				$scope.spvToSave[field] = result;
		})
	}
	
	//***	refresh directors 	****
			$scope.refreshDirectorsParameters = function(word,idx){
				if(word){
					$scope.showDirectorLoader = true ;
					africinvestFactory.getFoundContactsUsers(word).then(function(data){
						$scope.directors =[];
						$scope.directors = data;
						$timeout(function(){
							$scope.showDirectorLoader = false ;
						},1500);
					})
				}
			} 
			
			$scope.refreshAuthorizedSignatoriesParameters = function(word,idx){
				if(word){
					$scope.showAuthorizedSignatoriesLoader = true ;
					africinvestFactory.getFoundContactsUsers(word).then(function(data){
						$scope.authorizedSignatories =[];
						$scope.authorizedSignatories = data;
						$timeout(function(){
							$scope.showAuthorizedSignatoriesLoader = false ;
						},1500);
					})
				}
			} 
			$scope.refreshNamesSignatoriesParameters = function(word,idx){
				if(word){
					$scope.showNamesSignatoriesLoader = true ;
					africinvestFactory.getFoundContactsUsers(word).then(function(data){
						$scope.namesSignatories =[];
						$scope.namesSignatories = data;
						$timeout(function(){
							$scope.showNamesSignatoriesLoader = false ;
						},1500);
					})
				}
			}
	
			/***	add Summarized Contact	***/
			$scope.addSummarizedContact=function(field){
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
						var contact = {
								id : result.id,
								name : result.firstName+" "+result.lastName,
								}
						$scope.spvToSave[field].push(contact);
					}
				})
			}
	
	
	$scope.save = function(){
		$scope.loaderPage = true ;
		spvFactory.saveSPV( $scope.spvToSave).then(function(data){
			$scope.spvToSave = data;
    		$scope.loaderPage = false ;
    		NotificationMsg.successMsg('Success','Spv details are successfully saved');
    	});
    }
	
$scope.spvToSave={};
spvFactory.getSPVDetails(spvId).then(function(data){
	$scope.spvToSave=data;
})
});