# 快记 - 产品需求文档 (PRD)

> 版本：V3.0 | 更新日期：2026-01-09

---

## 版本更新记录

### V3.0 - 录音总结功能 (2026-01-09)

#### 功能概述

| 功能 | 描述 |
|------|------|
| **录音转文字** | 调用硅基流动 SenseVoiceSmall 模型，将 WAV 音频转为文字 |
| **录音总结** | 调用 DeepSeek 模型对转录文字生成 AI 总结 |
| **录音完成弹窗** | 录音结束后询问用户是否生成总结 |
| **列表总结入口** | 录音列表新增"总结"按钮，可随时生成总结 |
| **重新生成** | 已有总结的录音支持重新生成 |
| **详情展示** | 新增录音详情页，展示转录原文和 AI 总结 |

#### 业务规则

```
1. 录音完成弹窗：录音停止后弹出对话框，用户可选择"总结"或"稍后"
2. 列表总结按钮：
   - 无总结时显示"总结"，点击跳转详情页并开始处理
   - 已有总结时显示"查看总结"，点击直接查看
   - 处理中显示"处理中..."，按钮禁用
3. 处理流程：语音转文字 → 文字总结 → 保存结果
4. 重新生成：已有总结时可点击"重新生成"按钮
5. 错误处理：失败时显示错误信息和"重试"按钮
```

---

### V3.0 原型设计

#### 1. 录音完成弹窗 (RecordingActivity)

```
┌─────────────────────────────────────────┐
│                                         │
│            生成总结？                    │
│                                         │
│   是否对这段录音进行转录和总结？         │
│                                         │
│                                         │
│      ┌─────────┐    ┌─────────┐        │
│      │  稍后   │    │  总结   │        │
│      └─────────┘    └─────────┘        │
│                                         │
└─────────────────────────────────────────┘
```

#### 2. 录音列表项 - 新增"总结"按钮

```
┌─────────────────────────────────────────────────────────────┐
│  🎤  录音_20260109_143052                                   │
│      5分32秒 · 1.2MB · 2026/01/09 14:30                     │
│                                                             │
│  ▶️  ════════════════════════════════════  0:00/5:32        │
│                                                             │
│                                    [总结]  [删除]           │
└─────────────────────────────────────────────────────────────┘

按钮状态变化：
┌────────────────────────────────────────────────────────────┐
│ 状态         │ 按钮显示      │ 颜色   │ 可点击 │           │
├──────────────┼───────────────┼────────┼────────┤           │
│ 无总结       │ [总结]        │ 蓝色   │ 是     │           │
│ 已有总结     │ [查看总结]    │ 蓝色   │ 是     │           │
│ 转录中       │ [处理中...]   │ 灰色   │ 否     │           │
│ 总结中       │ [处理中...]   │ 灰色   │ 否     │           │
└────────────────────────────────────────────────────────────┘
```

#### 3. 录音详情页 (AudioDetailActivity) - 新页面

```
┌─────────────────────────────────────────────────────────────┐
│  ←  录音_20260109_143052                              🗑️   │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  ▶️  播放录音                        5分32秒        │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  🤖 AI 总结                         [重新生成]      │   │
│  │  ─────────────────────────────────────────────────  │   │
│  │                                                     │   │
│  │  • 会议讨论了Q4季度销售目标                         │   │
│  │  • 决定增加线上营销预算20%                          │   │
│  │  • 下周五前提交详细方案                             │   │
│  │  • 指定张经理负责跟进                               │   │
│  │                                                     │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  📝 转录原文                                        │   │
│  │  ─────────────────────────────────────────────────  │   │
│  │                                                     │   │
│  │  大家好，今天我们开会主要讨论一下第四季度的         │   │
│  │  销售目标。根据前三个季度的数据来看，我们需要      │   │
│  │  在线上营销方面加大投入，初步计划是增加20%的       │   │
│  │  预算。这个方案需要张经理在下周五之前整理好        │   │
│  │  详细的执行计划...                                  │   │
│  │                                                     │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

#### 4. 处理中状态

```
┌─────────────────────────────────────────────────────────────┐
│  ←  录音_20260109_143052                              🗑️   │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  ▶️  播放录音                        5分32秒        │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  🤖 AI 总结                                         │   │
│  │  ─────────────────────────────────────────────────  │   │
│  │                                                     │   │
│  │              ⏳ 正在转录音频...                     │   │
│  │                                                     │   │
│  │         (转录完成后显示 "正在生成总结...")          │   │
│  │                                                     │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  📝 转录原文                                        │   │
│  │  ─────────────────────────────────────────────────  │   │
│  │                                                     │   │
│  │  暂无转录内容                                       │   │
│  │                                                     │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

