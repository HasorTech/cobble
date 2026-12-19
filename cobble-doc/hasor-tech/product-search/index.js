// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
const {NormalModuleReplacementPlugin} = require('webpack');

// Both the navbar and the full results page import the same provider.
// Only intercept the plugin's own imports, leaving its UI and indexer intact.
module.exports = function productSearch() {
    return {
        name: 'hasor-product-search',
        configureWebpack() {
            const providers = /^(?:\.\.\/searchByWorker|\.\.\/\.\.\/utils\/SearchSourceFactory)$/;
            return {plugins: [new NormalModuleReplacementPlugin(providers, resource => {
                if (!/[\\/]@easyops-cn[\\/]docusaurus-search-local[\\/]/.test(resource.context)) return;
                resource.request = resource.request.endsWith('searchByWorker')
                    ? require.resolve('./worker.js') : require.resolve('./factory.js');
            })]};
        },
    };
};
