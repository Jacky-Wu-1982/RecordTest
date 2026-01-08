# 快记 - 产品需求文档 (PRD)

> 版本：V1.0 MVP | 更新日期：2026-01-07

---

## 一、核心目标 (Mission)

**一键导入，智能总结，让每份文档都有价值**

---

## 二、用户画像 (Persona)

| 属性 | 描述 |
|------|------|
| **目标用户** | 职场人士、学生、培训从业者 |
| **核心痛点** | 文档/会议记录太长，手动整理要点耗时费力 |
| **使用场景** | 会议纪要整理、培训资料总结、长文档提炼 |
| **期望价值** | 导入即得结构化要点，节省80%整理时间 |

---

## 三、版本规划

### V1: 最小可行产品 (MVP) - 文件总结

| 功能 | 描述 |
|------|------|
| **文件选择** | 从本地文件夹选择文件，支持 TXT / Word / PDF 格式 |
| **文件解析** | 读取并提取文件中的文本内容 |
| **智能总结** | 调用 OpenAI GPT，生成要点列表式总结 |
| **结果展示** | 查看原文内容 + AI 总结结果 |
| **历史记录** | 按时间倒序展示所有总结记录 |
| **本地存储** | 总结记录保存在本地数据库 |
| **删除功能** | 支持删除单条记录 |
| **设置页面** | 配置 OpenAI API Key |

### V2: 录音识别版本

| 功能 | 描述 |
|------|------|
| 录音功能 | 开始/暂停/继续/停止录音，后台录音支持 |
| ASR识别 | 百度语音SDK，录音后转文字 |
| 录音总结 | 识别文字 → OpenAI 总结 |

### V3 及以后

| 版本 | 功能 |
|------|------|
| V3 | 实时语音识别、多场景模板、编辑总结 |
| V4 | 云端同步、分享导出、多语言支持 |

---

## 四、关键业务逻辑 (Business Rules)

```
1. 文件选择：点击导入 → 打开系统文件选择器 → 筛选 TXT/Word/PDF
2. 文件解析：根据文件后缀调用对应解析器 → 提取纯文本内容
3. 总结流程：解析完成 → 文本发送给 OpenAI → 返回要点总结 → 本地保存
4. 长文本处理：文本超过 token 限制时，分段总结后再合并
5. 错误处理：
   - 文件解析失败 → 提示"文件格式不支持或已损坏"
   - API Key 未配置 → 引导去设置页面配置
   - 网络失败 → 提示"网络异常，请重试"
   - API 调用失败 → 保留解析文本，允许重新总结
```

---

## 五、数据契约 (Data Contract)

```java
// 核心数据模型
@Entity(tableName = "summary_records")
public class SummaryRecord {
    @PrimaryKey(autoGenerate = true)
    private long id;              // 主键

    private String title;         // 标题（默认：文件名）
    private String sourceType;    // 来源类型：FILE_TXT / FILE_WORD / FILE_PDF
    private String filePath;      // 源文件路径（可选保留）
    private String originalText;  // 原文内容
    private String summary;       // AI 总结结果
    private String status;        // 状态：PARSING / SUMMARIZING / COMPLETED / FAILED
    private long createdAt;       // 创建时间戳
}

// 状态枚举
public enum RecordStatus {
    PARSING,      // 解析中
    SUMMARIZING,  // 总结中
    COMPLETED,    // 已完成
    FAILED        // 失败
}
```

---

## 六、MVP 原型设计（方案A：底部导航式）

### 6.1 首页 - 记录列表

```
┌─────────────────────────────┐
│ ≡  快记                 ⚙️  │  ← 顶部栏：菜单 + 标题 + 设置
├─────────────────────────────┤
│                             │
│  ┌─────────────────────┐    │
│  │ 📄 产品需求文档.pdf    │    │
│  │ 今天 14:32 · 已完成   │    │  ← 记录卡片
│  │ AI总结：本文档主要包... │    │
│  └─────────────────────┘    │
│                             │
│  ┌─────────────────────┐    │
│  │ 📄 会议纪要.docx       │    │
│  │ 昨天 09:15 · 已完成   │    │
│  │ AI总结：会议讨论了三... │    │
│  └─────────────────────┘    │
│                             │
│  ┌─────────────────────┐    │
│  │ 📄 培训笔记.txt        │    │
│  │ 3天前 · 已完成        │    │
│  │ AI总结：培训涵盖以下... │    │
│  └─────────────────────┘    │
│                             │
├─────────────────────────────┤
│   📋        ➕        👤    │  ← 底部导航
│  记录      新建      我的   │
└─────────────────────────────┘
```

