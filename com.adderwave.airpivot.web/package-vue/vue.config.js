const path = require('path')

module.exports = {
  pages: {
    'package-lookup/package-lookup-main': {
      entry: path.resolve(__dirname, 'src/package-lookup/main.js'),
      template: path.resolve(__dirname, 'public/index.html'),
      filename: 'package-lookup/index.html'
    },
    'package-my/package-my-main': {
      entry: path.resolve(__dirname, 'src/package-my/main.js'),
      template: path.resolve(__dirname, 'public/package-my.html'),
      filename: 'package-my/index.html'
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

  outputDir: path.resolve(__dirname, '../src/main/resources/static/user/vue/package')
}