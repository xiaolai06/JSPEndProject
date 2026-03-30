# 后端开发详细手册

说明每个目录和文件的职责、每个业务模块需要哪些文件、数据如何在各层流转，以及所有注解的含义。

---

## 第一章 后端目录与文件职责

### 1.1 目录结构总览

```
src/main/java/com/example/jspendproject/
  common/
    enums/
      ResultCode.java       所有接口状态码枚举
      UserRole.java         用户角色枚举
      UserStatus.java       用户状态枚举
    exception/
      BusinessException.java        自定义业务异常
      GlobalExceptionHandler.java   全局异常拦截
    PageResult.java         分页响应包装
    Result.java             统一响应体
  config/                   全局配置（已完成，不需要动）
  security/
    JwtAuthFilter.java      JWT 解析过滤器（已完成）
  utils/
    JwtTokenProvider.java   JWT 工具（已完成）
    MD5Util.java            密码加密（已完成）
  entity/     数据库实体（每张表一个类）
  dto/        接收前端参数
  vo/         返回给前端的数据
  mapper/     数据库操作接口
  service/    业务接口
  service/impl/ 业务实现
  controller/ HTTP 接口
```

### 1.2 数据流转对象说明

| 对象 | 位置 | 作用 | 流转方向 |
|---|---|---|---|
| DTO | dto/ | 接收前端请求参数，带 @Valid 校验 | 前端 → Controller → Service |
| Entity | entity/ | 数据库表字段映射 | Service ↔ Mapper ↔ MySQL |
| VO | vo/ | 返回给前端的数据，控制暴露字段 | Service → Controller → 前端 |
| PageResult | common/ | 分页查询包装 | Service → Controller → 前端 |
| Result | common/ | 统一 HTTP 响应体 | Controller → 前端 |

**核心规则：**
- Entity 不能直接返回前端（密码等敏感字段会泄露）
- DTO 不进数据库，只用于接收和校验前端参数
- Controller 不写业务逻辑，不直接操作数据库
- Service 不接触 HttpRequest，不返回 Result

---

## 第二章 各层文件放什么内容

### 2.1 entity/ — 数据库实体

**每个文件放什么：**
- `@Data`：Lombok，自动生成 getter/setter/toString
- `@TableName("t_xxx")`：对应哪张数据库表
- `@TableId(type = IdType.AUTO)`：主键字段，数据库自增
- 所有表字段，字段名用驼峰（MyBatis-Plus 自动和数据库下划线互转）
- `@TableField(fill = FieldFill.INSERT)`：createTime 自动填充
- `isDeleted` 软删除标记字段（0正常 1删除）
- **不写任何方法，不写业务逻辑**

**命名规则：**
- 表名去掉 `t_` 前缀转大驼峰：`t_class` → `TClass`，`t_exam_record` → `TExamRecord`

**需要新建的 Entity 清单：**

| Entity 文件 | 对应数据库表 | 关键字段 |
|---|---|---|
| `TClass.java` | t_class | id, name, teacherId, inviteCode, notice, isDeleted, createTime |
| `TClassStudent.java` | t_class_student | id, classId, studentId, createTime |
| `TSubject.java` | t_subject | id, name, createTime |
| `TQuestionBank.java` | t_question_bank | id, name, teacherId, subjectId, isDeleted, createTime |
| `TBankClass.java` | t_bank_class | id, bankId, classId, createTime |
| `TQuestion.java` | t_question | id, bankId, content, optionA/B/C/D, answer, analysis, type, isDeleted |
| `TExam.java` | t_exam | id, title, bankId, teacherId, duration, startTime, endTime, status, isDeleted |
| `TExamClass.java` | t_exam_class | id, examId, classId, createTime |
| `TExamRecord.java` | t_exam_record | id, examId, studentId, score, submitTime, status |
| `TAnswerDetail.java` | t_answer_detail | id, recordId, questionId, studentAnswer, isCorrect |
| `TUserMistake.java` | t_user_mistake | id, userId, questionId, bankId, isMastered, createTime |
| `TPracticeRecord.java` | t_practice_record | id, userId, bankId, questionId, isCorrect, createTime |

---

### 2.2 dto/ — 接收前端参数

