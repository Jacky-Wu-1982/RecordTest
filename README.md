# 快记 - 智能文档总结 APP

> 一键导入，智能总结，让每份文档都有价值

## 功能特性

- 📄 **文件导入** - 支持 TXT、Word (.docx)、PDF 格式
- 🤖 **AI 总结** - 调用 OpenAI GPT 生成要点式总结
- 📝 **历史记录** - 本地保存所有总结记录
- 🎨 **极简设计** - Material Design 3 风格界面

## 技术栈

| 类别 | 技术 |
|------|------|
| 平台 | Android 原生 (Java) |
| 最低版本 | Android 5.0 (API 21) |
| UI 框架 | Material Design 3 |
| 数据库 | Room (SQLite) |
| 网络 | Retrofit + OkHttp |
| 文件解析 | Apache POI (Word) / PDFBox (PDF) |
| LLM | OpenAI Chat Completions API |

## 项目结构

```
com.kuaiji.app/
├── KuaijiApplication.java      # Application 入口
├── data/                       # 数据层
│   ├── local/                  # 本地数据库
│   └── remote/                 # 远程 API
├── parser/                     # 文件解析器
├── repository/                 # 数据仓库
├── ui/                         # 界面层
│   ├── main/                   # 主界面
│   ├── records/                # 记录列表
│   ├── create/                 # 新建/导入
│   ├── detail/                 # 详情页
│   ├── profile/                # 我的
│   └── settings/               # 设置
└── util/                       # 工具类
```

## 快速开始

### 1. 环境要求

- Android Studio Arctic Fox (2020.3.1) 或更高版本
- JDK 8 或更高版本
- Android SDK 34

### 2. 配置 API Key

首次使用需要配置 OpenAI API Key：

1. 打开 APP
2. 点击右上角设置图标
3. 输入你的 OpenAI API Key
4. 点击保存

### 3. 构建运行

```bash
# 克隆项目
git clone <repository-url>

# 进入项目目录
cd RecordTest

# 使用 Gradle 构建
./gradlew assembleDebug

# 或在 Android Studio 中打开项目直接运行
```

## 使用说明

1. **导入文件** - 点击底部"新建"，选择本地文件
2. **等待处理** - 系统自动解析文件并生成 AI 总结
3. **查看结果** - 在记录列表中点击查看详情
4. **管理记录** - 可在详情页删除不需要的记录

## 注意事项

- 需要网络连接才能调用 OpenAI API
- 较长的文档可能需要等待较长时间
- API 调用会产生费用，请关注 OpenAI 账户余额
- 所有数据存储在本地，卸载 APP 会丢失数据

## 后续规划

- [x] V1: 文件导入 + AI 总结
- [ ] V2: 录音功能 + 百度 ASR 语音识别
- [ ] V3: 实时语音识别 + 多场景模板
- [ ] V4: 云端同步 + 分享导出

## License

MIT License