### 6.2 新建页 - 文件导入

```
┌─────────────────────────────┐
│ ←  导入文件                  │
├─────────────────────────────┤
│                             │
│                             │
│      ╭─────────────────╮    │
│      │                 │    │
│      │   📁            │    │
│      │                 │    │
│      │  点击选择文件    │    │
│      │                 │    │
│      ╰─────────────────╯    │
│                             │
│      支持格式：             │
│      • TXT 文本文件         │
│      • Word 文档 (.docx)   │
│      • PDF 文档            │
│                             │
│                             │
├─────────────────────────────┤
│   📋        ➕        👤    │
│  记录      新建      我的   │
└─────────────────────────────┘
```

### 6.3 详情页 - 总结结果

```
┌─────────────────────────────┐
│ ←  产品需求文档.pdf     🗑️  │
├─────────────────────────────┤
│ ┌─ AI 总结 ─────────────┐   │
│ │                       │   │
│ │ • 核心功能包括用户管理  │   │
│ │ • 技术架构采用微服务    │   │
│ │ • 预计开发周期3个月     │   │
│ │ • 重点关注性能优化      │   │
│ │                       │   │
│ └───────────────────────┘   │
│                             │
│ ┌─ 原文内容 ────────────┐   │
│ │                       │   │
│ │ 一、项目背景          │   │
│ │ 本项目旨在构建一个...  │   │
│ │ ...                   │   │
│ │                       │   │
│ └───────────────────────┘   │
└─────────────────────────────┘
```

### 6.4 设置页

```
┌─────────────────────────────┐
│ ←  设置                     │
├─────────────────────────────┤
│                             │
│  API 配置                   │
│  ┌─────────────────────┐    │
│  │ OpenAI API Key      │    │
│  │ sk-xxxx...xxxx  ✓   │    │
│  └─────────────────────┘    │
│                             │
│  关于                       │
│  ┌─────────────────────┐    │
│  │ 版本 V1.0.0         │    │
│  └─────────────────────┘    │
│                             │
└─────────────────────────────┘
```

---

## 七、架构设计蓝图

### 7.1 技术选型

| 类别 | 选型 | 说明 |
|------|------|------|
| 平台 | Android 原生 | Java 语言 |
| 最低版本 | Android 5.0 (API 21) | 覆盖 95%+ 设备 |
| UI框架 | Material Design 3 | 现代化组件库 |
| 本地数据库 | Room (SQLite) | 官方推荐ORM |
| 网络请求 | Retrofit + OkHttp | 业界标准 |
| TXT解析 | Java IO | 原生支持 |
| Word解析 | Apache POI | 成熟稳定 |
| PDF解析 | iText / PdfBox-Android | 开源方案 |
| LLM API | OpenAI Chat Completions | GPT-3.5/4 |
| 异步处理 | ExecutorService / Handler | 原生线程管理 |

### 7.2 核心流程图

```mermaid
sequenceDiagram
    participant U as 用户
    participant A as App
    participant P as 文件解析器
    participant O as OpenAI API
    participant D as 本地数据库

    U->>A: 点击"新建"
    A->>A: 打开文件选择器
    U->>A: 选择文件
    A->>D: 创建记录 (status=PARSING)
    A->>P: 解析文件
    P-->>A: 返回文本内容
    A->>D: 更新原文 (status=SUMMARIZING)
    A->>O: 发送文本请求总结
    O-->>A: 返回AI总结
    A->>D: 保存总结 (status=COMPLETED)
    A->>U: 跳转详情页展示结果
```

### 7.3 项目结构

