#!/usr/bin/env node
const { execSync } = require('child_process');
const fs = require('fs');
const path = require('path');

function get(cmd) {
  try { return execSync(cmd, { stdio: ['ignore','pipe','pipe'] }).toString().trim(); }
  catch (e) { return ''; }
}

let ok = true;

// Helper: read desired Node version from .nvmrc (root or frontend)
function readNvmrc() {
  const candidates = [
    path.join(process.cwd(), '.nvmrc'),
    path.join(process.cwd(), 'frontend/.nvmrc'),
    path.join(__dirname, '..', '.nvmrc'),
    path.join(__dirname, '..', 'frontend/.nvmrc'),
  ];
  for (const p of candidates) {
    try {
      if (fs.existsSync(p)) return fs.readFileSync(p, 'utf8').trim();
    } catch {}
  }
  return '';
}

// Node (derive from .nvmrc if present)
const desired = readNvmrc(); // e.g. 20.19.0 or 20.19
const nodeV = get('node -v'); // e.g. v20.19.0
let nodeOk = false;
if (nodeV) {
  const m = nodeV.match(/^v(\d+)\.(\d+)\./);
  const mDesired = desired.match(/^(\d+)\.(\d+)/);
  if (m && mDesired) {
    const curMaj = Number(m[1]), curMin = Number(m[2]);
    const wantMaj = Number(mDesired[1]), wantMin = Number(mDesired[2]);
    nodeOk = curMaj === wantMaj && curMin >= wantMin;
  } else {
    // Fallback to previous gate: >=20.19.x and <21.x
    nodeOk = /^v20\.(1[9-9]|[2-9]\d)\./.test(nodeV);
  }
}
if (!nodeOk) {
  const note = desired ? `（期望 >=${desired}.x）` : '';
  console.error(`Node 版本不匹配${note}，当前：${nodeV || '未安装'}`); ok = false;
} else {
  console.log(`Node  OK: ${nodeV}${desired ? `（要求 >=${desired}.x）` : ''}`);
}

// npm
const npmV = get('npm -v');   // e.g. 10.8.2
if (!/^(1[0-9])\./.test(npmV)) { // 10.x+
  console.error(` npm 需要 >=10.x，当前：${npmV || '未安装'}`); ok = false;
} else {
  console.log(`npm  OK: ${npmV}`);
}

// Java
const javaVRaw = get('java --version'); // prints to stderr usually, we captured both
const javaMatch = javaVRaw.match(/version "(?<v>\d+)(\.\d+)?/);
const javaMajor = javaMatch ? Number(javaMatch.groups.v) : 0;
if (javaMajor < 17) {
  console.error(`JDK 需要 17+，当前：${javaVRaw || '未安装'}`); ok = false;
} else {
  console.log(`JDK  OK: ${javaVRaw.split('\n')[0]}`);
}

// Maven: 仅使用系统 mvn 并要求 3.9+
const sysV = get('mvn -v');
if (sysV) {
  const mvnMatch = sysV.match(/Apache Maven (\d+)\.(\d+)\.(\d+)/);
  const okVer = mvnMatch ? Number(mvnMatch[1]) > 3 || (Number(mvnMatch[1]) === 3 && Number(mvnMatch[2]) >= 9) : false;
  if (okVer) {
    console.log(`mvn  OK: ${mvnMatch ? mvnMatch[0] : '版本未知'}`);
  } else {
    console.error('Maven 需要 3.9+，请升级本机 Maven');
    ok = false;
  }
} else {
  console.error('未检测到系统 Maven（mvn）。请安装 3.9+ 并配置 PATH。');
  ok = false;
}

if (!ok) process.exit(1);
console.log('所有环境满足要求，可进行下一步脚手架/开发。');