**每个文件放什么：**
- `@Data`：自动 getter/setter
- `@Schema(description = "...")`：Swagger 文档说明
- 每个字段根据需要加校验注解（见注解章节）
- **只包含前端需要传入的字段，不包含 id、createTime 等由后端生成的字段**

**需要新建的 DTO 清单：**

| DTO 文件 | 对应操作 | 包含字段 |
|---|---|---|
| `ClassCreateDTO.java` | 教师创建班级 | name（必填，最多100字）、notice（选填，最多500字）|
| `ClassJoinDTO.java` | 学生加入班级 | inviteCode（必填）|
| `SubjectCreateDTO.java` | 创建科目 | name（必填）|
| `BankCreateDTO.java` | 创建题库 | name（必填）、subjectId（必填）|
| `QuestionCreateDTO.java` | 新增题目 | bankId（必填）、content（必填）、optionA/B/C/D（必填）、answer（必填，A/B/C/D）、analysis（选填）、type（必填）|
| `ExamCreateDTO.java` | 创建考试 | title（必填）、bankId（必填）、duration（必填，5-300分钟）、startTime（必填）、endTime（必填）|
| `ExamPublishDTO.java` | 发布考试给班级 | examId（必填）、classIdList（必填，班级ID列表）|
| `SubmitExamDTO.java` | 学生提交答卷 | examId（必填）、answers（必填，题目ID和答案的列表）|
| `UserStatusDTO.java` | 管理员修改用户状态 | userId（必填）、status（必填，0禁用1正常）|

---

### 2.3 vo/ — 返回给前端的数据

**每个文件放什么：**
- `@Data`：自动 getter/setter
- `@Schema(description = "...")`：Swagger 说明
- **只包含前端需要显示的字段**，不包含密码等敏感字段
- 可以聚合多张表的数据（Entity 里没有的字段也可以加）

**需要新建的 VO 清单：**

| VO 文件 | 对应场景 | 包含字段 |
|---|---|---|
| `ClassVO.java` | 班级信息 | id, name, inviteCode, notice, studentCount（聚合）, createTime |
| `ClassStudentVO.java` | 班级内学生 | userId, nickname, username, joinTime |
| `SubjectVO.java` | 科目信息 | id, name |
| `BankVO.java` | 题库信息 | id, name, subjectId, subjectName（聚合）, questionCount（聚合）, createTime |
| `QuestionVO.java` | 题目信息 | id, bankId, content, optionA/B/C/D, answer, analysis, type |
| `ExamVO.java` | 考试信息 | id, title, bankId, duration, startTime, endTime, status, questionCount（聚合）|
| `ExamRecordVO.java` | 考试成绩 | id, examId, examTitle, score, totalScore, submitTime, status |
| `MistakeVO.java` | 错题信息 | questionId, content, optionA/B/C/D, answer, analysis, myAnswer, isMastered |
| `UserVO.java` | 用户信息（管理员查询）| id, username, nickname, role, status, createTime |

---

### 2.4 mapper/ — 数据库操作接口

**每个文件放什么：**
- `@Mapper` 注解
- 继承 `BaseMapper<对应Entity>`，自动获得所有基础 CRUD 方法
- 简单查询不需要写任何额外代码
- 只有复杂多表联查才需要自定义方法（加 @Select 注解）

**继承后自动获得的方法（无需写任何代码）：**
- `selectById(id)` 按主键查单条
- `selectList(wrapper)` 按条件查列表
- `selectPage(page, wrapper)` 分页查询
- `insert(entity)` 插入，insert 后 entity 的 id 字段自动回填
- `updateById(entity)` 按主键更新
- `deleteById(id)` 按主键删除

**需要新建的 Mapper 清单：**

| Mapper 文件 | 对应 Entity | 是否需要自定义 SQL |
|---|---|---|
| `ClassMapper.java` | TClass | 不需要 |
| `ClassStudentMapper.java` | TClassStudent | 可能需要：联查 t_user 显示学生信息 |
| `QuestionBankMapper.java` | TQuestionBank | 可能需要：查询时聚合题目数量 |
| `QuestionMapper.java` | TQuestion | 不需要 |
| `ExamMapper.java` | TExam | 不需要 |
| `ExamClassMapper.java` | TExamClass | 不需要 |
| `ExamRecordMapper.java` | TExamRecord | 可能需要：统计成绩分布 |
| `AnswerDetailMapper.java` | TAnswerDetail | 不需要 |
| `UserMistakeMapper.java` | TUserMistake | 不需要 |

