# PR 提交流程指南

---

## 0. 注意点与工作流

* ==**任何不确定的Git操作，不要做，请在群里求助！！**==
* **严禁**对开发分支直接使用**`git push`**，附加任何参数都不行，提交**一律使用PR**；
* `main`分支每天都可能更新，**开发前先同步**；
* 所有提交在 `21:30`前，不接受`21:30 - 24:00`时间段的提交，此时间段的提交**一律拒绝**。
* 合并用 **Squash & Merge**，保持主干历史干净。
* 提交规范表格弹性更新，提交`commit`需要新词元时，**群内讨论更新**此表(见第 3 节)

工作流程图：

```
[开始]
  ↓ 早上
[同步 main] → [分支开发] → (≤21:30 push) → [开 PR / Draft]
                                                     ↓ 22:00 审阅
         [通过 → Squash & merge → 删分支]   |   [需要修改 → 按意见更新]
```

---

## 1. 角色与时间节奏

* **审阅人员**：每天 22:00 审阅 PR；能过就合并；不通过则标注原因退回。
* **开发成员**：
  * 每天开始写代码前：**先同步 **（见第 3 节）。
  * **21:30 后不再 push 新内容**，避免审阅过程变动。
  * PR 通过后，**本地与远程分支清理**  (见第 8 节）。

---

## 2. 分支策略与命名

* 允许分支：`main`、个人 **功能分支**，禁止直推 `main`。
* 分支命名（统一中文）：

```
type/<模块或简述>[-<日期8位>][-#<issue>]
```

* 示例：
  * 功能：`feat/登录-表单检验`
  * 修复：`fix/注册-重复提交-#12`
  * 杂项：`chore/统一更新配置-2025-1-1`

> 方括号代表可选，分支命名通常只需要`type/<模块或简述>`即可；issue请引用issue号，不要复制issue内容
> 重要提交，还是建议标注日期，issue号，例如模块重构、Bug修复

* **一个需求/缺陷 = 一个分支 = 一个 PR**（尽量 ≤ **300 行** 变更）。

> 参阅[提交规范表](./提交规范表.md)

---

## 3. 提交（Commit）规范

* 采用 **简化版 Conventional Commits**：

```
type: <简要说明>

body（可选）：动机、实现或注意点（使用中文描述）
```

* 示例：`feat: 新增密码可见切换功能`
* `type`（保留英文）：feat / fix / docs / refactor / perf / test / build / ci / chore / revert
* 摘要尽量 ≤ 28 个中文字符
* 不要用“修了一点/更新”等空话。

> 参阅[提交规范表](./提交规范表.md)

---

## 3.5 PR命名规范

这里中途插入一节，对PR标题命名作出下列补充: 

* PR 标题直接复用主要 commit 信息，如：
  `feat: 新增图片上传支持`
* PR 也可以使用分支名(加上简要描述)，格式统一即可，例如 `feat: 登录页-新增登录界面`
* PR 内容简要说明主要改动或关联 issue；
* 请至少由 1 名成员进行 code review 后再合并。

> 参阅[提交规范表](./提交规范表.md)

---

## 4. 首次与每日开发前准备

### 4.1 首次（仅第一天）

```bash
# 设置身份（Git配置，只需一次）
# 若已设置，忽略下面两行命令
git config --global user.name "你的名字"
git config --global user.email "你的邮箱"

# 拉主干 & 新建功能分支
git switch main
git pull origin main
git switch -c feat/登录页
```

### 4.2 每日开始写代码前（必须）

```bash
git switch main
git pull origin main

# 回到你的功能分支，并把主干合进来
git switch feat/登录页
git merge origin/main   # 不用 rebase，更直观(若已使用，请处理好)
```

---

## 5. 开 PR 的操作步骤

### 5.1 命令行

```bash
# 添加与提交
git add .
git commit -m "feat(login): 表单校验"

# 推送远程
git push origin feat/登录页

# 前往托管平台（GitHub/GitLab/Gitee）创建 PR
# 选择：base = main, compare = feat/登录页
# 如果还没做完但想让大家看到进度 → 选择 Draft PR
```

### 5.2 可视化工具

* VS Code 内置 **Source Control** 面板：逐文件查看差异、写提交信息、一键推送；遇到冲突会高亮左右对比。
* GitHub Desktop / Sourcetree：点选冲突、选择保留内容、提交合并结果。

---

## 6. 中途 main 更新了（你还没做完）怎么办？

> 目标：**先保存你的工作，再把主干变更合进来**。

### 步骤

1. **保存当前改动**（二选一）：

```bash
# 直接小步提交（推荐）
git add .
git commit -m "WIP: 当前进度"
# 或者临时存放
git stash
```

2. **同步主干到你的分支**

```bash
git fetch origin
git merge origin/main      # 不用 rebase
# 若有冲突：逐文件解决后 -> 编译/启动验证
```

3. **恢复你的改动**（若用了 stash）

```bash
git stash pop
# 再次解决冲突并验证可运行
```

4. 继续开发，完成后正常开 PR（或把 Draft PR 标记为 Ready for review）。

---

## 7. 冲突解决

### 7.1 VS Code 解决冲突(推荐)

* 打开冲突文件，使用 `Accept Current / Incoming / Both Changes`。
* 解决后 **务必运行项目** 确认可用。

### 7.2 命令行

```bash
# 查看冲突状态
git status
# 编辑文件解决冲突后：
git add <文件1> <文件2>
# 完成合并提交
git commit -m "merge: resolve conflicts with main"
```

---

## 8. 审阅结果与后续操作

### 8.1 通过

* 组长执行 **Squash & Merge**（平台设置只允许这种合并方式）。
* 平台提示：**删除远程分支**（点确认）。
* **成员本地清理**：

```bash
git switch main
git pull origin main

git branch -d feat/登录页       # 删本地分支
git fetch -p                    # 清理远程已删分支的引用
```

### 8.2 需要修改

* 在原 PR 上继续提交：

```bash
# 开发 → 提交 → 推送到同名远程分支即可
git add . && git commit -m "fix: address review comments"
git push
```

* 在 PR 对话区逐条回复“已处理/原因说明/后续计划”，方便复审。

---

## 9. PR 标题与描述模板

### 9.1 PR 标题（建议）

```
feat(login): 表单校验与后端联调
fix(register): 处理重复提交引起的 500
refactor(api): 抽离请求封装，去除重复代码
```

### 9.2 PR 描述模板

```markdown
## 这个 PR 做了什么
- 简要点列改动（功能/修复/重构）

## 如何验证
- 操作步骤（如：npm run dev -> 打开 /login -> 输入 x 可看到 y）
- 截图或接口返回示例（可选）

## 影响范围
- 受影响的模块/页面/接口

## 自检清单
- [ ] 可编译/可运行
- [ ] 自测基本用例通过
- [ ] 无明显控制台报错/告警
- [ ] 变更范围聚焦（无“修 Bug 顺便大改格式”的情况）
```

---

## 附录一：常见问题（FAQ）

**Q1：同一个 PR 里能不能顺手把格式全改了？**
A：不要。格式化/重排单独一个 PR，否则极易制造冲突、放大审阅成本。

**Q2：做到一半要下课了，main 又变了，怎么办？**
A：先 `commit`（或 `stash`），再 `merge origin/main`，解决冲突、跑起来，继续做。

**Q3：我的分支里有很多“WIP”提交，会不会脏？**
A：不会。最终合入 `main` 时使用 **Squash**，历史会被压成 1 条干净记录。

**Q4：我不会命令行，能用图形化吗？**
A：可以，VS Code / GitHub Desktop / Sourcetree 都可；但请仍然遵守本指南的步骤与检查项。

---

## 附录二：命令速查卡

```bash
# 开新分支（第一次）
git switch main && git pull origin main
git switch -c feat/登录页

# 每日开始前同步主干
git switch main && git pull origin main
git switch feat/登录页 && git merge origin/main

# 提交与推送
git add . && git commit -m "feat(login): 表单校验"
git push origin feat/登录页

# main 变了但我还没做完
# （选一：commit WIP 或 stash）
git add . && git commit -m "WIP: 进度"
# 或
# git stash

git fetch origin && git merge origin/main
# 如果用了 stash
git stash pop

# PR 通过后本地清理
git switch main && git pull origin main
git branch -d feat/登录页 && git fetch -p
```