#### 5. 失败/重试状态

```
┌─────────────────────────────────────────────────────────────┐
│  ←  录音_20260109_143052                              🗑️   │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  🤖 AI 总结                            [重试]       │   │
│  │  ─────────────────────────────────────────────────  │   │
│  │                                                     │   │
│  │  ❌ 处理失败: 网络请求超时                          │   │
│  │                                                     │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

---

### V3.0 技术架构

#### 1. 整体流程图

```
┌─────────────────────────────────────────────────────────────────────────┐
│                            用户操作入口                                  │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│   入口1: 录音结束                      入口2: 录音列表                   │
│         │                                    │                          │
│         ▼                                    ▼                          │
│   ┌───────────────┐                   ┌───────────────┐                │
│   │ 弹窗询问是否  │                   │ 点击"总结"   │                │
│   │ 生成总结      │                   │ 或"查看总结" │                │
│   └───────┬───────┘                   └───────┬───────┘                │
│           │                                   │                         │
│           ▼                                   ▼                         │
│   ┌───────────────────────────────────────────────────┐                │
│   │              打开 AudioDetailActivity              │                │
│   │        (携带 recordId 和 start_summarize 标志)     │                │
│   └───────────────────────┬───────────────────────────┘                │
│                           │                                             │
│                           ▼                                             │
│   ┌───────────────────────────────────────────────────┐                │
│   │                 判断是否需要处理                   │                │
│   └───────────────────────┬───────────────────────────┘                │
│                           │                                             │
│         ┌─────────────────┼─────────────────┐                          │
│         ▼                 ▼                 ▼                          │
│   ┌───────────┐    ┌───────────┐    ┌───────────┐                     │
│   │ 无总结    │    │ 已有总结  │    │ 处理中    │                     │
│   │ 开始处理  │    │ 直接展示  │    │ 显示状态  │                     │
│   └─────┬─────┘    └───────────┘    └───────────┘                     │
│         │                                                               │
│         ▼                                                               │
│   ┌─────────────────────────────────────────────────┐                  │
│   │            Step 1: 语音转文字 (TranscriptionService)               │
│   │  POST https://api.siliconflow.cn/v1/audio/transcriptions           │
│   │  - file: WAV音频文件 (multipart/form-data)                         │
│   │  - model: FunAudioLLM/SenseVoiceSmall                              │
│   └─────────────────────┬───────────────────────────┘                  │
│                         │                                               │
│                         ▼                                               │
│   ┌─────────────────────────────────────────────────┐                  │
│   │            Step 2: 文字总结 (OpenAiService)                        │
│   │  POST https://api.siliconflow.cn/v1/chat/completions               │
│   │  - model: deepseek-ai/DeepSeek-V3.2-Exp                            │
│   │  - messages: 总结提示词 + 转录文字                                 │
│   └─────────────────────┬───────────────────────────┘                  │
│                         │                                               │
│                         ▼                                               │
│   ┌─────────────────────────────────────────────────┐                  │
│   │    保存到数据库 AudioRecord (transcript + summary)                 │
│   │    更新UI展示结果                                                  │
│   └─────────────────────────────────────────────────┘                  │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
```

#### 2. 数据模型扩展

```java
@Entity(tableName = "audio_records")
public class AudioRecord {
    // 现有字段
    @PrimaryKey(autoGenerate = true)
    private long id;
    private String title;           // 标题
    private String filePath;        // WAV 文件路径
    private long duration;          // 时长 (毫秒)
    private long fileSize;          // 文件大小 (字节)
    private String status;          // RECORDING / ENCODING / COMPLETED / FAILED
    private long createdAt;         // 创建时间
    private long updatedAt;         // 更新时间

