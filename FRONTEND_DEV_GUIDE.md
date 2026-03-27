# 前端开发详细手册

说明每个目录和文件的职责，以及每个业务页面要写什么内容。不包含具体实现代码。

---

## 第一章 目录结构与职责总览

```
frontend/src/
  api/           每模块一个文件，只写接口调用函数
  assets/        静态资源（图片、图标）
  components/    公共复用子组件
  layouts/       页面布局外壳
  views/         业务页面
  stores/        Pinia 全局状态
  router/        路由表 + 登录守卫
  utils/         工具函数
  App.vue        根组件（只放 router-view）
  main.js        入口文件
  style.css      全局样式
```

数据流向：
```
用户操作页面（views/）
  → 调用 api/ 里的接口函数
  → 通过 utils/request.js 发请求（自动带 token，自动解包响应）
  → Vite 代理转发到后端 localhost:8080
  → 返回数据展示在页面，登录信息存入 stores/user.js
```

---

## 第二章 各目录详细说明

### 2.1 api/ — 接口调用文件

每个业务模块一个文件，**只写调用后端接口的函数**，不写业务逻辑。

| 文件 | 放哪些接口函数 |
|---|---|
| `auth.js` | 登录（loginApi）、注册（registerApi）、token 存取（已完成）|
| `class.js` | 创建班级、班级列表（分页）、班级详情、学生加入班级、解散班级 |
| `question.js` | 题库列表、创建题库、题目增删改查、题目导入 |
| `exam.js` | 创建考试、发布考试、考试列表、进入考试、提交答卷、查看成绩 |

函数命名规范：动词 + 模块名 + Api，例如 `createClassApi`、`getMyClassesApi`、`submitExamApi`

---

### 2.2 stores/ — Pinia 全局状态

存**跨页面共享**的数据。单个页面自用的数据（列表、表单）直接用 ref() 写在页面里，不放 store。

| 文件 | 存什么内容 |
|---|---|
| `user.js` | token、用户信息（userId/username/nickname/role）、isLoggedIn 计算属性、setLogin() 登录方法、logout() 退出方法 |

何时从 store 读数据：
- 顶部导航显示用户昵称 → 从 `userStore.userInfo.nickname` 读
- 侧边栏根据角色显示不同菜单 → 从 `userStore.role` 读
- 登录守卫判断是否登录 → 从 `userStore.isLoggedIn` 读

---

### 2.3 router/ — 路由配置

| 内容 | 说明 |
|---|---|
| 路由表 | URL 路径和 views/ 里 .vue 文件的对应关系 |
| meta: requiresAuth | 标记该路由需要登录才能访问 |
| beforeEach 守卫 | 未登录访问受保护页面 → 自动跳 /login；已登录访问 /login → 自动跳 /home |
| 懒加载写法 | 每个路由用动态 import，访问时才加载，加快首屏速度 |

路由分两类：
- 不需要登录：/login、/register
- 需要登录：所有业务页面，嵌套在 DefaultLayout 的 children 里

---

### 2.4 layouts/ — 页面布局框架

把「外壳」和「内容」分离，外壳只写一次，所有页面复用。

| 文件 | 包含什么 | 使用场景 |
|---|---|---|
| `DefaultLayout.vue` | 侧边栏菜单（按角色显示）+ 顶部导航（昵称+退出按钮）+ router-view 内容区 | 登录后所有业务页面 |
| `AuthLayout.vue` | 居中卡片容器，无导航栏 | 登录页、注册页（可选）|

DefaultLayout 侧边栏菜单按角色区分：
- 管理员（role=0）：用户管理
- 教师（role=1）：我的班级、题库管理、考试管理
- 学生（role=2）：首页、参加考试、错题本

---

### 2.5 views/ — 业务页面

每个 .vue 文件只写该页面自己的内容，**不写导航栏、不写布局外壳**。

#### views/auth/ — 登录注册

| 文件 | 页面包含什么内容 |
|---|---|
| `LoginView.vue` | 用户名输入框、密码输入框、登录按钮、错误信息提示区、跳转注册页的链接 |
| `RegisterView.vue` | 用户名输入框、昵称输入框、密码输入框、确认密码输入框、注册按钮、错误提示区、跳转登录页链接 |

#### views/student/ — 学生端

| 文件 | 页面包含什么内容 |
|---|---|
| `HomeView.vue` | 欢迎语（显示昵称）、待参加考试卡片列表、最近考试成绩摘要、错题数量统计入口 |
| `ExamView.vue` | 可参加的考试列表 → 点击进入考试 → 倒计时 + 题目作答区域 → 提交按钮 → 提交后显示成绩卡片 |
| `MistakeView.vue` | 错题列表（题干+我的答案+正确答案+解析）、按科目或题库筛选、标记已掌握按钮 |

#### views/teacher/ — 教师端

| 文件 | 页面包含什么内容 |
|---|---|
| `ClassView.vue` | 班级列表（分页）、创建班级弹窗（名称+公告）、查看邀请码、查看班级学生数、解散班级操作 |
| `QuestionBankView.vue` | 题库列表、创建题库弹窗、进入题库查看题目列表、题目增删改查、Excel 导入题目、共享题库给班级 |
| `ExamManageView.vue` | 考试列表、创建考试弹窗（名称+题库+时长+开始结束时间）、发布给班级、查看参与情况和成绩统计 |

