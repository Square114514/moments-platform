#!/usr/bin/env node
const { execSync } = require('child_process');
const path = require('path');

// 要求：Node >=20.19 且 <21；npm >=10
const REQ_NODE = { minMaj: 20, minMin: 19, maxMaj: 20 };
const REQ_NPM_MAJOR = 10;

const red = s => `\x1b[31m${s}\x1b[0m`;
const green = s => `\x1b[32m${s}\x1b[0m`;
const yellow = s => `\x1b[33m${s}\x1b[0m`;

function parse(v) {
  v = String(v || '').trim();
  if (v.startsWith('v')) v = v.slice(1);
  const [maj, min, patch] = v.split('.').map(n => parseInt(n, 10) || 0);
  return { maj, min, patch };
}

function checkNode() {
  const v = parse(process.versions.node);
  let ok = true;
  if (v.maj < REQ_NODE.minMaj) ok = false;
  else if (v.maj > REQ_NODE.maxMaj) ok = false;
  else if (v.maj === REQ_NODE.minMaj && v.min < REQ_NODE.minMin) ok = false;

  if (!ok) {
    throw new Error(`Node ${process.versions.node} not in required range >=20.19 <21. Try: nvm install 20.19.0 && nvm use 20.19.0`);
  }
  console.log(green(`[ENV] Node ${process.versions.node} ✓`));
}

function checkNpm() {
  let out = '0.0.0';
  try {
    out = execSync('npm -v', { stdio: ['ignore', 'pipe', 'ignore'] }).toString().trim();
  } catch {}
  const v = parse(out);
  if (v.maj < REQ_NPM_MAJOR) {
    throw new Error(`npm ${out} does not satisfy >=${REQ_NPM_MAJOR}. Try: npm i -g npm@10`);
  }
  console.log(green(`[ENV] npm ${out} ✓`));
}

function infoJava() {
  try {
    execSync('java -version', { stdio: 'ignore' });
    execSync('mvn -v', { stdio: 'ignore' });
    console.log(green('[INFO] Java/Maven detected. Backend build should work.'));
  } catch {
    console.log(yellow('[WARN] Java or Maven not found. Backend build may fail (pom.xml will enforce).'));
  }
}

try {
  // 仅在安装生命周期（preinstall）且位于仓库根目录时阻止安装
  const lifecycle = String(process.env.npm_lifecycle_event || '').trim();
  const repoRoot = path.resolve(__dirname, '..');
  const cwd = process.cwd();

  if (lifecycle === 'preinstall' && cwd === repoRoot && !process.env.SKIP_ROOT_GUARD) {
    const msg = [
      '禁止在仓库根目录执行 npm install。',
      '请在指定子目录执行，例如:',
      '  - cd frontend && npm install',
      '  - 或 npm --prefix frontend install',
      '',
      '如需临时绕过（不推荐），可设置环境变量：',
      '  SKIP_ROOT_GUARD=1 npm install'
    ].join('\n');
    throw new Error(msg);
  }

  checkNode();
  checkNpm();
  infoJava();
  process.exit(0);
} catch (e) {
  console.error(red(`[ENV ERROR] ${e.message}`));
  process.exit(1);
}