    // V3.0 新增字段
    private String transcript;      // 转录文字（原文）
    private String summary;         // AI 总结
    private String summaryStatus;   // TRANSCRIBING / SUMMARIZING / SUMMARY_COMPLETED / SUMMARY_FAILED
    private String errorMessage;    // 错误信息
}
```

#### 3. 新增 API 接口

```java
// TranscriptionApi.java - 语音转文字 API
@Multipart
@POST("v1/audio/transcriptions")
Call<TranscriptionResponse> transcribe(
    @Header("Authorization") String authorization,
    @Part MultipartBody.Part file,
    @Part("model") RequestBody model
);

// API 调用参数
- URL: https://api.siliconflow.cn/v1/audio/transcriptions
- Authorization: Bearer sk-eohqurigzurxresmeybdsgrhgzphebnnbocgwqckhbazgbnl
- Content-Type: multipart/form-data
- file: WAV 音频文件
- model: FunAudioLLM/SenseVoiceSmall
```

#### 4. 新增常量

```java
// Constants.java 新增
public static final String TRANSCRIPTION_MODEL = "FunAudioLLM/SenseVoiceSmall";
public static final String STATUS_TRANSCRIBING = "TRANSCRIBING";
public static final String STATUS_SUMMARY_COMPLETED = "SUMMARY_COMPLETED";
public static final String STATUS_SUMMARY_FAILED = "SUMMARY_FAILED";
public static final String EXTRA_AUDIO_ID = "audio_id";
```

#### 5. 项目结构变更

```
com.kuaiji.app/
├── data/
│   ├── local/
│   │   ├── entity/
│   │   │   └── AudioRecord.java          [修改] 新增 transcript, summary 等字段
│   │   ├── AudioRecordDao.java           [修改] 新增更新方法
│   │   └── AppDatabase.java              [修改] version 2 → 3
│   └── remote/
│       ├── TranscriptionApi.java         [新增] 语音转文字 API 接口
│       ├── TranscriptionService.java     [新增] 语音转文字服务封装
│       └── dto/
│           └── TranscriptionResponse.java [新增] 转录响应 DTO
│
├── repository/
│   └── AudioRepository.java              [修改] 新增 transcribeAndSummarize 等方法
│
├── ui/
│   ├── recording/
│   │   └── RecordingActivity.java        [修改] 录音完成后弹窗
│   ├── audio/
│   │   ├── AudioListFragment.java        [修改] 处理总结按钮点击
│   │   └── AudioAdapter.java             [修改] 新增总结按钮
│   └── detail/
│       └── AudioDetailActivity.java      [新增] 录音详情页
│
├── util/
│   └── Constants.java                    [修改] 新增常量
│
└── res/
    ├── layout/
    │   ├── item_audio_record.xml         [修改] 新增总结按钮
    │   └── activity_audio_detail.xml     [新增] 录音详情页布局
    └── values/
        └── strings.xml                   [修改] 新增字符串资源