---

### 2.5 service/ — 业务接口

**每个文件放什么：**
- 继承 `IService<对应Entity>`
- 只声明方法签名（方法名、参数、返回类型）
- 每个方法写 JavaDoc 注释
- 不写任何实现

**需要新建的 Service 清单：**

| Service 接口 | 方法列表 |
|---|---|
| `ClassService.java` | create(dto,teacherId)、joinByCode(inviteCode,studentId)、pageByTeacher(teacherId,current,size)、getDetail(classId,userId)、dissolve(classId,teacherId)、listStudents(classId,teacherId) |
| `QuestionBankService.java` | create(dto,teacherId)、pageByTeacher(teacherId,current,size)、shareToClass(bankId,classId,teacherId)、delete(bankId,teacherId) |
| `QuestionService.java` | create(dto,teacherId)、update(id,dto,teacherId)、delete(id,teacherId)、pageByBank(bankId,current,size) |
| `ExamService.java` | create(dto,teacherId)、publish(dto,teacherId)、pageByTeacher(teacherId,current,size)、pageForStudent(studentId,current,size)、getDetail(examId,userId) |
| `ExamRecordService.java` | startExam(examId,studentId)、submitExam(dto,studentId)、getRecord(recordId,studentId)、pageByStudent(studentId,current,size) |
| `MistakeService.java` | pageByStudent(studentId,current,size)、markMastered(questionId,studentId) |
| `UserService.java` | page(current,size,keyword)、updateStatus(dto) |

---

### 2.6 service/impl/ — 业务实现

**每个文件放什么：**
- 类注解：`@Slf4j`、`@Service`、`@RequiredArgsConstructor`
- 继承 `ServiceImpl<Mapper, Entity>`，实现对应 Service 接口
- 注入其他 Mapper 或 Service：`private final XxxMapper xxxMapper`
- 写操作方法加 `@Transactional(rollbackFor = Exception.class)`

**每个方法按四步写：**

```
步骤一：业务校验
  - 查询资源是否存在，不存在 throw notFound()
  - 校验当前用户是否有权限，无权限 throw forbidden()
  - 校验业务规则（是否已加入、考试是否已开始等）

步骤二：组装 Entity
  - new Entity 对象
  - 逐个 set 字段值
  - isDeleted 默认设 0

步骤三：操作数据库
  - 新增：this.baseMapper.insert(entity)
  - 修改：this.baseMapper.updateById(entity)
  - 软删除：entity.setIsDeleted(1); this.baseMapper.updateById(entity)

步骤四：组装并返回 VO
  - new VO 对象
  - BeanUtils.copyProperties(entity, vo) 复制同名字段
  - 手动设置聚合字段
  - return vo
```

---

### 2.7 controller/ — HTTP 接口层

**每个文件放什么：**
- 类注解：`@Tag(name="模块名")`、`@RestController`、`@RequestMapping("/api/xxx")`、`@RequiredArgsConstructor`
- 注入对应 Service
- 获取当前登录用户 ID 的固定写法放在私有方法里
- 每个接口方法：`@Operation(summary="说明")` + HTTP 方法注解 + 参数注解 + 调用 Service + 返回 Result
- 不写任何业务逻辑，不操作数据库

**需要新建的 Controller 清单：**

| Controller | URL 前缀 | 包含接口 |
|---|---|---|
| `ClassController.java` | /api/class | POST 创建、GET 分页列表、POST /join 加入、GET /{id} 详情、DELETE /{id} 解散、GET /{id}/students 学生列表 |
| `QuestionBankController.java` | /api/bank | POST 创建、GET 分页列表、DELETE /{id} 删除、POST /{id}/share 共享 |
| `QuestionController.java` | /api/question | POST 创建、PUT /{id} 修改、DELETE /{id} 删除、GET 分页列表 |
| `ExamController.java` | /api/exam | POST 创建、POST /publish 发布、GET 教师列表、GET /student 学生可见列表、GET /{id} 详情 |
| `ExamRecordController.java` | /api/record | POST /start 开始考试、POST /submit 提交答卷、GET /{id} 查看成绩、GET 我的成绩列表 |
| `MistakeController.java` | /api/mistake | GET 错题列表、PUT /{questionId}/master 标记已掌握 |
| `UserController.java` | /api/user | GET 用户列表（管理员）、PUT /status 修改用户状态 |

