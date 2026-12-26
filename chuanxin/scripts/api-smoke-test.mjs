/**
 * 传薪后端接口冒烟测试（真实 HTTP + Session + CSRF）
 *
 * 用法：
 *   node scripts/api-smoke-test.mjs
 *   set BASE_URL=http://127.0.0.1:8080 && node scripts/api-smoke-test.mjs
 *
 * 前置：后端已启动（默认 dev 配置），库中存在课程（至少 1 个）。
 * 说明：会在库中创建测试用户/资料/课程/帖子等数据；注册与验证码接口有每 IP 限流（重启后端清零）。
 */
const base = process.env.BASE_URL || 'http://127.0.0.1:8080';
const results = [];
const pass = (name, cond, extra = '') => results.push(`${cond ? 'PASS' : 'FAIL'} ${name}${extra ? ' :: ' + extra : ''}`);

function makeSession() {
  const cookies = {};
  const store = (res) => {
    for (const c of (res.headers.getSetCookie ? res.headers.getSetCookie() : [])) {
      const [pair] = c.split(';');
      const i = pair.indexOf('=');
      const k = pair.slice(0, i).trim();
      const v = pair.slice(i + 1).trim();
      if (v === '') delete cookies[k]; else cookies[k] = v;
    }
  };
  async function call(method, path, { form, json, multipart, csrf = true, raw = false } = {}) {
    const headers = { Accept: 'application/json' };
    if (Object.keys(cookies).length) headers.Cookie = Object.entries(cookies).map(([k, v]) => k + '=' + v).join('; ');
    if (csrf && cookies['XSRF-TOKEN']) headers['X-XSRF-TOKEN'] = cookies['XSRF-TOKEN'];
    let body;
    if (form) { headers['Content-Type'] = 'application/x-www-form-urlencoded'; body = new URLSearchParams(form).toString(); }
    if (json) { headers['Content-Type'] = 'application/json'; body = JSON.stringify(json); }
    if (multipart) body = multipart;
    const res = await fetch(base + path, { method, headers, body, redirect: 'manual' });
    store(res);
    if (raw) return { status: res.status, headers: Object.fromEntries(res.headers) };
    const text = await res.text();
    let j = null; try { j = JSON.parse(text); } catch { /* 非 JSON */ }
    return { status: res.status, j, text };
  }
  return { call, cookies };
}

const fileForm = (filename, content, fields = {}) => {
  const fd = new FormData();
  fd.append('file', new Blob([content]), filename);
  for (const [k, v] of Object.entries(fields)) fd.append(k, String(v));
  return fd;
};