```

#### 6. 不受影响的模块

| 模块 | 说明 |
|------|------|
| SummaryRecord | 文件总结实体，不做任何修改 |
| SummaryRepository | 文件总结仓库，不做任何修改 |
| CreateFragment | 文件导入功能，不做任何修改 |
| DetailActivity | 文件总结详情页，不做任何修改 |
| 文件解析器 | TxtParser/WordParser/PdfParser，不做任何修改 |
| OpenAiService | 只复用，不修改 |
| OpenAiApi | 不做任何修改 |
| RecordingService | 录音服务，不做任何修改 |
| AudioRecorder | 录音核心类，不做任何修改 |
| WaveformView | 波形视图，不做任何修改 |

---

### V2.1 - AI 后台切换 (2026-01-09)

#### 功能变更概述

| 变更项 | 变更前 | 变更后 |
|--------|--------|--------|
| **AI 服务商** | yunwu.ai (第三方代理) | 硅基流动 SiliconFlow |
| **AI 模型** | Claude Opus | DeepSeek-V3.2-Exp |
| **API Key 管理** | 用户手动输入配置 | 内置硬编码，无需配置 |
| **Max Tokens** | 2000 | 4096 |

#### 用户体验变化

```
变更前：
  - 首次使用需进入设置页配置 API Key
  - 导入文件时检查 API Key 是否已配置
  - 设置页显示 API 配置卡片

变更后：
  - 开箱即用，无需任何配置
  - 直接导入文件即可使用
  - 设置页仅保留"关于"信息
```

#### 技术架构变更

| 组件 | 变更说明 |
|------|----------|
| `Constants.java` | API 地址改为 `api.siliconflow.cn`，模型改为 `deepseek-ai/DeepSeek-V3.2-Exp`，新增硬编码 API Key |
| `OpenAiService.java` | 移除构造函数 apiKey 参数，直接使用 Constants 中的硬编码 Key |
| `SummaryRepository.java` | 移除 PreferenceManager 依赖，移除 API Key 验证逻辑 |
| `CreateFragment.java` | 移除导入前的 API Key 检查 |
| `SettingsActivity.java` | 移除 API Key 输入相关逻辑 |
| `activity_settings.xml` | 移除 API 配置卡片 UI |

#### API 兼容性说明

硅基流动 API 完全兼容 OpenAI Chat Completions 格式：
- **端点**: `POST /v1/chat/completions` (相同)
- **认证**: `Authorization: Bearer {API_KEY}` (相同)
- **请求体**: model, messages, max_tokens, temperature (兼容)
- **响应体**: choices[].message.content (兼容)

无需修改的文件：`OpenAiApi.java`, `ChatRequest.java`, `ChatResponse.java`

---

### V2.0 - 录音功能 (2026-01-08)

#### 新增功能概述

| 功能 | 描述 |
|------|------|
| **麦克风录音** | 支持手机麦克风实时录音，规格：16bit/16kHz/单声道 |
| **录音格式** | 保存为 WAV 格式（无损音频，兼容性好） |
| **时长限制** | 最长录音 10 分钟，剩余 1 分钟时提醒 |
| **波形显示** | 录音时实时显示音频波形动画 |
| **暂停/继续** | 支持录音过程中暂停和继续 |
| **录音列表** | 独立 Tab 展示所有录音记录 |
| **内嵌播放器** | 列表项内直接播放，显示进度条 |
| **删除功能** | 支持删除录音（同时删除文件和数据库记录） |

#### 业务规则

```
1. 录音入口：新建页面新增"开始录音"按钮
2. 权限请求：首次录音需申请 RECORD_AUDIO 权限
3. 前台服务：录音期间启动前台服务，防止被系统中断
4. 10分钟限制：达到上限自动停止并保存
5. 文件存储：保存到应用私有目录 /files/recordings/
6. 文件命名：录音_YYYYMMDD_HHmmss.wav
7. 列表展示：记录页新增 Tab 切换"文档总结"和"录音记录"
```

---

### V2.0 原型设计

#### 1. 新建页 - 双入口布局

```
┌─────────────────────────────────────────────┐
│                    新建                      │
├─────────────────────────────────────────────┤
│                                             │
│                                             │
│    ┌─────────────┐    ┌─────────────┐      │
│    │             │    │             │      │
│    │   📁        │    │   🎤        │      │
│    │             │    │  (红色)     │      │
│    │ 点击选择文件 │    │  开始录音   │      │
│    │             │    │             │      │
│    └─────────────┘    └─────────────┘      │
│                                             │
│    支持格式:                                 │
│    📄 TXT 纯文本文件                         │
│    📘 Word 文档 (.docx)                     │
│    📕 PDF 文档                              │
│    🎵 WAV 录音文件                          │
│                                             │
├─────────────────────────────────────────────┤
│    📋          ➕           👤              │
│   记录        新建         我的             │
└─────────────────────────────────────────────┘
```

#### 2. 录音界面 - RecordingActivity

```
录音进行中:
┌─────────────────────────────────────────────┐
│  ←               录音中...                   │
├─────────────────────────────────────────────┤
│                                             │
│                                             │
│                                             │
│      ╭─────────────────────────────╮        │
│      │                             │        │
│      │  ~~|~|~~|~~~|~|~|~~~|~~|~   │        │  ← 实时波形
│      │                             │        │
│      ╰─────────────────────────────╯        │
│                                             │
│                  03:45                      │  ← 当前时长
│                                             │
│         [======>-------------]              │  ← 10分钟进度
│         0:00              10:00             │
│                                             │
│                                             │
│         ┌────────┐    ┌────────┐           │
│         │   ||   │    │   ■    │           │
│         │  暂停  │    │  停止  │           │
│         └────────┘    └────────┘           │
│                                             │
└─────────────────────────────────────────────┘