---

## 第三章 完整业务数据流向

### 3.1 一次请求的完整流转路径

```
前端发请求
  ↓
CorsConfig        检查跨域白名单
  ↓
JwtAuthFilter     解析 Header 中的 Token
                  → 有效：解析 userId 写入 SecurityContextHolder
                  → 无效：不写入，继续向下
  ↓
SecurityConfig    检查路径权限
                  → 白名单路径（/api/auth/**）：放行
                  → 有认证信息：放行
                  → 无认证信息 + 需认证路径：返回 401
  ↓
Controller        接收参数，@Valid 触发 DTO 校验
                  → 校验失败：GlobalExceptionHandler 返回 400
                  → 校验通过：调用 Service
  ↓
ServiceImpl       执行业务逻辑
                  → 校验不通过：throw BusinessException，GlobalExceptionHandler 捕获返回错误码
                  → 通过：操作 Mapper，返回 VO
  ↓
Mapper            执行 SQL，返回 Entity
  ↓
Controller        Result.success(vo) 包装返回
  ↓
前端收到 JSON 响应
```

### 3.2 班级模块数据流向示例

**创建班级：**
```
POST /api/class  Body:{name, notice}
  → Controller 从上下文取 teacherId
  → 调 classService.create(dto, teacherId)
  → ServiceImpl：组装 TClass，生成 inviteCode，insert 写库
  → 返回 ClassVO（含 id、name、inviteCode）
  → Result.success(classVO) 返回前端
```

**学生加入班级：**
```
POST /api/class/join?inviteCode=AB3X9K
  → Controller 取 studentId
  → 调 classService.joinByCode(inviteCode, studentId)
  → 校验①：按 inviteCode 查 TClass，不存在 → throw notFound
  → 校验②：查 t_class_student 是否已加入 → 已加入 → throw badRequest
  → 组装 TClassStudent，insert 写库
  → Result.success()（无数据）
```

**提交考试答卷：**
```
POST /api/record/submit  Body:{examId, answers:[{questionId,answer}]}
  → 校验：考试存在且已开始、未超时、未提交过
  → 遍历 answers，对比正确答案，统计得分
  → 批量 insert t_answer_detail
  → update t_exam_record 写入 score、submitTime
  → 自动写入错题到 t_user_mistake
  → 返回 ExamRecordVO（得分、对错数）
```

---

## 第四章 各模块开发文件清单

### 4.1 班级模块
```
entity/TClass.java
entity/TClassStudent.java
mapper/ClassMapper.java
mapper/ClassStudentMapper.java
dto/ClassCreateDTO.java
vo/ClassVO.java
vo/ClassStudentVO.java
service/ClassService.java
service/impl/ClassServiceImpl.java
controller/ClassController.java
ResultCode 追加：CLASS_NOT_FOUND(1101)  INVITE_CODE_INVALID(1102)  ALREADY_JOINED(1103)
```

### 4.2 题库/题目模块
```
entity/TQuestionBank.java
entity/TQuestion.java
entity/TBankClass.java
mapper/QuestionBankMapper.java
mapper/QuestionMapper.java
mapper/BankClassMapper.java
dto/BankCreateDTO.java
dto/QuestionCreateDTO.java
dto/QuestionUpdateDTO.java
vo/BankVO.java
vo/QuestionVO.java
service/QuestionBankService.java
service/QuestionService.java
service/impl/QuestionBankServiceImpl.java
service/impl/QuestionServiceImpl.java
controller/QuestionBankController.java
controller/QuestionController.java
ResultCode 追加：BANK_NOT_FOUND(1201)  QUESTION_NOT_FOUND(1202)
```

### 4.3 考试模块
```
entity/TExam.java
entity/TExamClass.java
entity/TExamRecord.java
entity/TAnswerDetail.java
mapper/ExamMapper.java
mapper/ExamClassMapper.java
mapper/ExamRecordMapper.java
mapper/AnswerDetailMapper.java
dto/ExamCreateDTO.java
dto/ExamPublishDTO.java
dto/SubmitExamDTO.java
vo/ExamVO.java
vo/ExamRecordVO.java
service/ExamService.java
service/ExamRecordService.java
service/impl/ExamServiceImpl.java
service/impl/ExamRecordServiceImpl.java
controller/ExamController.java
controller/ExamRecordController.java
ResultCode 追加：EXAM_NOT_FOUND(1301)  EXAM_NOT_STARTED(1302)  EXAM_ENDED(1303)  EXAM_SUBMITTED(1304)
```

