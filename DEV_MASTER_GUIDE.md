# 智考宝（JSPEndProject）开发总手册

> 本文档是项目唯一权威开发参考，整合了所有历史文档。旧文档（BACKEND_GUIDE、FULL_DEVELOPMENT_GUIDE、DEV_REFERENCE、ENVIRONMENT_USAGE_GUIDE、PROJECT_FLOW_IMPLEMENTATION_GUIDE、JAVA_SYNTAX_AND_SECURITY_GUIDE、FRONTEND_INTEGRATION_GUIDE）可以删除。

---

## 第一章 项目整体概览

### 1.1 技术栈

| 端 | 技术 |
|---|---|
| 后端 | Spring Boot 4.0 · MyBatis-Plus 3.5 · Spring Security · JWT · Redis · MySQL |
| 前端 | Vue 3 · Vite · Vue Router · Pinia · Element Plus · Axios · Tailwind CSS |

### 1.2 后端目录结构

```
src/main/java/com/example/jspendproject/
  common/
    enums/         ResultCode  UserRole  UserStatus
    exception/     BusinessException  GlobalExceptionHandler
    PageResult.java   分页统一响应
    Result.java       统一响应体
  config/
    CorsConfig.java             跨域（白名单来自配置文件）
    SecurityConfig.java         Spring Security + JWT 集成
    MyBatisPlusConfig.java      MyBatis-Plus 手动装配
    MyBatisPlusMetaHandler.java 自动填充 createTime
    RedisConfig.java            Redis 序列化
    SwaggerConfig.java          Swagger 文档
  security/
    JwtAuthFilter.java          JWT 解析过滤器
  utils/
    JwtTokenProvider.java       JWT 生成/解析
    MD5Util.java                密码加密
  entity/         数据库实体（不对外暴露）
  dto/            接收前端请求参数（带 @Valid）
  vo/             返回给前端的视图对象
  mapper/         数据库操作接口
  service/        业务接口
  service/impl/   业务实现
  controller/     HTTP 接口层
src/main/resources/
  application.yaml        主配置（激活 dev）
  application-dev.yml     开发环境配置（含数据库/Redis/CORS）
  init.sql                建表 + 初始数据
```

### 1.3 前端目录结构

```
frontend/src/
  api/
    auth.js       登录/注册接口 + token 工具函数（已完成）
    class.js      班级接口（待实现）
    question.js   题库/题目接口（待实现）
    exam.js       考试接口（待实现）
  assets/         静态资源
  components/     公共复用组件（待按需创建）
  layouts/
    DefaultLayout.vue   登录后主布局（导航+侧边栏）待实现
    AuthLayout.vue      登录注册专属布局（待实现）
  views/
    auth/
      LoginView.vue       登录页（待实现）
      RegisterView.vue    注册页（待实现）
    student/
      HomeView.vue        学生首页（待实现）
      ExamView.vue        参加考试（待实现）
      MistakeView.vue     错题本（待实现）
    teacher/
      ClassView.vue           我的班级（待实现）
      QuestionBankView.vue    题库管理（待实现）
      ExamManageView.vue      考试管理（待实现）
    admin/
      UserManageView.vue      用户管理（待实现）
  stores/
    user.js       Pinia 用户状态（待实现）
  router/
    index.js      路由表 + 登录守卫（待实现）
  utils/
    request.js    Axios 封装（已完成，不要修改）
  App.vue         根组件（只放 <router-view />）
  main.js         入口
  style.css       全局样式
vite.config.js    Vite 配置（代理 /api -> 8080）
```

### 1.4 数据库 13 张核心表

| 表名 | 说明 |
|---|---|
| t_user | 用户（管理员/教师/学生）|
| t_subject | 科目字典 |
| t_class | 班级 |
| t_class_student | 班级学生关联 |
| t_question_bank | 题库 |
| t_bank_class | 题库班级共享 |
| t_question | 题目 |
| t_exam | 考试 |
| t_exam_class | 考试班级发布 |
| t_exam_record | 考试记录 |
| t_answer_detail | 答题详情 |
| t_user_mistake | 错题本 |
| t_practice_record | 练习记录 |

---

## 第二章 环境配置说明

### 2.1 开发环境启动步骤

1. 启动 MySQL，创建数据库并执行建表脚本

```sql
CREATE DATABASE IF NOT EXISTS quiz_system DEFAULT CHARACTER SET utf8mb4;
-- 然后执行 src/main/resources/init.sql
```

2. 修改 `application-dev.yml` 中的数据库密码

```yaml
password: ${DB_PASSWORD:你的密码}  # 冒号后改成你的 MySQL 密码
```

3. 启动 Redis（默认端口 6379）

4. 启动后端（Spring Boot，端口 8080）

5. 启动前端

