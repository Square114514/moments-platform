#!/usr/bin/env node
const fs = require('fs');
const path = require('path');

function readJson(p) {
  try { return JSON.parse(fs.readFileSync(p, 'utf8')); } catch { return null; }
}

const frontendDir = path.join(__dirname, '..', 'frontend');
const pkgPath = path.join(frontendDir, 'package.json');
const pkg = readJson(pkgPath) || {};

let ok = true;

function readInstalledVersion(mod) {
  const p = path.join(frontendDir, 'node_modules', ...mod.split('/'), 'package.json');
  const j = readJson(p);
  return j && j.version || '';
}

const wantMinor = '3.3';
const wantRange = `~${wantMinor}.0`;

function checkDecl(name) {
  const val = (pkg.dependencies && pkg.dependencies[name]) || '';
  if (!/^~?3\.3\./.test(val)) {
    console.error(`[依赖声明] ${name} 期望约束到 3.3.x，当前：${val || '未声明'}`);
    ok = false;
  } else {
    console.log(`[依赖声明] ${name} OK: ${val}`);
  }
}

function checkInstalled(name) {
  const ver = readInstalledVersion(name);
  if (!/^3\.3\./.test(ver)) {
    console.error(`[已安装版本] ${name} 需要 3.3.x，当前：${ver || '未安装（请先 npm ci）'}`);
    ok = false;
  } else {
    console.log(`[已安装版本] ${name} OK: ${ver}`);
  }
}

checkDecl('vue');
checkDecl('@vue/compiler-sfc');
checkInstalled('vue');
checkInstalled('@vue/compiler-sfc');

if (!ok) {
  console.error('Vue 版本校验失败。请确保 package.json 锁定到 3.3.x，并运行 npm ci。');
  process.exit(1);
}
console.log('Vue 3.3 一致性校验通过。');

