app.controller("profileRelationPerfundsController",function($scope,$uibModal,Investor,NotificationMsg,$timeout){
	
	var investorFactory = new Investor();
	$scope.itemsPerPage = 20;
	
	$scope.showGrid=false ;
	
	$scope.refreshGrid = function(page,itemsPerPage){
		$scope.loaderPage = true;
		$timeout(function(){
		investorFactory.getFundContactsByInvestorId($scope.investorId,page,itemsPerPage).then(function(data){
			$scope.data = data.results;
			$scope.paginationOptions={
					totalItems: data.count,
					getPage:function(newPage){
						$scope.refreshGrid(newPage,$scope.paginationOptions.itemsPerPage) 
					},
					itemsPerPage : itemsPerPage
			}
			$scope.showGrid=true ;
			$scope.loaderPage = false;
		})
		}, 500);
	}
	
	$scope.contactsColumnDefs = [
		{
			field: 'fund.name',
			displayName: 'Fund Name',
		    headerCellLabel : 'Fund Name',
		    type : 'string',
		    minWidth:'120'
		},
		{
			field: 'fundRaising',
		    headerCellLabel : 'Fund Raising',
		    isMultiple: true,
		    type: 'object',
		    cellClass:'multiple-col',
		    cellTemplate : '<div class="content-participant">'+
						   '	<span class="{{col.field}} row-col">'+
						   '		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
						   '			{{grid.appScope.acMember(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
						   '		</span>'+
						   '	</span>'+
						   '</div>'+
						   '<div class="content-popover">'+
						   '	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" popover-append-to-body="true" uib-popover-template="\'acMemberTpl.html\'" popover-placement="bottom-left"></i>'+
						   '	<script type="text/ng-template" id="acMemberTpl.html">'+
						   '    	<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.firstName +" "+ item.lastName + " (" + item.employedBy +") ."}}</span>' +
						   '	</script>'+
						   '</div>',
		    columnFunctions :	{
		    	acMember : function(member){
		    		return member.firstName+" "+ member.lastName +  "( " +  member.employedBy + ")"; 
		    	}
		    },
		    minWidth:'130'
		},
		{
			field: 'acMember',
		    headerCellLabel : 'AC Member',
		    isMultiple: true,
		    type: 'object',
		    cellClass:'multiple-col',
		    cellTemplate : '<div class="content-participant">'+
						   '	<span class="{{col.field}} row-col">'+
						   '		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
						   '			{{grid.appScope.acMember(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
						   '		</span>'+
						   '	</span>'+
						   '</div>'+
						   '<div class="content-popover">'+
						   '	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" popover-append-to-body="true" uib-popover-template="\'acMemberTpl.html\'" popover-placement="bottom-left"></i>'+
						   '	<script type="text/ng-template" id="acMemberTpl.html">'+
						   '    	<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.firstName +" "+ item.lastName + " (" + item.employedBy +") ."}}</span>' +
						   '	</script>'+
						   '</div>',
		    columnFunctions :	{
		    	acMember : function(member){
		    		return member.firstName+" "+ member.lastName +  "( " +  member.employedBy + ")"; 
		    	}
		    },
		    minWidth:'130'
		},
		{
			field: 'proxyAcMember',
		    headerCellLabel : 'Proxy AC Member',
		    isMultiple: true,
		    type: 'object',
		    cellClass:'multiple-col',
	       	cellTemplate : '<div class="content-participant">'+
	       				   '	<span class="{{col.field}} row-col">'+
	       				   '		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
	       				   '			{{grid.appScope.proxyAcMember(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
	       				   '		</span>'+
	       				   '	</span>'+
	       				   '</div>'+
	       				   '<div class="content-popover">'+
	       				   '	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" popover-append-to-body="true" uib-popover-template="\'proxyMemberTpl.html\'" popover-placement="bottom-left"></i>'+
	       				   '	<script type="text/ng-template" id="proxyMemberTpl.html">'+
	       				   '    	<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.firstName +" "+ item.lastName + " (" + item.employedBy +") ."}}</span>' +
	       				   '	</script>'+
	       				   '</div>',
		    columnFunctions :	{
		    	proxyAcMember : function(member){
		    		return member.firstName+" "+ member.lastName +  "( " +  member.employedBy + ")"; 
		    	}
		    },
		    minWidth:'140'
		},
		{
			field: 'signatory',
		    headerCellLabel : 'Signatory',
		    isMultiple: true,
		    type: 'object',
		    cellClass:'multiple-col',
		    cellTemplate : '<div class="content-participant">'+
		    			   '	<span class="{{col.field}} row-col">'+
		    			   '		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
		    			   '			{{grid.appScope.signatory(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
		    			   '		</span>'+
		    			   '	</span>'+
		    			   '</div>'+
		    			   '<div class="content-popover">'+
		    			   '	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" popover-append-to-body="true" uib-popover-template="\'signatoryTpl.html\'" popover-placement="bottom-left"></i>'+
		    			   '	<script type="text/ng-template" id="signatoryTpl.html">'+
		    			   '    	<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.firstName +" "+ item.lastName + " (" + item.employedBy +") ."}}</span>' +
		    			   '	</script>'+
		    			   '</div>',
		    columnFunctions :	{
		    	signatory : function(member){
		    		return member.firstName+" "+ member.lastName +  "( " +  member.employedBy + ")"; 
		    	}
		    },
		    minWidth:'120'
		},
		{
			field: 'monitoring',
			headerCellLabel : 'Monitoring',
		    isMultiple: true,
		    type: 'object',
		    cellClass:'multiple-col',
	       	cellTemplate : '<div class="content-participant">'+
	       				   '	<span class="{{col.field}} row-col">'+
	       				   '		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
	       				   '			{{grid.appScope.monitoring(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
	       				   '		</span>'+
	       				   '	</span>'+
	       				   '</div>'+
	       				   '<div class="content-popover">'+
	       				   '	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" popover-append-to-body="true" uib-popover-template="\'monitoringTpl.html\'" popover-placement="bottom-left"></i>'+
	       				   '	<script type="text/ng-template" id="monitoringTpl.html">'+
	       				   '    	<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.firstName +" "+ item.lastName + " (" + item.employedBy +") ."}}</span>' +
	       				   '	</script>'+
	       				   '</div>',
		                   columnFunctions :	{
		                	   monitoring : function(member){
		                		   return member.firstName+" "+ member.lastName +  "( " +  member.employedBy + ")"; 
		                	   }
		                   },
		    minWidth:'120'
		},
		{
			field: 'administration',
		    headerCellLabel : 'Administration',
		    isMultiple: true,
		    type: 'object',
		    cellClass:'multiple-col',
		    cellTemplate : '<div class="content-participant">'+
						   '	<span class="{{col.field}} row-col">'+
						   '		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
						   '			{{grid.appScope.administration(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
						   '		</span>'+
						   '	</span>'+
						   '</div>'+
						   '<div class="content-popover">'+
						   '	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" popover-append-to-body="true" aria-hidden="true" uib-popover-template="\'administrationTpl.html\'" popover-placement="bottom-left"></i>'+
						   '	<script type="text/ng-template" id="administrationTpl.html">'+
						   '    	<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.firstName +" "+ item.lastName + " (" + item.employedBy +") ."}}</span>' +
						   '	</script>'+
						   '</div>',
		                   columnFunctions :	{
		                	   administration : function(member){
		                		   return member.firstName+" "+ member.lastName +  "( " +  member.employedBy + ")"; 
		                	   }
		                   },
		    minWidth:'120'
		},
		{
			field: 'capitalCalls',
			headerCellLabel : 'Capital Calls',
		    isMultiple: true,
		    type: 'object',
		    cellClass:'multiple-col',
		    cellTemplate : '<div class="content-participant">'+
						   '	<span class="{{col.field}} row-col">'+
						   '		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
						   '			{{grid.appScope.capitalCalls(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
						   '		</span>'+
						   '	</span>'+
						   '</div>'+
						   '<div class="content-popover">'+
						   '	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" popover-append-to-body="true" aria-hidden="true" uib-popover-template="\'capitalCallsTpl.html\'" popover-placement="bottom-left"></i>'+
						   '	<script type="text/ng-template" id="capitalCallsTpl.html">'+
						   '    	<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.firstName +" "+ item.lastName + " (" + item.employedBy +") ."}}</span>' +
						   '	</script>'+
						   '</div>',
		                   columnFunctions :	{
		                	   capitalCalls : function(member){
		                		   return member.firstName+" "+ member.lastName +  "( " +  member.employedBy + ")"; 
		                	   }
		                   },
		    minWidth:'120'                
		},
		{
			field: 'legal',
		    headerCellLabel : 'Legal',
		    isMultiple: true,
		    type: 'object',
		    cellClass:'multiple-col',
		    cellTemplate : '<div class="content-participant">'+
						   '	<span class="{{col.field}} row-col">'+
						   '		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
						   '			{{grid.appScope.legal(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
						   '		</span>'+
						   '	</span>'+
						   '</div>'+
						   '<div class="content-popover">'+
						   '	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" popover-append-to-body="true" aria-hidden="true" uib-popover-template="\'legalTpl.html\'" popover-placement="bottom-left"></i>'+
						   '	<script type="text/ng-template" id="legalTpl.html">'+
						   '    	<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.firstName +" "+ item.lastName + " (" + item.employedBy +") ."}}</span>' +
						   '	</script>'+
						   '</div>',
		                   columnFunctions :	{
		                	   legal : function(member){
		                		   return member.firstName+" "+ member.lastName +  "( " +  member.employedBy + ")"; 
		                	   }
		                   },
		    minWidth:'120'
		}
		];
	
		$scope.refreshGrid(1,$scope.itemsPerPage);

		$scope.contactsOptions= {
				edit : function(entity){
					$scope.addContact(entity);
				},
				add : function () {
					$scope.addContact();
				},
				scrollable:true,
				title : "contacts",
				content: "contact"
		}
		
		
		$scope.addContact = function (contact){
			var modalInstance = $uibModal.open({
		        templateUrl: 'addInvestorContacts.html',
		        backdrop : false,
		        resolve : {
		        	contactToEdit : function(){
		        		return angular.copy(contact);
		        	},
		        	investorId : function(){
			        	return $scope.investorId;
			        }
		        },
		        windowClass: 'modal-1',
		        controller : 'addInvestorContactsController',
		      });
			
			modalInstance.result.then(function(resultContact){
				if(resultContact){
					$scope.refreshGrid(1,$scope.itemsPerPage) ;
					NotificationMsg.successMsg('Success','Contact saved successfully saved');
				}
			})	
		}
});