```bash
cd frontend
npm install   # 第一次需要
npm run dev   # 启动在 http://localhost:5173
```

6. 打开 http://localhost:5173 测试登录注册

### 2.2 配置文件说明

`application.yaml`（主配置，不要动）：
- 激活 dev 环境
- Jackson 日期格式、时区
- MyBatis-Plus 枚举处理
- JWT 密钥和过期时间（24小时）

`application-dev.yml`（开发环境，按需修改）：
- 支持环境变量覆盖，格式 `${变量名:默认值}`
- 数据库：`${DB_HOST:localhost}`、`${DB_PASSWORD:root}` 等
- Redis：`${REDIS_HOST:localhost}` 等
- CORS 白名单：`app.cors.allowed-origins`

### 2.3 Swagger 接口文档

后端启动后访问：http://localhost:8080/swagger-ui.html

---

## 第三章 后端开发规范

### 3.1 分层架构与请求流程

```
前端请求
  ↓
CorsConfig         检查跨域白名单
JwtAuthFilter      解析 Token -> 写入 SecurityContextHolder
SecurityConfig     白名单放行 / 未登录返回 401
  ↓
Controller         接收 DTO、触发 @Valid、调 Service、返回 Result
  ↓
Service/Impl       业务逻辑、事务、权限校验、抛 BusinessException
  ↓
Mapper             MyBatis-Plus Lambda 查询数据库
  ↓
MySQL / Redis
```

核心规则：
- Controller 不写业务逻辑，不操作数据库
- Service 不接触 HttpRequest，不返回 Result
- Mapper 不写业务逻辑
- Entity 不直接返回前端，用 VO 控制字段

### 3.2 新增业务模块四步法（以「班级」为例）

**Step 1 - DTO（接收参数）**

```java
// dto/ClassCreateDTO.java
@Data
@Schema(description = "创建班级请求参数")
public class ClassCreateDTO {

    @NotBlank(message = "班级名称不能为空")
    @Size(max = 100, message = "名称不超过100字")
    private String name;

    @Size(max = 500, message = "公告不超过500字")
    private String notice;
}
```

**Step 2 - VO（返回数据）**

```java
// vo/ClassVO.java
@Data
@Schema(description = "班级信息")
public class ClassVO {
    private Long id;
    private String name;
    private String inviteCode;
    private String notice;
    private LocalDateTime createTime;
}
```

**Step 3 - Service 接口 + Impl 实现**

```java
// service/ClassService.java
public interface ClassService extends IService<TClass> {
    ClassVO create(ClassCreateDTO dto, Long teacherId);
    PageResult<ClassVO> page(Long teacherId, int current, int size);
}

// service/impl/ClassServiceImpl.java
@Slf4j
@Service
@RequiredArgsConstructor
public class ClassServiceImpl extends ServiceImpl<ClassMapper, TClass>
        implements ClassService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ClassVO create(ClassCreateDTO dto, Long teacherId) {
        // 步骤一：业务校验（查重、权限）
        // 步骤二：组装 Entity
        // 步骤三：写库 this.baseMapper.insert(entity)
        // 步骤四：组装并返回 VO
        // 步骤五：log.info 打日志（可选）
    }
}
```

**Step 4 - Controller（HTTP 接口）**

```java
// controller/ClassController.java
@Tag(name = "班级模块")
@RestController
@RequestMapping("/api/class")
@RequiredArgsConstructor
public class ClassController {

    private final ClassService classService;

    @Operation(summary = "创建班级")
    @PostMapping
    public Result<ClassVO> create(@Valid @RequestBody ClassCreateDTO dto) {
        Long teacherId = (Long) SecurityContextHolder
                .getContext().getAuthentication().getPrincipal();
        return Result.success(classService.create(dto, teacherId));
    }

    @Operation(summary = "我的班级列表")
    @GetMapping
    public Result<PageResult<ClassVO>> page(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size) {
        Long teacherId = (Long) SecurityContextHolder
                .getContext().getAuthentication().getPrincipal();
        return Result.success(classService.page(teacherId, current, size));
    }
}
```

### 3.3 常用代码片段

**获取当前登录用户 ID：**
```java
Long userId = (Long) SecurityContextHolder
        .getContext().getAuthentication().getPrincipal();
```

**抛出业务异常：**
```java
throw BusinessException.notFound("班级不存在");
throw BusinessException.forbidden("无权限操作");
throw new BusinessException(ResultCode.USERNAME_EXISTS);
throw new BusinessException(ResultCode.BAD_REQUEST, "邀请码不存在");
```

**Result 返回：**
```java
Result.success(data)   // 成功带数据
Result.success()       // 成功无数据（增删改用这个）
```

