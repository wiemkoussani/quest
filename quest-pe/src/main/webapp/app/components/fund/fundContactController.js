app.controller('fundContactController',function($scope,$uibModal,FundContact,$timeout,NotificationMsg){
	
	/***	initialization	***/
	$scope.fundContactToSave = {};
	var fundContactFactory = new FundContact();
	$scope.loaderPage = true ;
	$scope.showGrid=false ;
	var currentPage =1 ;
	$scope.itemPerPage = 20;

	$scope.refreshGrid = function(page){
		//$scope.showGrid = false ;
		$scope.loaderPage = true ;
		fundContactFactory.getFundContactByFundId($scope.id,page).then(function(data){
			$scope.data = data.results;			
			/***	define pagination option 	***/
    		$scope.paginationOptions={
    				totalItems: data.count,
    				getPage:function(page){
    					currentPage = page;
    					$scope.refreshGrid(page) ;
    				},
    				itemsPerPage : $scope.itemPerPage
    		};
    		$scope.loaderPage = false ;
    		$scope.showGrid = true ; 
    	});
	}
	$scope.refreshGrid(1);
	$scope.options = {
			edit : function(entity){
				$scope.addFundContact(entity);
            },
            add: function () {
            	$scope.addFundContact();
            },
            scrollable:true,
            title: "contacts",
            content: "contact",
            withFixedHeader: true
	};
	$scope.columnDefs = [
		{
			field: 'investor.institutionName',
			displayName: 'Investor Name',
			headerCellLabel : 'Investor Name',
			type : 'string',
			minWidth:'140'
		},
		{
			field: 'fundRaising',
			headerCellLabel : 'Fund Raising',
			isMultiple: true,
			type: 'object',
			minWidth:'130',
			cellClass:'multiple-col',
			cellTemplate :'<div class="content-participant">'+
				'<span class="{{col.field}} row-col">'+
				'<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
				'{{grid.appScope.fundRaising(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
				'</span>'+
				'</span></div>' +
				'<div class="content-popover">'+
				'<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" popover-append-to-body="true" uib-popover-template="\'fundRaisingTpl.html\'" popover-placement="bottom-left"></i>'+
				'<script type="text/ng-template" id="fundRaisingTpl.html">'+
				'<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.firstName + " " + item.lastName + " (" + item.employedBy  + ")."}}</span>' +
				'</script>'+
				'</div>',
			columnFunctions : {
				fundRaising : function(member){
					return member.firstName+" "+ member.lastName + "(" + member.employedBy + ")"; 
				}
			}		  
		},
		{
			field: 'acMember',
			headerCellLabel : 'AC Member',
			isMultiple: true,
			type: 'object',
			minWidth:'120',
			cellClass:'multiple-col',
			cellTemplate :'<div class="content-participant">'+
				'<span class="{{col.field}} row-col">'+
				'<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
				'{{grid.appScope.acMember(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
				'</span>'+
				'</span></div>' +
				'<div class="content-popover">'+
				'<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" popover-append-to-body="true" uib-popover-template="\'acMemberTpl.html\'" popover-placement="bottom-left"></i>'+
				'<script type="text/ng-template" id="acMemberTpl.html">'+
				'<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.firstName + " " + item.lastName + " (" + item.employedBy  + ")."}}</span>' +
				'</script>'+
				'</div>',
			columnFunctions : {
				acMember : function(member){
					return member.firstName+" "+ member.lastName + "(" + member.employedBy + ")"; 
				}
			}		  
		},
		{
			field: 'proxyAcMember',
			headerCellLabel : 'Proxy AC Member',
			isMultiple: true,
			type: 'object',
			minWidth:'150',
			cellClass:'multiple-col',
			cellTemplate :'<div class="content-participant">'+
				'<span class="{{col.field}} row-col">'+
				'<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
				'{{grid.appScope.proxyAcMember(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
				'</span>'+
				'</span></div>' +
				'<div class="content-popover">'+
				'<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" popover-append-to-body="true" uib-popover-template="\'proxyAcMemberTpl.html\'" popover-placement="bottom-left"></i>'+
				'<script type="text/ng-template" id="proxyAcMemberTpl.html">'+
				'<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.firstName + " " + item.lastName + " (" + item.employedBy  + ")."}}</span>' +
				'</script>'+
				'</div>',
			columnFunctions : {
				proxyAcMember : function(member){
					return member.firstName+" "+ member.lastName + "(" + member.employedBy + ")"; 
				}
			}	
		},
		{
			field: 'signatory',
			headerCellLabel : 'Signatory',
			isMultiple: true,
			type: 'object',
			minWidth:'145',
			cellClass:'multiple-col',
			cellTemplate :'<div class="content-participant">'+
				'<span class="{{col.field}} row-col">'+
				'<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
				'{{grid.appScope.signatory(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
				'</span>'+
				'</span></div>' +
				'<div class="content-popover">'+
				'<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" popover-append-to-body="true" uib-popover-template="\'signatoryTpl.html\'" popover-placement="bottom-left"></i>'+
				'<script type="text/ng-template" id="signatoryTpl.html">'+
				'<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.firstName + " " + item.lastName + " (" + item.employedBy  + ")."}}</span>' +
				'</script>'+
				'</div>',	 
			columnFunctions : {
				signatory : function(member){
			    	return member.firstName+" "+ member.lastName + "(" + member.employedBy + ")"; 
			    }
			}	
		},
		{
			field: 'monitoring',
			headerCellLabel : 'Monitoring',
			isMultiple: true,
			type: 'object',
			minWidth:'140',
			cellClass:'multiple-col',
			cellTemplate :'<div class="content-participant">'+
				'<span class="{{col.field}} row-col">'+
				'<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
				'{{grid.appScope.monitoring(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
				'</span>'+
				'</span></div>' +
				'<div class="content-popover">'+
				'<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" popover-append-to-body="true" uib-popover-template="\'monitoringTpl.html\'" popover-placement="bottom-left"></i>'+
				'<script type="text/ng-template" id="monitoringTpl.html">'+
				'<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.firstName + " " + item.lastName + " (" + item.employedBy  + ")."}}</span>' +
				'</script>'+
				'</div>',
			columnFunctions : {
				monitoring : function(member){
					return member.firstName+" "+ member.lastName + "(" + member.employedBy + ")"; 
				}
			}	
		},
		{
			field: 'administration',
			headerCellLabel : 'Administration',
			isMultiple: true,
			type: 'object',
			minWidth:'160',
			cellClass:'multiple-col',
			cellTemplate :'<div class="content-participant">'+
				'<span class="{{col.field}} row-col">'+
				'<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
				'{{grid.appScope.administration(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
				'</span>'+
				'</span></div>' +
				'<div class="content-popover">'+
				'<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" popover-append-to-body="true" uib-popover-template="\'administrationTpl.html\'" popover-placement="bottom-left"></i>'+
				'<script type="text/ng-template" id="administrationTpl.html">'+
				'<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.firstName + " " + item.lastName + " (" + item.employedBy  + ")."}}</span>' +
				'</script>'+
				'</div>',
			columnFunctions : {
				administration : function(member){
					return member.firstName+" "+ member.lastName + "(" + member.employedBy + ")"; 
				}
			}	
		},
		{
			field: 'capitalCalls',
			headerCellLabel : 'Capital Calls',
			isMultiple: true,
			type: 'object',
			minWidth:'120',
			cellClass:'multiple-col',
			cellTemplate :'<div class="content-participant">'+
		    	'<span class="{{col.field}} row-col">'+
		        '<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
		        '{{grid.appScope.capitalCalls(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
		        '</span>'+
		        '</span></div>' +
		        '<div class="content-popover">'+
		        '<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" popover-append-to-body="true" uib-popover-template="\'capitalCallsTpl.html\'" popover-placement="bottom-left"></i>'+
		        '<script type="text/ng-template" id="capitalCallsTpl.html">'+
		        '<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.firstName + " " + item.lastName + " (" + item.employedBy  + ")."}}</span>' +
		        '</script>'+
		        '</div>' ,
		    columnFunctions : {
		    	capitalCalls : function(member){
		    		return member.firstName+" "+ member.lastName + "(" + member.employedBy + ")"; 
		    	}
		    }	
		},
		{
			field: 'legal',
			headerCellLabel : 'Legal',
			isMultiple: true,
			type: 'object',
			minWidth:'120',
			cellClass:'multiple-col',
			cellTemplate :'<div class="content-participant">'+
				'<span class="{{col.field}} row-col">'+
			    '<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
			    '{{grid.appScope.legal(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
			    '</span>'+
			    '</span></div>' +
			    '<div class="content-popover">'+
			    '<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" popover-append-to-body="true" uib-popover-template="\'legalTpl.html\'" popover-placement="bottom-left"></i>'+
			    '<script type="text/ng-template" id="legalTpl.html">'+
			    '<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.firstName + " " + item.lastName + " (" + item.employedBy  + ")."}}</span>' +
			    '</script>'+
			    '</div>',
			columnFunctions : {
				legal : function(member){
						return member.firstName+" "+ member.lastName + "(" + member.employedBy + ")"; 
				}
			}	
		},
		];
	/** Modal Add new Capital Call **/
	$scope.addFundContact = function(entity) {
		var modalInstance = $uibModal.open({
	        templateUrl: 'addFundContact.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        resolve : {
		        entity : function(){
		        	return entity ;
		        },
		        id : function(){
	        		return $scope.id;
	        	},
	        },
	        controller : 'addFundContactController',
	      });
		
		modalInstance.result.then(function(result){
				if(result){
					if(entity){
						$scope.refreshGrid(currentPage);
					}
					else
						$scope.refreshGrid(1);
					NotificationMsg.successMsg('Success','Your changes are saved with success');
				}				
			})
    }
})