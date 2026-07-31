/**********************************		new Code		*******************/
app.factory('ConfigurationTree',['ParameterResources',function(ParameterResources){
	
    function ConfigurationTree(configurationTreeData) {
        if (configurationTreeData) {
            this.setData(configurationTreeData);
        }
    };
	
    ConfigurationTree.prototype ={
    		setData: function(configurationTreeData) {
    			angular.extend(this, configurationTreeData);
    		},
            getConfigurationTree: function() {
                return ParameterResources.configurationTree.get().$promise;
            },
            save: function(configurationTree) {
            	return ParameterResources.configurationTree.save({criteria:'tree'},configurationTree).$promise;
            },
    }
    return ConfigurationTree;
}])