**MyBatis-Plus Lambda 查询：**
```java
LambdaQueryWrapper<TClass> wrapper = new LambdaQueryWrapper<>()
        .eq(TClass::getTeacherId, teacherId)
        .eq(TClass::getIsDeleted, 0)
        .orderByDesc(TClass::getCreateTime);
List<TClass> list = this.baseMapper.selectList(wrapper);
```

**分页查询：**
```java
Page<TClass> page = new Page<>(current, size);
this.baseMapper.selectPage(page, wrapper);
return new PageResult<>(vos, page.getTotal(),
        page.getPages(), page.getCurrent(), page.getSize());
```

**软删除（逻辑删除）：**
```java
entity.setIsDeleted(1);
this.baseMapper.updateById(entity);
```

### 3.4 ResultCode 错误码追加规范

```
已有（用户模块 10xx）：
  1001 USERNAME_EXISTS
  1002 LOGIN_FAILED
  1003 ACCOUNT_DISABLED
  1004 USER_NOT_FOUND
  1005 TOKEN_INVALID
  1006 PASSWORD_NOT_MATCH

后续按模块分段追加：
  11xx 班级模块
  12xx 题库模块
  13xx 考试模块
  14xx 练习/错题模块
```

追加位置：`src/main/java/.../common/enums/ResultCode.java`

---

## 第四章 前端开发规范

### 4.1 各文件放什么代码

| 文件 | 放什么 |
|---|---|
| `api/xxx.js` | 对应模块的接口函数，每个函数调用 request.js |
| `utils/request.js` | Axios 封装，**已完成，不要修改** |
| `stores/user.js` | Pinia：token、userInfo、isLoggedIn、role、setLogin()、logout() |
| `router/index.js` | 路由表 + 登录守卫（未登录跳 /login）|
| `layouts/DefaultLayout.vue` | 登录后所有页面共用的框架（侧边栏+顶部导航+`<router-view>`）|
| `views/auth/LoginView.vue` | 登录页面 |
| `views/auth/RegisterView.vue` | 注册页面 |
| `views/student/` | 学生端各业务页面 |
| `views/teacher/` | 教师端各业务页面 |
| `views/admin/` | 管理员页面 |
| `components/` | 多个页面复用的子组件 |
| `App.vue` | 根组件，只放 `<router-view />` |
| `main.js` | 挂载 Vue + Pinia + Router + ElementPlus |

### 4.2 新增页面三步法

每新增一个业务页面只需：

```
步骤一：在 views/对应角色/ 下新建 XxxView.vue
步骤二：在 api/xxx.js 里写对应接口函数
步骤三：在 router/index.js 里注册路由
```

其他的（token 携带、401 处理、登录守卫）框架已经做好，不需要每个页面重复写。

### 4.3 stores/user.js 代码模板

```js
// frontend/src/stores/user.js
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))

  const isLoggedIn = computed(() => !!token.value)
  const role = computed(() => userInfo.value?.role ?? null)
  // 角色：0=管理员  1=教师  2=学生

  function setLogin(data) {
    token.value = data.token
    userInfo.value = {
      userId: data.userId,
      username: data.username,
      nickname: data.nickname,
      role: data.role
    }
    localStorage.setItem('token', data.token)
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  return { token, userInfo, isLoggedIn, role, setLogin, logout }
})
```

### 4.4 router/index.js 代码模板

```js
// frontend/src/router/index.js
import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const routes = [
  { path: '/login',    component: () => import('../views/auth/LoginView.vue') },
  { path: '/register', component: () => import('../views/auth/RegisterView.vue') },
  {
    path: '/',
    component: () => import('../layouts/DefaultLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      // 学生
      { path: 'home',    component: () => import('../views/student/HomeView.vue') },
      { path: 'exam',    component: () => import('../views/student/ExamView.vue') },
      { path: 'mistake', component: () => import('../views/student/MistakeView.vue') },
      // 教师
      { path: 'class',        component: () => import('../views/teacher/ClassView.vue') },
      { path: 'bank',         component: () => import('../views/teacher/QuestionBankView.vue') },
      { path: 'exam-manage',  component: () => import('../views/teacher/ExamManageView.vue') },
      // 管理员
      { path: 'users', component: () => import('../views/admin/UserManageView.vue') },
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/home' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 登录守卫：未登录访问需要认证的页面 -> 自动跳转登录页
router.beforeEach((to) => {
  const userStore = useUserStore()
  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    return '/login'
  }
})

export default router
```

### 4.5 main.js 代码模板

```js
// frontend/src/main.js
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import router from './router/index'
import App from './App.vue'
import './style.css'

const app = createApp(App)
app.use(createPinia())
app.use(router)
app.use(ElementPlus)
app.mount('#app')
```

### 4.6 App.vue 改为路由出口

```vue
<!-- frontend/src/App.vue（改为只有路由出口）-->
<template>
  <router-view />
</template>
```

### 4.7 api 模块写法模板

