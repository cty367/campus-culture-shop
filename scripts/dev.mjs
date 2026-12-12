// AI 辅助生成：Kimi Work 本地预览启动器，转发 host/port 给 Spring Boot。
import { spawn } from 'node:child_process';

const args = process.argv.slice(2);
let host = '0.0.0.0';
let port = '7100';

for (let i = 0; i < args.length; i += 1) {
  if ((args[i] === '--host' || args[i] === '-H') && args[i + 1]) host = args[++i];
  if ((args[i] === '--port' || args[i] === '-p') && args[i + 1]) port = args[++i];
}

const maven = process.platform === 'win32' ? 'mvn.cmd' : 'mvn';
const appArgs = `--server.address=${host},--server.port=${port}`;
const child = spawn(maven, ['-Ppreview', 'spring-boot:run', '-Dspring-boot.run.profiles=preview', `-Dspring-boot.run.arguments=${appArgs}`], {
  stdio: 'inherit',
  shell: false,
});

for (const signal of ['SIGINT', 'SIGTERM']) {
  process.on(signal, () => {
    if (!child.killed) child.kill(signal);
  });
}

child.on('error', (error) => {
  console.error(`无法启动 Maven：${error.message}。请先安装 JDK 17 和 Maven。`);
  process.exitCode = 1;
});

child.on('exit', (code) => {
  process.exitCode = code ?? 1;
});
