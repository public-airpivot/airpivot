const { defineConfig } = require('@vue/cli-service')
module.exports = defineConfig({
  transpileDependencies: true,
  outputDir: '../src/main/resources/static/user/hotel/dist',
  publicPath: '/user/hotel/dist/',
  filenameHashing: false
})