暂停状态:
┌─────────────────────────────────────────────┐
│  ←               已暂停                      │
├─────────────────────────────────────────────┤
│                                             │
│      ╭─────────────────────────────╮        │
│      │  ~~~~~~~~~~~~~~~~~~~~~~~~   │        │  ← 波形静止
│      ╰─────────────────────────────╯        │
│                                             │
│                  03:45                      │
│                                             │
│         [======>-------------]              │
│                                             │
│         ┌────────┐    ┌────────┐           │
│         │   ▶    │    │   ■    │           │
│         │  继续  │    │  停止  │           │
│         └────────┘    └────────┘           │
│                                             │
└─────────────────────────────────────────────┘

编码保存中:
┌─────────────────────────────────────────────┐
│  ←               保存中...                   │
├─────────────────────────────────────────────┤
│                                             │
│                                             │
│                                             │
│                  ⟳                          │  ← 加载动画
│                                             │
│              正在保存录音...                  │
│                                             │
│                                             │
└─────────────────────────────────────────────┘
```

#### 3. 记录页 - Tab 分类展示

```
┌─────────────────────────────────────────────┐
│                    记录                      │
├─────────────────────────────────────────────┤
│  ┌──────────────┐ ┌──────────────┐         │
│  │   文档总结   │ │   录音记录   │          │  ← TabLayout
│  └──────────────┘ └──────────────┘         │
├─────────────────────────────────────────────┤
│                                             │
│  ┌─────────────────────────────────────┐   │
│  │ 📄 会议记录.txt                      │   │
│  │    2分钟前 · 已完成                  │   │
│  │    本次会议主要讨论了三个议题...      │   │
│  └─────────────────────────────────────┘   │
│                                             │
│  ┌─────────────────────────────────────┐   │
│  │ 📕 项目计划.pdf                      │   │
│  │    1小时前 · 已完成                  │   │
│  │    项目将分为四个阶段进行...          │   │
│  └─────────────────────────────────────┘   │
│                                             │
├─────────────────────────────────────────────┤
│    📋          ➕           👤              │
│   记录        新建         我的             │
└─────────────────────────────────────────────┘