```
com.kuaiji.app/
├── KuaijiApplication.java          # Application入口
│
├── data/                           # 数据层
│   ├── local/
│   │   ├── AppDatabase.java        # Room数据库
│   │   ├── SummaryRecordDao.java   # 数据访问对象
│   │   └── entity/
│   │       └── SummaryRecord.java  # 数据实体
│   └── remote/
│       ├── OpenAiApi.java          # API接口定义
│       ├── OpenAiService.java      # API调用封装
│       └── dto/
│           ├── ChatRequest.java    # 请求体
│           └── ChatResponse.java   # 响应体
│
├── parser/                         # 文件解析器
│   ├── FileParser.java             # 解析器接口
│   ├── TxtParser.java              # TXT解析
│   ├── WordParser.java             # Word解析
│   └── PdfParser.java              # PDF解析
│
├── repository/                     # 数据仓库
│   └── SummaryRepository.java      # 统一数据操作
│
├── ui/                             # 界面层
│   ├── main/
│   │   └── MainActivity.java       # 主界面+底部导航
│   ├── records/
│   │   ├── RecordsFragment.java    # 记录列表
│   │   └── RecordsAdapter.java     # 列表适配器
│   ├── create/
│   │   └── CreateFragment.java     # 新建/导入
│   ├── detail/
│   │   └── DetailActivity.java     # 详情页
│   ├── profile/
│   │   └── ProfileFragment.java    # 我的页面
│   └── settings/
│       └── SettingsActivity.java   # 设置页
│
└── util/                           # 工具类
    ├── FileUtils.java              # 文件工具
    ├── PreferenceManager.java      # 偏好存储(API Key等)
    └── Constants.java              # 常量定义
```

### 7.4 组件交互图

```mermaid
flowchart TB
    subgraph UI["UI Layer"]
        MA[MainActivity]
        RF[RecordsFragment]
        CF[CreateFragment]
        DA[DetailActivity]
    end

    subgraph Repository["Repository Layer"]
        SR[SummaryRepository]
    end

    subgraph Data["Data Layer"]
        DB[(Room Database)]
        API[OpenAI API]
    end

    subgraph Parser["Parser Layer"]
        FP{FileParser}
        TP[TxtParser]
        WP[WordParser]
        PP[PdfParser]
    end

    MA --> RF
    MA --> CF
    RF --> DA

    CF --> FP
    FP --> TP
    FP --> WP
    FP --> PP

    CF --> SR
    RF --> SR
    DA --> SR

    SR --> DB
    SR --> API
```

### 7.5 技术风险与应对

| 风险 | 影响 | 应对措施 |
|------|------|----------|
| **PDF解析兼容性** | 部分PDF可能解析失败 | 使用多个解析库fallback，提示用户尝试其他格式 |
| **长文本超Token限制** | OpenAI单次请求有限制 | 实现分段策略，先切分再合并总结 |
| **网络不稳定** | API调用失败 | 保存中间状态，支持断点重试 |
| **APK体积过大** | PDF/Word库较大 | 使用ProGuard混淆，按需引入模块 |
| **API Key安全** | 泄露风险 | 本地加密存储，后续考虑代理服务 |

### 7.6 关键依赖

```groovy
dependencies {
    // Android 基础
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'com.google.android.material:material:1.11.0'

    // Room 数据库
    implementation 'androidx.room:room-runtime:2.6.1'
    annotationProcessor 'androidx.room:room-compiler:2.6.1'

    // 网络请求
    implementation 'com.squareup.retrofit2:retrofit:2.9.0'
    implementation 'com.squareup.retrofit2:converter-gson:2.9.0'
    implementation 'com.squareup.okhttp3:okhttp:4.12.0'

    // 文件解析
    implementation 'org.apache.poi:poi-ooxml:5.2.5'        // Word
    implementation 'com.itextpdf:itext7-core:7.2.5'        // PDF
}
```

---

## 八、实施步骤

### Phase 1: 项目搭建
1. 创建 Android 项目，配置 Gradle 依赖
2. 搭建项目目录结构
3. 配置 Material Design 主题

### Phase 2: 数据层开发
4. 实现 Room 数据库和 DAO
5. 实现 OpenAI API 接口封装
6. 实现 SummaryRepository

### Phase 3: 文件解析开发
7. 实现 TXT 解析器
8. 实现 Word 解析器
9. 实现 PDF 解析器

### Phase 4: UI 开发
10. 实现 MainActivity + 底部导航
11. 实现记录列表页 RecordsFragment
12. 实现新建页 CreateFragment + 文件选择
13. 实现详情页 DetailActivity
14. 实现设置页 SettingsActivity

### Phase 5: 业务流程串联
15. 串联文件选择 → 解析 → 总结 → 保存流程
16. 实现错误处理和状态管理
17. 实现长文本分段处理

### Phase 6: 测试与优化
18. 功能测试
19. 兼容性测试
20. 性能优化

---

## 九、确认清单

- [x] 产品路线图确认
- [x] MVP 功能范围确认
- [x] UI 设计方案确认（方案A：底部导航式）
- [x] 技术选型确认
- [x] 架构设计确认

---

**文档状态：已锁定，等待开发指令**
