const { defineConfig } = require('@vue/cli-service')
module.exports = defineConfig({
  transpileDependencies: true,
  outputDir: '../src/main/resources/static/user/ktx/dist',
  publicPath: '/user/ktx/dist/',
  filenameHashing: false
})