切换到"录音记录" Tab:
┌─────────────────────────────────────────────┐
│                    记录                      │
├─────────────────────────────────────────────┤
│  ┌──────────────┐ ┌──────────────┐         │
│  │   文档总结   │ │  ★录音记录   │          │  ← 当前选中
│  └──────────────┘ └──────────────┘         │
├─────────────────────────────────────────────┤
│                                             │
│  ┌─────────────────────────────────────┐   │
│  │ 🎤 录音_20260108_143052              │   │
│  │    5分32秒 · 1.2MB · 今天 14:30      │   │
│  │  ┌─────────────────────────────┐    │   │
│  │  │ [▶] ────○──────── 0:00/5:32 │    │   │  ← 内嵌播放器
│  │  └─────────────────────────────┘    │   │
│  │                          [🗑️ 删除]  │   │
│  └─────────────────────────────────────┘   │
│                                             │
│  ┌─────────────────────────────────────┐   │
│  │ 🎤 录音_20260108_102315              │   │
│  │    3分15秒 · 0.8MB · 今天 10:23      │   │
│  │  ┌─────────────────────────────┐    │   │
│  │  │ [▶] ──────────── 0:00/3:15  │    │   │
│  │  └─────────────────────────────┘    │   │
│  │                          [🗑️ 删除]  │   │
│  └─────────────────────────────────────┘   │
│                                             │
├─────────────────────────────────────────────┤
│    📋          ➕           👤              │
│   记录        新建         我的             │
└─────────────────────────────────────────────┘

播放中状态:
┌─────────────────────────────────────┐
│ 🎤 录音_20260108_143052              │
│    5分32秒 · 1.2MB · 今天 14:30      │
│  ┌─────────────────────────────┐    │
│  │ [||] ───────○──── 2:45/5:32 │    │  ← 暂停按钮 + 进度
│  └─────────────────────────────┘    │
│                          [🗑️ 删除]  │
└─────────────────────────────────────┘
```

#### 4. 删除确认对话框

```
         ╭──────────────────────────────╮
         │                              │
         │         确认删除？            │
         │                              │
         │   删除后录音文件将无法恢复     │
         │                              │
         │   ┌────────┐  ┌────────┐    │
         │   │  取消  │  │  删除  │    │
         │   └────────┘  └────────┘    │
         │                              │
         ╰──────────────────────────────╯
```

---

### V2.0 技术架构

#### 1. 新增技术选型

| 组件 | 技术方案 | 说明 |
|------|----------|------|
| 录音 API | Android AudioRecord | 精确控制采样参数 (16kHz/16bit/Mono) |
| 音频格式 | WAV (PCM + Header) | 无需第三方编码库，Android 原生支持播放 |
| 后台录音 | Foreground Service | 防止系统中断录音进程 |
| 音频播放 | MediaPlayer | 原生支持 WAV 格式 |
| 波形显示 | 自定义 View | 实时绘制音频振幅 |
| Tab 切换 | TabLayout + ViewPager2 | Material Design 标准组件 |

#### 2. 新增数据模型

```java
@Entity(tableName = "audio_records")
public class AudioRecord {
    @PrimaryKey(autoGenerate = true)
    private long id;

    private String title;           // 标题: 录音_YYYYMMDD_HHmmss
    private String filePath;        // WAV 文件路径
    private long duration;          // 时长 (毫秒)
    private long fileSize;          // 文件大小 (字节)
    private String status;          // RECORDING / ENCODING / COMPLETED / FAILED
    private long createdAt;         // 创建时间
    private long updatedAt;         // 更新时间
}
```

#### 3. 新增常量配置

```java
// 录音规格
public static final int AUDIO_SAMPLE_RATE = 16000;      // 16kHz 采样率
public static final int AUDIO_BIT_DEPTH = 16;           // 16bit 位深
public static final int AUDIO_CHANNELS = 1;             // 单声道
public static final long MAX_RECORD_DURATION = 10 * 60 * 1000;  // 10分钟

// 录音状态
public static final String STATUS_RECORDING = "RECORDING";
public static final String STATUS_ENCODING = "ENCODING";

// 通知渠道
public static final String CHANNEL_RECORDING = "recording_channel";
public static final int NOTIFICATION_RECORDING = 1001;
```

#### 4. 新增权限

```xml
<!-- 录音权限 -->
<uses-permission android:name="android.permission.RECORD_AUDIO" />

<!-- 前台服务权限 -->
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_MICROPHONE" />