```js
// frontend/src/api/class.js
import request from '../utils/request'

// GET 请求（查询列表）
export function getMyClassesApi(params) {
  return request.get('/class', { params })
}

// POST 请求（创建）
export function createClassApi(payload) {
  return request.post('/class', payload)
}

// PUT 请求（修改）
export function updateClassApi(id, payload) {
  return request.put(`/class/${id}`, payload)
}

// DELETE 请求（删除）
export function deleteClassApi(id) {
  return request.delete(`/class/${id}`)
}
```

### 4.8 Vue 页面调用接口模板

```vue
<script setup>
import { ref, onMounted } from 'vue'
import { getMyClassesApi, createClassApi } from '../../api/class'

const list = ref([])
const loading = ref(false)

// 页面加载时拉数据
onMounted(() => loadList())

async function loadList() {
  loading.value = true
  try {
    list.value = await getMyClassesApi()
  } finally {
    loading.value = false
  }
}

async function handleCreate(formData) {
  await createClassApi(formData)
  await loadList()  // 刷新列表
}
</script>

<template>
  <div v-loading="loading">
    <div v-for="item in list" :key="item.id">{{ item.name }}</div>
  </div>
</template>
```

### 4.9 角色与页面对应关系

| 角色 | role 值 | 能访问的页面 |
|---|---|---|
| 管理员 | 0 | /users |
| 教师 | 1 | /class、/bank、/exam-manage |
| 学生 | 2 | /home、/exam、/mistake |

登录成功后 `DefaultLayout.vue` 根据 `userStore.role` 动态显示对应菜单。

---

## 第五章 认证接口说明（已完成）

### 5.1 注册接口

- **URL：** `POST /api/auth/register`
- **无需 Token**
- **请求体：**

```json
{
  "username": "student001",
  "password": "123456",
  "confirmPassword": "123456",
  "nickname": "小明"
}
```

- **成功响应：** `{ "code": 200, "message": "操作成功", "data": null }`
- **失败码：** 400 参数错误 / 1001 用户名已存在 / 1006 密码不一致

### 5.2 登录接口

- **URL：** `POST /api/auth/login`
- **无需 Token**
- **请求体：**

```json
{
  "username": "student001",
  "password": "123456"
}
```

- **成功响应：**

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "token": "eyJhbGci...",
    "userId": 2,
    "username": "student001",
    "nickname": "小明",
    "role": 2
  }
}
```

- **失败码：** 1002 账号密码错误 / 1003 账号被禁用

### 5.3 其他接口 Token 携带方式

登录成功后，前端的 `request.js` 会自动从 localStorage 读取 token 并附加到请求头：

```
Authorization: Bearer eyJhbGci...
```

你不需要手动处理，所有接口调用只要用 `request.js` 发出的就会自动携带。

---

## 第六章 常见问题排查

| 现象 | 排查方向 |
|---|---|
| 前端报 404 `/api/xxx` | 检查 Vite 是否启动、后端是否跑在 8080 |
| 前端报跨域错误 | 检查 `application-dev.yml` 的 `app.cors.allowed-origins` 是否包含前端地址 |
| 返回 401 | Token 过期或未登录，清空 localStorage 重新登录 |
| 返回 403 | 当前角色无权访问该接口 |
| 注册报 400 | confirmPassword 字段未传或格式不对 |
| SQL 报错找不到表 | 检查是否执行了 init.sql 建表脚本 |
| 中文乱码 | 检查 application-dev.yml 的 server.servlet.encoding 配置 |
| 编译失败 | 运行 `mvn -DskipTests compile` 查看具体报错 |

---

## 第七章 开发进度参考

```
已完成：
  ✅ 后端基础架构（Security + JWT + Redis + MyBatis-Plus）
  ✅ 注册接口（含 confirmPassword 校验）
  ✅ 登录接口（JWT 签发）
  ✅ 统一响应 Result + 全局异常处理
  ✅ 前端 Axios 封装（自动带 token、统一解包）
  ✅ 前端 api/auth.js（登录注册调用）
  ✅ 前端登录注册联调页面
  ✅ 前端工程化目录结构（router/stores/views/layouts/api）

待开发（建议顺序）：
  ⬜ 前端：stores/user.js + router/index.js + main.js + App.vue
  ⬜ 前端：LoginView.vue + RegisterView.vue（替换现有 App.vue）
  ⬜ 前端：DefaultLayout.vue（主布局）
  ⬜ 后端 + 前端：班级模块（创建/加入/列表）
  ⬜ 后端 + 前端：题库模块（创建/管理/共享）
  ⬜ 后端 + 前端：题目模块（增删改查/导入）
  ⬜ 后端 + 前端：考试模块（创建/发布/参与/交卷）
  ⬜ 后端 + 前端：成绩/错题本/练习记录
```
