# DeepSeek-TUI 项目图文介绍

> 项目地址：[Hmbown/DeepSeek-TUI](https://github.com/Hmbown/DeepSeek-TUI)  
> 一句话定位：一个运行在终端里的 DeepSeek 编程 Agent，面向本地代码阅读、修改、执行、审查和自动化工作流。

![DeepSeek-TUI GitHub 仓库预览](https://opengraph.githubassets.com/1/Hmbown/DeepSeek-TUI)

## 1. 项目概览

DeepSeek-TUI 是一个第三方开源终端工具，它把 DeepSeek 模型封装成类似 Codex CLI、Claude Code、OpenCode 这类“本地 Coding Agent”的交互体验。用户可以在项目目录中启动它，让 Agent 读取代码、修改文件、执行命令、管理 Git、调用 MCP 工具，并通过终端 TUI 进行确认和协作。

根据 GitHub 页面展示的信息，该项目具有以下特点：

| 项目项 | 信息 |
| --- | --- |
| 仓库 | `Hmbown/DeepSeek-TUI` |
| 主要语言 | Rust |
| License | MIT |
| 命令入口 | `deepseek` / `deepseek-tui` |
| 目标模型 | DeepSeek V4 系列，也支持 OpenAI-compatible Provider |
| 运行界面 | Terminal TUI |
| 当前 Homebrew 安装版本 | `0.8.27` |
| GitHub 最新 Release 页面显示 | `v0.8.34`，发布时间为 2026-05-13 |

> 注意：该项目 README 明确说明它不隶属于 DeepSeek Inc.。使用时应按第三方 CLI 工具来评估 API Key、文件读写和 shell 执行权限风险。

## 2. 它解决什么问题

传统命令行工具通常只执行明确命令；DeepSeek-TUI 更像一个可以在本地项目中协作的开发助理。它把“读代码、分析、改文件、跑测试、看结果、再修正”这些步骤串成一个连续会话。

```mermaid
flowchart LR
    A["开发者提出任务"] --> B["DeepSeek-TUI 理解上下文"]
    B --> C["读取项目文件"]
    C --> D["调用 DeepSeek 模型推理"]
    D --> E{"是否需要工具操作？"}
    E -->|是| F["执行文件修改 / Shell / Git / Web / MCP"]
    E -->|否| G["直接给出回答"]
    F --> H["返回工具结果"]
    H --> D
    D --> I["输出最终方案或完成修改"]
```

适合的使用场景包括：

- 阅读陌生代码库并总结结构。
- 实现一个小功能或修复一个 bug。
- 执行测试、构建、格式化并根据结果迭代。
- 在本地项目里做代码审查。
- 用 MCP 扩展额外工具能力。
- 通过 `deepseek serve --http` 做 headless agent 工作流。

## 3. 核心能力

DeepSeek-TUI 的 README 中列出的能力覆盖面比较完整，重点包括：

| 能力 | 说明 |
| --- | --- |
| 终端 TUI | 在键盘驱动的终端界面中操作 Agent |
| 文件操作 | 读取、编辑、补丁修改本地 workspace |
| Shell 执行 | 在批准后运行本地命令 |
| Git 管理 | 查看、提交或处理 Git 上下文 |
| Web 搜索/浏览 | 支持联网查询信息 |
| MCP | 可连接 Model Context Protocol 服务器 |
| 子 Agent | 支持并发后台任务 |
| 会话恢复 | 保存和恢复长任务上下文 |
| LSP 诊断 | 编辑后获取语言服务器诊断 |
| 权限模式 | Plan / Agent / YOLO 三种工作方式 |
| 成本统计 | 显示 token、缓存命中和成本估算 |

```mermaid
mindmap
  root((DeepSeek-TUI))
    交互
      Terminal TUI
      会话恢复
      多语言 UI
    模型
      DeepSeek V4
      Auto Mode
      Reasoning Streaming
      OpenAI-compatible Provider
    工具
      文件读写
      Shell
      Git
      Web
      MCP
    工程能力
      LSP 诊断
      Skills
      子 Agent
      HTTP/SSE Runtime API
```

## 4. 架构理解

从项目 README 和架构文档看，它大致分为四层：

```mermaid
flowchart TB
    subgraph UI["用户入口层"]
        CLI["deepseek 命令"]
        TUI["deepseek-tui 终端界面"]
        HTTP["HTTP/SSE Runtime API"]
    end

    subgraph Engine["Agent 引擎层"]
        Session["会话状态"]
        Turn["Turn 管理"]
        Planner["模型推理与工具编排"]
        Queue["后台任务队列"]
    end

    subgraph Tools["工具扩展层"]
        FileOps["文件读写 / Apply Patch"]
        Shell["Shell 执行"]
        Git["Git 操作"]
        Web["Web 浏览"]
        MCP["MCP 工具"]
        LSP["LSP 诊断"]
    end

    subgraph Model["模型 Provider 层"]
        DS["DeepSeek API"]
        OpenAICompat["OpenAI-compatible Endpoint"]
        Local["SGLang / vLLM / 其他兼容服务"]
    end

    CLI --> TUI
    CLI --> HTTP
    TUI --> Engine
    HTTP --> Engine
    Engine --> Tools
    Engine --> Model
```

这个结构说明它不是简单的“聊天壳子”，而是把终端界面、Agent loop、工具注册、会话持久化、LSP 诊断和 Provider 抽象都放进了一个完整工程里。

## 5. 三种工作模式

DeepSeek-TUI 提供不同权限级别，适合从安全探索到自动执行的不同场景。

```mermaid
flowchart LR
    Plan["Plan 模式<br/>只读探索"] --> Agent["Agent 模式<br/>交互批准"]
    Agent --> YOLO["YOLO 模式<br/>自动批准"]

    Plan -.适合.-> P1["阅读代码 / 制定方案"]
    Agent -.适合.-> A1["常规开发 / 修改文件 / 跑命令"]
    YOLO -.适合.-> Y1["临时目录 / 可信任务 / 快速批处理"]
```

建议使用方式：

| 模式 | 风险 | 建议场景 |
| --- | --- | --- |
| Plan | 低 | 先看项目、问方案、做审查 |
| Agent | 中 | 日常开发，关键操作前需要确认 |
| YOLO | 高 | 只建议在测试目录或可回滚环境使用 |

## 6. 安装与启动

本机已通过 Homebrew 安装：

```bash
brew tap Hmbown/deepseek-tui
brew install deepseek-tui
```

验证命令：

```bash
deepseek --version
deepseek-tui --version
```

当前验证结果：

```text
deepseek 0.8.27 (aaccaee6fddb)
```

启动方式：

```bash
deepseek
```

或使用自动模式：

```bash
deepseek --model auto
```

第一次使用时需要配置 DeepSeek API Key：

```bash
deepseek auth set --provider deepseek
deepseek auth status
```

## 7. Auto Mode 是什么

Auto Mode 会在每轮任务前做一次路由判断，然后选择合适的模型和 thinking 级别。简单任务可以走更轻量的模型配置，复杂任务则切到更高推理强度。

```mermaid
sequenceDiagram
    participant U as 用户
    participant T as DeepSeek-TUI
    participant R as 路由判断
    participant M as DeepSeek 模型
    participant Tool as 本地工具

    U->>T: 输入任务
    T->>R: 判断任务复杂度
    R-->>T: 选择模型与 thinking 级别
    T->>M: 发送真实任务
    M-->>T: 返回推理与工具调用
    T->>Tool: 执行批准后的工具操作
    Tool-->>T: 返回结果
    T->>M: 继续推理
    M-->>U: 输出最终结果
```

## 8. 与 Codex CLI / Claude Code 的关系

DeepSeek-TUI 的产品形态和现有 Coding Agent 工具相近，但它的重点是 DeepSeek 模型生态。

| 对比项 | DeepSeek-TUI | Codex CLI / Claude Code 类工具 |
| --- | --- | --- |
| 主要模型方向 | DeepSeek V4 | 各自平台模型 |
| 交互方式 | 终端 TUI | 终端 / 编辑器 / App |
| 本地代码操作 | 支持 | 支持 |
| MCP | 支持 | 视具体工具而定 |
| 权限模式 | Plan / Agent / YOLO | 通常也有审批或沙箱机制 |
| 适合人群 | 想用 DeepSeek 跑本地 Agent 的开发者 | 已在对应模型生态中的开发者 |

## 9. 使用建议

首次使用建议按这个顺序来：

```mermaid
flowchart TD
    A["新建临时测试目录"] --> B["运行 deepseek --model auto"]
    B --> C["配置 API Key"]
    C --> D["让它阅读一个小项目"]
    D --> E["尝试 Plan 模式分析"]
    E --> F["切到 Agent 模式做小修改"]
    F --> G["观察文件变更和命令审批"]
    G --> H["确认可控后再进入真实项目"]
```

不要一开始就在重要仓库里开启 YOLO。更稳妥的路线是先在临时目录体验文件读写、命令执行、Git diff 和恢复机制。

## 10. 风险与注意事项

DeepSeek-TUI 这类工具的价值来自“能操作本地环境”，风险也来自同一点。

| 风险点 | 建议 |
| --- | --- |
| API Key 保存 | 使用官方推荐的 auth 命令，不要把 key 写进项目文件 |
| 文件修改 | 先看 diff，再提交 |
| Shell 执行 | 谨慎批准删除、覆盖、迁移类命令 |
| YOLO 模式 | 只在临时目录或充分可回滚环境使用 |
| 第三方项目 | 不把它当 DeepSeek 官方工具处理 |
| Homebrew 版本滞后 | 如需最新版，可对比 GitHub Release 手动安装 |

## 11. 总结

DeepSeek-TUI 是一个完成度较高的 DeepSeek 终端 Coding Agent。它的价值不只是“在终端里聊天”，而是把模型、文件系统、shell、Git、MCP、LSP、子 Agent 和会话恢复整合成一个可持续工作的本地开发代理。

如果你的目标是测试 DeepSeek 在真实代码库中的开发能力，这个项目值得试用；如果你的目标是生产环境高权限自动化，则应先建立清晰的权限边界、备份策略和审查流程。

## 参考链接

- [GitHub 仓库：Hmbown/DeepSeek-TUI](https://github.com/Hmbown/DeepSeek-TUI)
- [项目架构文档](https://github.com/Hmbown/DeepSeek-TUI/blob/main/docs/ARCHITECTURE.md)
- [Release 页面](https://github.com/Hmbown/DeepSeek-TUI/releases)
- [DeepSeek API 平台](https://platform.deepseek.com/)