<!-- Android 13+ 通知权限 -->
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
```

#### 5. 新增项目结构

```
com.kuaiji.app/
├── data/local/
│   ├── entity/
│   │   └── AudioRecord.java          [新增] 录音实体类
│   └── AudioRecordDao.java           [新增] 录音 DAO
│
├── repository/
│   └── AudioRepository.java          [新增] 录音数据仓库
│
├── service/
│   └── RecordingService.java         [新增] 前台录音服务
│
├── audio/
│   ├── AudioRecorder.java            [新增] 录音核心类 (AudioRecord API)
│   ├── Mp3Encoder.java               [新增] WAV 编码器 (写入 WAV 头 + PCM)
│   └── AudioPlayer.java              [新增] 音频播放器 (MediaPlayer 封装)
│
├── ui/
│   ├── recording/
│   │   ├── RecordingActivity.java    [新增] 录音界面
│   │   └── WaveformView.java         [新增] 波形自定义 View
│   ├── audio/
│   │   ├── AudioListFragment.java    [新增] 录音列表 Fragment
│   │   └── AudioAdapter.java         [新增] 录音列表适配器
│   ├── records/
│   │   ├── RecordsFragment.java      [修改] 添加 Tab 切换逻辑
│   │   └── SummaryListFragment.java  [新增] 文档总结列表 Fragment
│   └── create/
│       └── CreateFragment.java       [修改] 添加录音入口按钮
```

#### 6. WAV 文件格式说明

```
WAV 文件结构 (44字节头 + PCM数据):
┌────────────────────────────────────┐
│ RIFF Chunk (12 bytes)              │
│  - ChunkID: "RIFF"                 │
│  - ChunkSize: 36 + PCM数据长度      │
│  - Format: "WAVE"                  │
├────────────────────────────────────┤
│ fmt Sub-chunk (24 bytes)           │
│  - Subchunk1ID: "fmt "             │
│  - Subchunk1Size: 16               │
│  - AudioFormat: 1 (PCM)            │
│  - NumChannels: 1 (单声道)          │
│  - SampleRate: 16000               │
│  - ByteRate: 32000                 │
│  - BlockAlign: 2                   │
│  - BitsPerSample: 16               │
├────────────────────────────────────┤
│ data Sub-chunk (8 bytes + data)    │
│  - Subchunk2ID: "data"             │
│  - Subchunk2Size: PCM数据长度       │
│  - Data: PCM 音频数据               │
└────────────────────────────────────┘
```

#### 7. 核心流程图

```
用户点击"开始录音"
        │
        ▼
┌───────────────────┐
│ 检查 RECORD_AUDIO │
│     权限          │
└───────────────────┘
        │ 已授权
        ▼
┌───────────────────┐
│ 启动 Recording    │
│    Activity       │
└───────────────────┘
        │
        ▼
┌───────────────────┐
│ 绑定 Recording    │
│    Service        │
└───────────────────┘
        │
        ▼
┌───────────────────┐     振幅数据      ┌───────────────────┐
│   AudioRecord     │ ───────────────▶ │   WaveformView    │
│  (16kHz/16bit)    │                  │   (波形显示)       │
└───────────────────┘                  └───────────────────┘
        │
        │ PCM 数据
        ▼
┌───────────────────┐
│ ByteArrayOutput   │
│   (缓存 PCM)      │
└───────────────────┘
        │
        │ 用户点击停止 / 达到10分钟
        ▼
┌───────────────────┐
│  WAV Encoder      │
│ (44字节头 + PCM)  │
└───────────────────┘
        │
        ▼
┌───────────────────┐
│ 保存 .wav 文件    │
│ 到 /files/recordings/
└───────────────────┘
        │
        ▼
┌───────────────────┐
│ 插入 AudioRecord  │
│   到 Room 数据库  │
└───────────────────┘
        │
        ▼
┌───────────────────┐
│ 跳转到录音列表    │
└───────────────────┘
```

---

### V1.0 - MVP 基础版本 (2026-01-07)

首次发布，包含文档导入和 AI 总结功能。详见下方原有文档内容。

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
