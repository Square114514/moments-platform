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
  return (j && j.version) || '';
}

// 检查声明版本（devDependencies 优先）
const decl = (pkg.devDependencies && pkg.devDependencies.vite)
          || (pkg.dependencies && pkg.dependencies.vite)
          || '';
if (!/^\^?5\./.test(decl)) {
  console.error(`[依赖声明] vite 需要在 5.x 范围内，当前：${decl || '未声明'}`);
  ok = false;
} else {
  console.log(`[依赖声明] vite OK: ${decl}`);
}

// 检查已安装版本
const installed = readInstalledVersion('vite');
if (!/^5\./.test(installed)) {
  console.error(`[已安装版本] vite 需要 5.x，当前：${installed || '未安装（请先 npm ci）'}`);
  ok = false;
} else {
  console.log(`[已安装版本] vite OK: ${installed}`);
}

if (!ok) {
  console.error('Vite 版本校验失败。请确保声明为 5.x 并运行 npm ci。');
  process.exit(1);
}
console.log('Vite 5.x 一致性校验通过。');