### 4.4 错题/练习模块
```
entity/TUserMistake.java
entity/TPracticeRecord.java
mapper/UserMistakeMapper.java
mapper/PracticeRecordMapper.java
vo/MistakeVO.java
service/MistakeService.java
service/impl/MistakeServiceImpl.java
controller/MistakeController.java
ResultCode 追加：PRACTICE_BANK_EMPTY(1401)
```

### 4.5 用户管理模块（管理员）
```
dto/UserStatusDTO.java
vo/UserVO.java
service/UserService.java        （已有，追加 page 和 updateStatus 方法）
service/impl/UserServiceImpl.java  （已有，追加实现）
controller/UserController.java
```

---

## 第五章 注解详细说明

### 5.1 类级别注解

| 注解 | 用在哪 | 作用 |
|---|---|---|
| `@RestController` | Controller 类 | 声明为 REST 控制器，返回值自动序列化为 JSON |
| `@RequestMapping("/api/xxx")` | Controller 类 | 该类所有接口的 URL 前缀 |
| `@Service` | ServiceImpl 类 | 声明为 Spring Bean，由 Spring 管理 |
| `@RequiredArgsConstructor` | Controller/ServiceImpl | Lombok：自动生成构造方法注入，替代 @Autowired |
| `@Slf4j` | ServiceImpl 类 | Lombok：自动生成 `log` 对象，可用 `log.info()` |
| `@Transactional(rollbackFor=Exception.class)` | ServiceImpl 写操作方法 | 开启事务，异常时自动回滚 |
| `@Mapper` | Mapper 接口 | 声明为 MyBatis Mapper |
| `@Configuration` | Config 类 | 声明为配置类 |
| `@Component` | 过滤器/工具类 | 声明为普通 Spring Bean |
| `@RestControllerAdvice` | GlobalExceptionHandler | 全局捕获所有 Controller 异常 |
| `@Data` | Entity/DTO/VO 类 | Lombok：自动生成 getter/setter/toString 等 |

---

### 5.2 方法级别注解

| 注解 | 用在哪 | 作用 |
|---|---|---|
| `@GetMapping` | Controller 方法 | 处理 HTTP GET（查询） |
| `@PostMapping` | Controller 方法 | 处理 HTTP POST（新增/操作） |
| `@PutMapping("/{id}")` | Controller 方法 | 处理 HTTP PUT（修改） |
| `@DeleteMapping("/{id}")` | Controller 方法 | 处理 HTTP DELETE（删除） |
| `@ExceptionHandler(Xxx.class)` | GlobalExceptionHandler 方法 | 捕获指定类型异常 |
| `@Bean` | Config 方法 | 方法返回值交给 Spring 管理 |
| `@Operation(summary="说明")` | Controller 方法 | Swagger 文档接口名称 |

---

### 5.3 参数级别注解

| 注解 | 作用 | 使用场景 |
|---|---|---|
| `@Valid` | 触发 DTO 字段校验 | 必须加在 @RequestBody DTO 参数前，否则校验不生效 |
| `@RequestBody` | 从请求体 JSON 读取参数 | POST/PUT 请求接收前端 JSON |
| `@PathVariable` | 从 URL 路径读取参数 | `/class/{id}` 中读取 id |
| `@RequestParam` | 从 URL 查询参数读取 | `?page=1` 中读取 page |
| `@RequestParam(defaultValue="1")` | 有默认值的查询参数 | 分页参数 current/size |

使用场景对照：
```
GET  /api/class?current=1  → @RequestParam int current
GET  /api/class/5          → @PathVariable Long id
POST /api/class  {json}   → @Valid @RequestBody ClassCreateDTO dto
```

---

### 5.4 DTO 字段校验注解

