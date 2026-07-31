app.factory('Relation',function(CrmResources){
	
	function Relation(relationData){
		if(relationData){
			this.setData(relationData);
		}
	};
	
	Relation.prototype={
			setData : function(relationData){
				angular.extend(this, relationData);
			},
			getParameters: function() {
            	return CrmResources.contactRelationParameters.get().$promise;
            },
	}
	return Relation;
	
})