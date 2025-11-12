// frontend/src/api/fakeApi.js
// 极简假数据 API（ESM + Vite 适用）
// 字段与后端对齐：
// - UserRespDTO: id, nickname, avatarUrl, createdAt, updatedAt
// - UserCreateDTO: nickname, avatarUrl
// - UserUpdateDTO: id, nickname, avatarUrl
// 用法：import { get, post, put, del, FAKE_DB } from '../api/fakeApi.js';

export const config = {
  delay: 150, // 模拟网络延迟(ms)
};

// 数据区：可手动维护/追加，字段与后端 DTO 对齐
export const FAKE_DB = {
  users: [
    {
      id: 1,
      nickname: 'Edith',
      avatarUrl: 'https://example.com/avatar/edith.png',
      createdAt: '2024-01-01T12:00:00Z',
      updatedAt: '2024-01-02T12:00:00Z',
    },
    {
      id: 2,
      nickname: 'Puthie',
      avatarUrl: 'https://example.com/avatar/puthie.png',
      createdAt: '2024-01-03T12:00:00Z',
      updatedAt: '2024-01-04T12:00:00Z',
    },
    {
      id: 3,
      nickname: 'Cupcakke',
      avatarUrl: 'https://example.com/avatar/cupcakke.png',
      createdAt: '2025-12-13T12:00:00Z',
      updatedAt: '2025-12-14T12:00:00Z',
    },
    {
      id: 13,
      nickname: '尖椒炸猪排',
      avatarUrl: 'https://example.com/avatar/bus.png',
      createdAt: '2024-01-05T12:00:00Z',
      updatedAt: '2024-01-06T12:00:00Z',
    }, 
  ],
  _seq: 3, // 自增ID游标
};

const sleep = (ms) => new Promise(r => setTimeout(r, ms));
const ok = (data) => ({ code: 0, msg: 'OK', data });
const badRequest = (msg = 'BAD_REQUEST') => ({ code: 400, msg, data: null });
const notFound = (msg = 'USER_NOT_FOUND') => ({ code: 1001, msg, data: null });

function parseUrl(url) {
  // 允许 '/api/admin/users?page=1&pageSize=10&keyword=xxx'
  const u = new URL(url, 'http://local');
  const path = u.pathname;
  const query = Object.fromEntries(u.searchParams.entries());
  return { path, query };
}

// 规范化路径：剥离 '/api' 前缀，内部统一 '/admin/...'
function normalizePath(path) {
  if (path.startsWith('/api')) {
    const p = path.slice(4);
    return p.length ? p : '/';
  }
  return path;
}

// 过滤与分页（与后端规范对应：page/pageSize/keyword）
function paginateUsers(users, { page = 1, pageSize = 10, keyword = '' } = {}) {
  const p = Number(page) || 1;
  const ps = Number(pageSize) || 10;
  const kw = (keyword || '').toLowerCase();

  const filtered = kw
    ? users.filter(u =>
      (u.nickname || '').toLowerCase().includes(kw) ||
        (u.avatarUrl || '').toLowerCase().includes(kw),
    )
    : users;

  const start = (p - 1) * ps;
  const records = filtered.slice(start, start + ps);
  const total = filtered.length;
  const pages = Math.ceil(total / ps);

  return {
    records,
    total,
    size: ps,
    current: p,
    pages,
  };
}

// 路由处理（符合规范：/admin/users 列表/详情，POST/PUT/DELETE）
async function handleGet(path, query) {
  if (path === '/admin/users') {
    const data = paginateUsers(FAKE_DB.users, query);
    return ok(data);
  }
  const userIdMatch = path.match(/^\/admin\/users\/(\d+)$/);
  if (userIdMatch) {
    const id = Number(userIdMatch[1]);
    const user = FAKE_DB.users.find(u => u.id === id);
    return user ? ok(user) : notFound();
  }
  return badRequest('UNKNOWN_ENDPOINT');
}

async function handlePost(path, body) {
  if (path === '/admin/users') {
    const id = FAKE_DB._seq++;
    const now = new Date().toISOString();
    const user = {
      id,
      nickname: body?.nickname ?? `User ${id}`,
      avatarUrl: body?.avatarUrl ?? `https://example.com/avatar/user_${id}.png`,
      createdAt: now,
      updatedAt: now,
    };
    FAKE_DB.users.push(user);
    return ok(id); // 与后端规范示例一致：返回主键ID
  }
  return badRequest('UNKNOWN_ENDPOINT');
}

async function handlePut(path, body) {
  const m = path.match(/^\/admin\/users\/(\d+)$/);
  if (m) {
    const id = Number(m[1]);
    const idx = FAKE_DB.users.findIndex(u => u.id === id);
    if (idx === -1) return notFound();
    // 与后端 UserUpdateDTO 对齐：若 body 携带 id，需与路径参数一致
    if (body && body.id !== undefined && Number(body.id) !== id) {
      return badRequest('ID_MISMATCH');
    }
    const now = new Date().toISOString();
    FAKE_DB.users[idx] = {
      ...FAKE_DB.users[idx],
      // 仅允许与 UserUpdateDTO 对齐的字段
      ...(body?.nickname !== undefined ? { nickname: body.nickname } : {}),
      ...(body?.avatarUrl !== undefined ? { avatarUrl: body.avatarUrl } : {}),
      updatedAt: now,
    };
    return ok(null);
  }
  return badRequest('UNKNOWN_ENDPOINT');
}

async function handleDelete(path) {
  const m = path.match(/^\/admin\/users\/(\d+)$/);
  if (m) {
    const id = Number(m[1]);
    const before = FAKE_DB.users.length;
    FAKE_DB.users = FAKE_DB.users.filter(u => u.id !== id);
    if (FAKE_DB.users.length === before) return notFound();
    return ok(null);
  }
  return badRequest('UNKNOWN_ENDPOINT');
}

// 对外导出：get/post/put/del/patch（patch 暂同 put）
export async function get(url) {
  const { path, query } = parseUrl(url);
  const p = normalizePath(path);
  await sleep(config.delay);
  return handleGet(p, query);
}

export async function post(url, body) {
  const { path } = parseUrl(url);
  const p = normalizePath(path);
  await sleep(config.delay);
  return handlePost(p, body);
}

export async function put(url, body) {
  const { path } = parseUrl(url);
  const p = normalizePath(path);
  await sleep(config.delay);
  return handlePut(p, body);
}

export async function del(url) {
  const { path } = parseUrl(url);
  const p = normalizePath(path);
  await sleep(config.delay);
  return handleDelete(p);
}

export async function patch(url, body) {
  return put(url, body);
}