#### views/admin/ — 管理员端

| 文件 | 页面包含什么内容 |
|---|---|
| `UserManageView.vue` | 用户列表（分页+按角色/用户名搜索）、禁用账号按钮、启用账号按钮 |

---

### 2.6 components/ — 公共复用子组件

**规则：同一段 UI 逻辑在两个以上页面出现时抽取，只用一次的不抽。**

#### 建议的组件清单

| 组件文件 | 功能描述 | 被哪些页面使用 |
|---|---|---|
| `AuthCard.vue` | 登录注册通用居中卡片容器（含标题插槽和内容插槽）| LoginView、RegisterView |
| `PageTable.vue` | 通用分页表格（表格+底部分页器，接收列配置和数据）| ClassView、UserManageView 等所有列表页 |
| `SearchBar.vue` | 搜索输入框 + 搜索按钮 + 重置按钮的组合 | 所有有搜索功能的列表页 |
| `QuestionItem.vue` | 单道题展示（题干+选项+答案+解析）| ExamView 作答、MistakeView 错题回顾 |
| `ScoreCard.vue` | 成绩展示卡片（得分+对错题数+及格状态+用时）| HomeView 最近成绩、ExamView 提交后 |
| `EmptyState.vue` | 空状态占位（无数据时的提示图标+文字）| 所有列表页无数据时 |
| `ConfirmPopover.vue` | 气泡确认框（比弹窗更轻量，适合表格行操作）| 解散班级、禁用账号等危险操作 |

#### 组件内部三块内容说明

**script 部分：**
- `defineProps()`：声明接收哪些父组件传来的数据（如列表数据、配置项）
- `defineEmits()`：声明向父组件发出哪些事件（如「用户点了搜索」「用户点了删除」）
- 组件内部私有的状态（只影响该组件的数据）

**template 部分：**
- 只写该组件负责的 HTML 结构，不写整个页面

**style scoped 部分：**
- 该组件私有的样式，`scoped` 确保不影响其他组件

#### 组件间通信规则

```
父组件 → 子组件：通过 props 传数据
子组件 → 父组件：通过 emit 发事件
跨多层组件共享：用 Pinia store（如用户信息）
```

**典型例子：**
- `PageTable.vue` 接收 `data`（列表数据）和 `total`（总条数）两个 prop
- 用户翻页时，组件向父页面 emit `page-change` 事件
- 父页面收到事件后，更新 current 值，重新调接口刷新数据
- 父页面不需要关心分页器怎么显示，组件内部处理

---

### 2.7 utils/ — 工具函数

| 文件 | 放什么 |
|---|---|
| `request.js` | Axios 封装（已完成，不要修改）|
| `format.js`（按需创建）| 时间格式化、分数格式化等纯工具函数 |
| `validate.js`（按需创建）| 通用表单校验（如校验用户名格式是否合法）|

---

## 第三章 业务页面内部代码组织顺序

每个 views/ 下的页面，script 和 template 按以下顺序写：

**script 部分：**
1. import 区：引入 api 函数、store、router、Element Plus 方法
2. 状态声明：列表数据、分页参数、弹窗开关、表单数据、loading 状态
3. onMounted：页面加载完成后自动调接口拉初始数据
4. 接口调用方法：loadList（拉列表）、handleCreate（提交新增）、handleDelete（删除）等
5. 工具方法：格式转换、条件判断等纯函数

**template 部分：**
1. 顶部操作栏：搜索框、新增按钮
2. 数据展示区：表格或卡片列表
3. 分页器
4. 弹窗/抽屉：放在 template 最底部

---

## 第四章 新增页面三步法

```
步骤一：在 views/对应角色/ 下新建 XxxView.vue
步骤二：在 api/xxx.js 里补充该页面需要的接口函数
步骤三：在 router/index.js 的 children 里注册路由
```

框架已处理好、不需要每个页面重复做的事：
- token 自动携带 → request.js 处理
- 401 未登录自动跳登录页 → request.js 处理
- 登录守卫 → router/index.js 的 beforeEach 处理
- 导航和布局 → DefaultLayout.vue 处理

---

## 第五章 开发进度清单

```
优先级 1 — 基础架构（先做完这4个，整个前端才能跑起来）：
  [ ] stores/user.js
  [ ] router/index.js
  [ ] main.js
  [ ] App.vue（改为只放 router-view）

优先级 2 — 登录注册：
  [ ] views/auth/LoginView.vue
  [ ] views/auth/RegisterView.vue

优先级 3 — 主布局：
  [ ] layouts/DefaultLayout.vue

优先级 4 — 业务页面（按模块顺序）：
  [ ] views/teacher/ClassView.vue
  [ ] views/student/HomeView.vue
  [ ] views/teacher/QuestionBankView.vue
  [ ] views/teacher/ExamManageView.vue
  [ ] views/student/ExamView.vue
  [ ] views/student/MistakeView.vue
  [ ] views/admin/UserManageView.vue

配套 api 文件（开发页面时同步补充）：
  [ ] api/class.js
  [ ] api/question.js
  [ ] api/exam.js

公共组件（开发中发现复用时抽取）：
  [ ] components/AuthCard.vue
  [ ] components/PageTable.vue
  [ ] components/SearchBar.vue
  [ ] components/QuestionItem.vue
  [ ] components/ScoreCard.vue
  [ ] components/EmptyState.vue
```