(async () => {
  const anon = makeSession();

  // ===== 匿名读取 & 基础鉴权 =====
  const courses = await anon.call('GET', '/api/courses');
  pass('匿名 GET /api/courses', courses.status === 200 && Array.isArray(courses.j?.data), 'count=' + (courses.j?.data?.length ?? 0));
  const courseId = courses.j?.data?.[0]?.id;
  if (!courseId) throw new Error('数据库中没有课程，请先创建课程后再跑冒烟测试');

  const list = await anon.call('GET', '/api/materials?page=1&size=2');
  pass('匿名 GET /api/materials', list.status === 200 && Array.isArray(list.j?.data?.list), 'total=' + list.j?.data?.total);
  const bounds = await anon.call('GET', '/api/materials?page=0&size=100');
  pass('分页越界纠正为 page=1,size=10', bounds.j?.data?.page === 1 && bounds.j?.data?.size === 10, `page=${bounds.j?.data?.page} size=${bounds.j?.data?.size}`);
  const missing = await anon.call('GET', '/api/materials/999999');
  pass('资料不存在 -> 404/4041', missing.status === 404 && missing.j?.code === 4041, missing.text.slice(0, 60));
  const missingPv = await anon.call('GET', '/api/materials/999999/preview');
  pass('预览不存在 -> 404/4041', missingPv.status === 404 && missingPv.j?.code === 4041, missingPv.text.slice(0, 60));
  const meAnon = await anon.call('GET', '/api/me');
  pass('匿名 GET /api/me -> 401', meAnon.status === 401, meAnon.text);
  const discAnon = await anon.call('GET', '/api/discussions');
  pass('匿名 GET /api/discussions', discAnon.status === 200, 'total=' + discAnon.j?.data?.total);
  const anonUp = await anon.call('POST', '/api/materials', { multipart: fileForm('a.txt', 'x', { title: 't', courseId }) });
  pass('匿名上传 -> 401', anonUp.status === 401, anonUp.text.slice(0, 60));
  const anonDl = await anon.call('GET', '/api/materials/1/download');
  pass('匿名下载 -> 401', anonDl.status === 401, anonDl.text.slice(0, 60));

  // ===== 注册 / 登录 / CSRF =====
  const s = makeSession();
  await s.call('GET', '/api/me');
  const tag = Date.now() % 10000000;
  const uname = 'probe' + tag;
  const email = 'probe' + tag + '@example.com';

  const badName = await s.call('POST', '/api/auth/register', { json: { username: 'ab@cd', password: 'probe123456' } });
  pass('注册非法用户名 -> 400', badName.status === 400 && badName.j?.code === 400, badName.text.slice(0, 60));

  const codeRes = await s.call('POST', '/api/auth/email-code', { json: { email, scene: 'register' } });
  const devCode = codeRes.j?.data?.devCode;
  pass('POST /api/auth/email-code 返回 devCode', codeRes.status === 200 && !!devCode, 'code=' + devCode);

  const reg = await s.call('POST', '/api/auth/register', { json: { username: uname, password: 'probe123456', email, emailCode: devCode } });
  pass('POST /api/auth/register', reg.status === 200 && reg.j?.code === 0, reg.text.slice(0, 70));
  const dup = await s.call('POST', '/api/auth/register', { json: { username: uname, password: 'probe123456' } });
  pass('重复注册 -> 400/4002', dup.status === 400 && dup.j?.code === 4002, dup.text.slice(0, 60));

  const login = await s.call('POST', '/login', { form: { username: uname, password: 'probe123456' } });
  pass('POST /login 成功', login.status === 200 && login.j?.code === 0, login.text.slice(0, 50));
  const me = await s.call('GET', '/api/me');
  pass('GET /api/me（注册角色固定 ROLE_USER，忽略 role 字段）', me.status === 200 && me.j?.data?.role === 'ROLE_USER', JSON.stringify(me.j?.data));

  // 登录响应补发 CSRF Token：登录后不额外 GET，直接写请求应成功
  const imm = makeSession();
  await imm.call('GET', '/api/courses');
  await imm.call('POST', '/login', { form: { username: uname, password: 'probe123456' } });
  const immPost = await imm.call('POST', '/api/discussions', { json: { title: '登录后立即发帖', content: 'csrf token 验证' } });
  pass('登录后不额外 GET 直接写请求 -> 200', immPost.status === 200 && !!immPost.j?.data?.id, immPost.text.slice(0, 60));
  if (immPost.j?.data?.id) await imm.call('DELETE', '/api/discussions/' + immPost.j.data.id);

  const noCsrf = await fetch(base + '/api/discussions', {
    method: 'POST', headers: { 'Content-Type': 'application/json' }, body: '{"title":"x","content":"y"}'
  });
  pass('无 CSRF Token 写操作 -> 403', noCsrf.status === 403, 'status=' + noCsrf.status);

  // ===== 上传 / 详情 / 下载 / 感谢 / 评论 =====
  const badCourse = await s.call('POST', '/api/materials', { multipart: fileForm('a.txt', 'x', { title: '课程不存在', courseId: 999999 }) });
  pass('上传到不存在课程 -> 404/4044', badCourse.status === 404 && badCourse.j?.code === 4044, badCourse.text.slice(0, 60));

  const noFile = new FormData();
  noFile.append('title', 'x'); noFile.append('courseId', String(courseId));
  const badUp = await s.call('POST', '/api/materials', { multipart: noFile });
  pass('上传缺文件 -> 400/4005', badUp.status === 400 && badUp.j?.code === 4005, badUp.text.slice(0, 60));

  const emptyUp = await s.call('POST', '/api/materials', { multipart: fileForm('empty.txt', '', { title: '空文件', courseId }) });
  pass('上传空文件 -> 400/4005', emptyUp.status === 400 && emptyUp.j?.code === 4005, emptyUp.text.slice(0, 60));

  const exeUp = await s.call('POST', '/api/materials', { multipart: fileForm('test.exe', 'mz', { title: '可执行', courseId }) });
  pass('上传 .exe -> 400/4005', exeUp.status === 400 && exeUp.j?.code === 4005, exeUp.text.slice(0, 60));

  const titleTag = '接口自测' + tag;
  const up = await s.call('POST', '/api/materials', { multipart: fileForm('自测资料.txt', '传薪接口自测文件内容\n', {
    title: titleTag, courseId, type: 1, major: '计算机科学与技术', grade: '2023级', description: '用于接口契约自测的资料'
  }) });
  const newId = up.j?.data?.id;
  pass('POST /api/materials 上传', up.status === 200 && !!newId, 'id=' + newId);

  const mine = await s.call('GET', '/api/me/materials?status=0');
  pass('GET /api/me/materials?status=0', mine.status === 200 && mine.j?.data?.list?.some(m => m.id === newId), 'total=' + mine.j?.data?.total);

  const detail = await s.call('GET', '/api/materials/' + newId);
  pass('资料详情字段完整', detail.status === 200 && detail.j?.data?.title === titleTag && detail.j?.data?.courseName && detail.j?.data?.uploaderName === uname && detail.j?.data?.typeName === '笔记' && detail.j?.data?.fileSize > 0, detail.text.slice(0, 90));

  const preview = await anon.call('GET', '/api/materials/' + newId + '/preview', { raw: true });
  pass('匿名在线预览 -> 200 文件流', preview.status === 200 && preview.headers['content-type']?.includes('text/plain'), preview.headers['content-type']);

  const d1 = await s.call('GET', '/api/materials/' + newId + '/download', { raw: true });
  const d2 = await s.call('GET', '/api/materials/' + newId + '/download', { raw: true });
  const afterDl = await s.call('GET', '/api/materials/' + newId);
  pass('下载 + 同日重复下载只计 1 次', d1.status === 200 && d2.status === 200 && afterDl.j?.data?.downloadCount === 1, 'count=' + afterDl.j?.data?.downloadCount);

  const ed = await s.call('PUT', '/api/materials/' + newId, { json: { title: titleTag + '改', description: '作者修改后的描述' } });
  const afterEd = await s.call('GET', '/api/materials/' + newId);
  pass('作者修改资料', ed.status === 200 && afterEd.j?.data?.title === titleTag + '改' && afterEd.j?.data?.description === '作者修改后的描述', afterEd.text.slice(0, 80));

  const t1 = await s.call('POST', '/api/materials/' + newId + '/thanks');
  const t2 = await s.call('POST', '/api/materials/' + newId + '/thanks');
  pass('感谢成功 + 重复 -> 409/4006', t1.status === 200 && t1.j?.data?.thanksCount === 1 && t2.status === 409 && t2.j?.code === 4006, t1.text.slice(0, 50) + ' | ' + t2.text.slice(0, 50));

  const c1 = await s.call('POST', '/api/materials/' + newId + '/comments', { json: { content: '这是一条一级评论' } });
  const cid = c1.j?.data?.id;
  const c2 = await s.call('POST', '/api/materials/' + newId + '/comments', { json: { content: '作者回复', parentId: cid } });
  const clistAnon = await anon.call('GET', '/api/materials/' + newId + '/comments');
  const reply = (clistAnon.j?.data?.list || []).find(c => c.parentId === cid);
  pass('评论 + 作者回复 + 匿名可见 + replyToUsername', c1.status === 200 && c2.status === 200 && clistAnon.j?.data?.total === 2 && reply?.replyToUsername === uname, 'total=' + clistAnon.j?.data?.total + ' replyTo=' + reply?.replyToUsername);

  // ===== 另一个用户（stu1）权限边界 =====
  const other = makeSession();
  await other.call('GET', '/api/courses');
  const otherLogin = await other.call('POST', '/login', { form: { username: 'stu1', password: 'change-me' } });
  pass('学生 stu1 登录', otherLogin.status === 200, otherLogin.text.slice(0, 50));
  const c3 = await other.call('POST', '/api/materials/' + newId + '/comments', { json: { content: '非作者回复', parentId: cid } });
  pass('非上传者回复 -> 403', c3.status === 403, c3.text.slice(0, 60));
  const otherUpdate = await other.call('PUT', '/api/materials/' + newId, { json: { title: '篡改' } });
  pass('非作者修改 -> 403', otherUpdate.status === 403, otherUpdate.text.slice(0, 60));
  const otherOffline = await other.call('PUT', '/api/materials/' + newId + '/offline');
  pass('非作者下架 -> 403', otherOffline.status === 403, otherOffline.text.slice(0, 60));
  const otherThanks = await other.call('POST', '/api/materials/' + newId + '/thanks');
  pass('他人感谢 -> 200 计数 2', otherThanks.status === 200 && otherThanks.j?.data?.thanksCount === 2, otherThanks.text.slice(0, 50));
  const otherAdmin = await other.call('GET', '/api/admin/stats');
  pass('普通用户访问管理端 -> 403', otherAdmin.status === 403, otherAdmin.text.slice(0, 50));

  // ===== 个人信息 / 头像 / 密码 =====
  const prof = await s.call('GET', '/api/me/profile');
  pass('GET /api/me/profile', prof.status === 200 && prof.j?.data?.username === uname && prof.j?.data?.email === email, JSON.stringify(prof.j?.data).slice(0, 90));
  const profUpd = await s.call('PUT', '/api/me/profile', { json: { email } });
  pass('PUT /api/me/profile（邮箱不变）', profUpd.status === 200, profUpd.text.slice(0, 60));
  const dupEmail = await other.call('PUT', '/api/me/profile', { json: { email } });
  pass('改邮箱为他人已用 -> 400/4003', dupEmail.status === 400 && dupEmail.j?.code === 4003, dupEmail.text.slice(0, 60));
  const png = Buffer.from('89504e470d0a1a0a0000000d49484452000000010000000108060000001f15c4890000000a49444154789c6300010000050001', 'hex');
  const avUp = await s.call('POST', '/api/me/avatar', { multipart: fileForm('a.png', png, {}) });
  pass('POST /api/me/avatar 返回 URL', avUp.status === 200 && avUp.j?.data?.avatar?.startsWith('/uploads/avatar/'), JSON.stringify(avUp.j?.data));
  const me2 = await s.call('GET', '/api/me');
  pass('GET /api/me avatar 已转为 URL', me2.j?.data?.avatar?.startsWith('/uploads/avatar/'), me2.j?.data?.avatar);
  const pwBad = await s.call('PUT', '/api/me/password', { json: { oldPassword: 'wrong', newPassword: 'probe123456' } });
  pass('改密码旧密码错 -> 400/4001', pwBad.status === 400 && pwBad.j?.code === 4001, pwBad.text.slice(0, 60));

  // ===== 下架 / 管理端 =====
  const off = await s.call('PUT', '/api/materials/' + newId + '/offline');
  const pubAfterOff = await anon.call('GET', '/api/materials?keyword=' + encodeURIComponent(titleTag));
  const pvAfterOff = await anon.call('GET', '/api/materials/' + newId + '/preview');
  const dlAfterOff = await s.call('GET', '/api/materials/' + newId + '/download');
  pass('作者下架：公开列表不可见 / 预览与下载被拒', off.status === 200 && pubAfterOff.j?.data?.total === 0 && pvAfterOff.status === 400 && dlAfterOff.status === 400, `total=${pubAfterOff.j?.data?.total} preview=${pvAfterOff.status} download=${dlAfterOff.status}`);
  const on = await s.call('PUT', '/api/materials/' + newId + '/online');
  pass('作者重新上架', on.status === 200);

  const adm = makeSession();
  await adm.call('GET', '/api/me');
  const adminLogin = await adm.call('POST', '/login', { form: { username: 'admin', password: 'change-me' } });
  pass('管理员登录', adminLogin.status === 200);
  const stats = await adm.call('GET', '/api/admin/stats');
  const st = stats.j?.data || {};
  pass('GET /api/admin/stats 聚合字段', stats.status === 200 && st.userCount > 0 && Array.isArray(st.courseTop3) && Array.isArray(st.typeDistribution), JSON.stringify({ userCount: st.userCount, materialCount: st.materialCount, downloadTotal: st.downloadTotal, thanksTotal: st.thanksTotal, top: st.courseTop3?.length, types: st.typeDistribution?.length }));
  const am = await adm.call('GET', '/api/admin/materials?keyword=' + encodeURIComponent(titleTag) + '&status=0');
  pass('GET /api/admin/materials 筛选', am.status === 200 && am.j?.data?.total === 1, 'total=' + am.j?.data?.total);
  const adminEdit = await adm.call('PUT', '/api/materials/' + newId, { json: { title: '管理员直接改内容' } });
  pass('管理员直接改他人资料内容 -> 403', adminEdit.status === 403 && adminEdit.j?.code === 403, adminEdit.text.slice(0, 60));
  const auditNoReason = await adm.call('PUT', '/api/admin/materials/' + newId + '/audit', { json: { status: 1 } });
  pass('下架不填原因 -> 400', auditNoReason.status === 400, auditNoReason.text.slice(0, 60));
  const audit = await adm.call('PUT', '/api/admin/materials/' + newId + '/audit', { json: { status: 1, reason: '内容不符合要求' } });
  const afterAudit = await adm.call('GET', '/api/materials/' + newId);
  pass('管理员下架 + 详情含 offlineReason', audit.status === 200 && afterAudit.j?.data?.status === 1 && afterAudit.j?.data?.offlineReason === '内容不符合要求', afterAudit.j?.data?.offlineReason);
  const restore = await adm.call('PUT', '/api/admin/materials/' + newId + '/audit', { json: { status: 0 } });
  pass('管理员恢复上架', restore.status === 200);

  const cNew = await adm.call('POST', '/api/admin/courses', { json: { semester: '2026春', courseName: '契约测试课程' + tag } });
  const newCourseId = cNew.j?.data?.id;
  pass('POST /api/admin/courses', cNew.status === 200 && !!newCourseId, 'id=' + newCourseId);
  const cUpd = await adm.call('PUT', '/api/admin/courses/' + newCourseId, { json: { semester: '2026春', courseName: '契约测试课程改' + tag } });
  pass('PUT /api/admin/courses/{id}', cUpd.status === 200);
  const cDel = await adm.call('DELETE', '/api/admin/courses/' + newCourseId);
  pass('DELETE /api/admin/courses/{id}', cDel.status === 200);
  const cDelInUse = await adm.call('DELETE', '/api/admin/courses/' + courseId);
  pass('删除被引用课程 -> 409/4045', cDelInUse.status === 409 && cDelInUse.j?.code === 4045, cDelInUse.text.slice(0, 60));

  // ===== 讨论区 =====
  const p = await s.call('POST', '/api/discussions', { json: { title: '契约自测帖' + tag, content: '讨论区契约自测' } });
  const pid = p.j?.data?.id;
  const pc = await s.call('POST', '/api/discussions/' + pid + '/comments', { json: { content: '跟帖' } });
  const pd = await anon.call('GET', '/api/discussions/' + pid);
  pass('讨论区 发帖 / 跟帖(返回 id) / 匿名查看详情', p.status === 200 && pc.status === 200 && !!pc.j?.data?.id && pd.j?.data?.commentCount === 1 && pd.j?.data?.comments?.length === 1, 'commentId=' + pc.j?.data?.id + ' count=' + pd.j?.data?.commentCount);
  const delOther = await other.call('DELETE', '/api/discussions/' + pid);
  pass('删除他人帖子 -> 403/4008', delOther.status === 403 && delOther.j?.code === 4008, delOther.text.slice(0, 60));
  const delOwn = await s.call('DELETE', '/api/discussions/' + pid);
  pass('删除自己帖子（软删除）', delOwn.status === 200);
  const afterDel = await anon.call('GET', '/api/discussions/' + pid);
  pass('已删除帖子 -> 404/4042', afterDel.status === 404 && afterDel.j?.code === 4042, afterDel.text.slice(0, 50));

  // ===== 退出 =====
  const lo = await s.call('POST', '/api/auth/logout');
  const meAfter = await s.call('GET', '/api/me');
  pass('退出登录 + /api/me 401', lo.status === 200 && meAfter.status === 401, lo.text.slice(0, 50));

  console.log(results.join('\n'));
  const failed = results.filter(r => r.startsWith('FAIL'));
  console.log(`\nTOTAL ${results.length - failed.length}/${results.length}`);
  if (failed.length) process.exitCode = 1;
})().catch(e => { console.error('ERROR', e.message); process.exitCode = 2; });
