import { spawn, execFileSync } from 'node:child_process'
import { randomUUID } from 'node:crypto'
import { createServer } from 'node:net'
import { resolve } from 'node:path'
import { createWriteStream, existsSync } from 'node:fs'
import process from 'node:process'

const name = `wms-browser-${randomUUID().slice(0, 8)}`
const password = randomUUID()
const processes = []
const jar = resolve('../backend/target/warehouse-management-0.0.1-SNAPSHOT.jar')
if (!existsSync(jar)) throw new Error('Run ./mvnw package in backend/ first')
const docker = (...args) => execFileSync('docker', args, { encoding: 'utf8' }).trim()

async function port() {
  const server = createServer()
  await new Promise((resolve) => server.listen(0, '127.0.0.1', resolve))
  const result = server.address().port
  await new Promise((resolve) => server.close(resolve))
  return result
}
function launch(command, args, env, log) {
  const child = spawn(command, args, { env: { ...process.env, ...env }, stdio: ['ignore', 'pipe', 'pipe'] })
  const output = createWriteStream(log)
  child.stdout.pipe(output)
  child.stderr.pipe(output)
  processes.push(child)
  return child
}
async function ready(url, child) {
  for (let attempt = 0; attempt < 160; attempt++) {
    if (child.exitCode !== null) throw new Error(`Server exited while starting ${url}`)
    try { if ((await fetch(url)).ok) return } catch { /* Wait for server startup. */ }
    await new Promise((resolve) => setTimeout(resolve, 250))
  }
  throw new Error(`Server startup timed out: ${url}`)
}

try {
  docker('run', '--rm', '-d', '--name', name, '-e', 'POSTGRES_DB=wms_browser', '-e', 'POSTGRES_USER=warehouse',
    '-e', `POSTGRES_PASSWORD=${password}`, '-p', '127.0.0.1::5432', 'postgres:18-alpine')
  const databasePort = docker('port', name, '5432/tcp').split(':').at(-1)
  let databaseReady = false
  for (let attempt = 0; attempt < 120; attempt++) {
    try {
      docker('exec', name, 'pg_isready', '-h', '127.0.0.1', '-U', 'warehouse', '-d', 'wms_browser')
      databaseReady = true
      break
    } catch { await new Promise((resolve) => setTimeout(resolve, 250)) }
  }
  if (!databaseReady) throw new Error('PostgreSQL startup timed out')
  const backendPort = await port()
  const frontendPort = await port()
  const java = process.env.JAVA_HOME ? resolve(process.env.JAVA_HOME, 'bin/java') : 'java'
  const backend = launch(java, ['-jar', jar, `--server.port=${backendPort}`], {
    DATABASE_URL: `jdbc:postgresql://localhost:${databasePort}/wms_browser`,
    DATABASE_USERNAME: 'warehouse', DATABASE_PASSWORD: password,
    INITIAL_ADMIN_USERNAME: 'browser_admin', INITIAL_ADMIN_EMAIL: 'browser@example.test', INITIAL_ADMIN_PASSWORD: password,
    CORS_ALLOWED_ORIGINS: `http://127.0.0.1:${frontendPort}`,
    SESSION_COOKIE_SECURE: 'false',
  }, '../backend/target/browser-backend.log')
  await ready(`http://localhost:${backendPort}/actuator/health`, backend)
  const frontend = launch(process.execPath, ['node_modules/vite/bin/vite.js', '--host', '127.0.0.1', '--port', String(frontendPort)], {
    WMS_API_PROXY_TARGET: `http://localhost:${backendPort}`,
    VITE_API_BASE_URL: '/api',
  }, '../backend/target/browser-frontend.log')
  await ready(`http://127.0.0.1:${frontendPort}`, frontend)
  const tests = spawn(process.execPath, ['node_modules/@playwright/test/cli.js', 'test'], {
    env: { ...process.env, E2E_BASE_URL: `http://127.0.0.1:${frontendPort}`, E2E_PASSWORD: password },
    stdio: 'inherit',
  })
  process.exitCode = await new Promise((resolve) => tests.on('exit', resolve))
} finally {
  for (const child of processes.reverse()) {
    if (child.exitCode === null) {
      child.kill('SIGTERM')
      await Promise.race([new Promise((resolve) => child.once('exit', resolve)), new Promise((resolve) => setTimeout(resolve, 5000))])
      if (child.exitCode === null) child.kill('SIGKILL')
    }
  }
  try { docker('rm', '-f', name) } catch { /* Container may already have stopped. */ }
}
