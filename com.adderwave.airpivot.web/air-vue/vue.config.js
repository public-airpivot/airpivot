const path = require('path')

module.exports = {
  pages: {
    'air-lookup/lookup-main': {
      entry: path.resolve(__dirname, 'src/air-lookup/main.js'),
      template: path.resolve(__dirname, 'public/index.html'),
      filename: 'air-lookup/index.html'
    },
    'air-my/air-my-main': {
      entry: path.resolve(__dirname, 'src/air-my/main.js'),
      template: path.resolve(__dirname, 'public/air-my.html'),
      filename: 'air-my/index.html'
    }
  },

  filenameHashing: false,
  productionSourceMap: false,

  configureWebpack: {
    output: {
      filename: '[name].js',
      chunkFilename: 'js/[name].js'
    }
  },

  css: {
    extract: {
      filename: '[name].css',
      chunkFilename: 'css/[name].css'
    }
  },

  chainWebpack: config => {
    config.optimization.delete('splitChunks')
    config.optimization.delete('runtimeChunk')
  },

  outputDir: path.resolve(__dirname, '../src/main/resources/static/user/vue/air')
}