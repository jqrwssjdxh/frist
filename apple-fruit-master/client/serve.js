const { execSync } = require('child_process')
const Webpack = require('webpack')
const WebpackDevServer = require('webpack-dev-server')
const config = require('./webpack.config.js')

const PORT = config.devServer?.port || 8092

// 启动前自动杀掉占用端口的进程
try {
  const result = execSync(
    `netstat -ano | findstr "LISTENING" | findstr ":${PORT}"`,
    { encoding: 'utf8', timeout: 3000 }
  )
  const lines = result.trim().split('\n')
  for (const line of lines) {
    const parts = line.trim().split(/\s+/)
    const pid = parts[parts.length - 1]
    if (pid && pid !== '0') {
      try {
        execSync(`taskkill /F /PID ${pid}`, { stdio: 'ignore', timeout: 3000 })
        console.log(`  已释放端口 ${PORT} (PID ${pid})`)
      } catch (_) {
        // 可能权限不够，忽略
      }
    }
  }
} catch (_) {
  // 端口未被占用，正常启动
}

const compiler = Webpack(config)
const server = new WebpackDevServer(config.devServer, compiler)

server.startCallback((err) => {
  if (err) {
    console.error('启动失败:', err)
    process.exit(1)
  }
  console.log(`\n  🍎 客户端已启动: http://localhost:${PORT}\n`)
})