| 注解 | 作用 | 典型场景 |
|---|---|---|
| `@NotBlank(message="xxx")` | 字符串不能为 null 且不能是空字符串 | 用户名、密码、班级名等必填文本 |
| `@NotNull(message="xxx")` | 对象/数字不能为 null | ID 字段、数字类型必填项 |
| `@Size(min=n, max=n)` | 字符串长度范围 | `@Size(min=6,max=32)` 密码长度 |
| `@Min(value=n)` | 数字最小值 | `@Min(1)` 页码最小为 1 |
| `@Max(value=n)` | 数字最大值 | `@Max(300)` 考试时长最多 300 分钟 |
| `@Pattern(regexp="...")` | 正则格式校验 | `@Pattern(regexp="^[a-zA-Z0-9_]+$")` 用户名格式 |
| `@Schema(description="", example="")` | Swagger 文档字段说明 | 所有 DTO/VO 字段都建议加 |

校验失败时：GlobalExceptionHandler 自动捕获，提取第一条错误信息，返回 `{code:400, message:"班级名称不能为空"}`

---

### 5.5 Entity 字段注解

| 注解 | 作用 |
|---|---|
| `@TableName("t_xxx")` | 指定对应数据库表名 |
| `@TableId(type = IdType.AUTO)` | 主键字段，数据库自增 |
| `@TableField(fill = FieldFill.INSERT)` | 插入时自动填充（createTime）|
| `@TableField(fill = FieldFill.INSERT_UPDATE)` | 插入和更新时自动填充（updateTime）|
| `@TableField(exist = false)` | 该字段不对应数据库列（聚合字段用）|

---

### 5.6 Swagger 文档注解

| 注解 | 用在哪 | 作用 |
|---|---|---|
| `@Tag(name = "xxx")` | Controller 类 | Swagger 中该控制器的分组名称 |
| `@Operation(summary = "xxx")` | Controller 方法 | Swagger 中该接口的名称 |
| `@Schema(description = "xxx")` | DTO/VO 类和字段 | Swagger 中字段的说明文字 |

Swagger 文档地址：后端启动后访问 `http://localhost:8080/swagger-ui.html`

---

## 第六章 统一响应与异常处理

### 6.1 Result 使用规范

| 方法 | 使用场景 |
|---|---|
| `Result.success(data)` | 成功且有返回数据（查询、登录）|
| `Result.success()` | 成功无数据（增、删、改）|
| `Result.error(ResultCode.XXX)` | 使用枚举错误码（推荐）|
| `Result.error(ResultCode.XXX, "自定义消息")` | 枚举码 + 覆盖默认消息 |

### 6.2 BusinessException 使用规范

| 方法 | 语义 | 状态码 |
|---|---|---|
| `BusinessException.notFound("xxx")` | 资源不存在 | 404 |
| `BusinessException.forbidden("xxx")` | 无权限操作 | 403 |
| `BusinessException.unauthorized()` | 未登录 | 401 |
| `BusinessException.badRequest("xxx")` | 请求参数有误 | 400 |
| `new BusinessException(ResultCode.XXX)` | 使用枚举错误码 | 枚举中定义的 code |

### 6.3 前端收到的响应格式

```json
成功有数据：  { "code": 200, "message": "操作成功", "data": { ... } }
成功无数据：  { "code": 200, "message": "操作成功", "data": null }
分页数据：    { "code": 200, "message": "操作成功", "data": { "records":[...], "total":100, "pages":10, "current":1, "size":10 } }
业务失败：    { "code": 1101, "message": "班级不存在", "data": null }
参数错误：    { "code": 400, "message": "班级名称不能为空", "data": null }
未登录：      { "code": 401, "message": "未登录", "data": null }
```

### 6.4 ResultCode 追加规范

文件位置：`src/main/java/.../common/enums/ResultCode.java`

```
已有（用户模块 10xx）：
  1001 USERNAME_EXISTS     1002 LOGIN_FAILED     1003 ACCOUNT_DISABLED
  1004 USER_NOT_FOUND      1005 TOKEN_INVALID    1006 PASSWORD_NOT_MATCH

待追加：
  11xx 班级模块：CLASS_NOT_FOUND(1101)  INVITE_CODE_INVALID(1102)  ALREADY_JOINED(1103)
  12xx 题库模块：BANK_NOT_FOUND(1201)   QUESTION_NOT_FOUND(1202)
  13xx 考试模块：EXAM_NOT_FOUND(1301)   EXAM_NOT_STARTED(1302)  EXAM_ENDED(1303)  EXAM_SUBMITTED(1304)
  14xx 练习错题：PRACTICE_BANK_EMPTY(1401)
```


