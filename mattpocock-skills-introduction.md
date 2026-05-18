# mattpocock/skills 图文介绍

> 资料来源：[`mattpocock/skills`](https://github.com/mattpocock/skills)，整理时间：2026-05-14。

![Skills for Real Engineers](https://opengraph.githubassets.com/skills-intro/mattpocock/skills)

## 一句话概览

`mattpocock/skills` 是 Matt Pocock 公开的 agent skills 集合，定位是 **Skills for Real Engineers**。它不是把软件开发流程完全交给一个“大框架”，而是把真实工程中常见的协作、澄清、测试、诊断、架构治理和交接动作拆成小型、可组合、可改造的技能。

截至 GitHub 页面当前展示信息，这个仓库约有 **78.8k stars**、**6.8k forks**，主分支包含 `skills/`、`docs/adr/`、`scripts/`、`.claude-plugin/`、`CLAUDE.md`、`CONTEXT.md` 等内容。

![skills.sh badge](https://skills.sh/b/mattpocock/skills)

## 它解决的核心问题

README 把 AI 编程 agent 的失败模式归纳得很工程化：不是“模型不够聪明”这么简单，而是需求对齐、项目语言、反馈回路和代码设计共同决定了最终质量。

```mermaid
flowchart LR
    A["真实工程中的 Agent 失败"] --> B["没有真正理解需求"]
    A --> C["项目语言不统一"]
    A --> D["缺少可运行反馈"]
    A --> E["代码设计持续退化"]

    B --> B1["grill-me"]
    B --> B2["grill-with-docs"]
    C --> C1["CONTEXT.md"]
    C --> C2["ADR"]
    D --> D1["tdd"]
    D --> D2["diagnose"]
    E --> E1["zoom-out"]
    E --> E2["improve-codebase-architecture"]
```

### 1. Agent 没做你真正想要的东西

仓库强调：软件开发里最常见的问题是 **misalignment**。人类自己也常常一开始说不清真正想要什么，agent 如果直接开工，很容易实现一个“看起来像对的”错误版本。

对应的技能是：

- `/grill-me`：让 agent 在开始前连续追问，把计划里的分支、边界和隐含假设问清楚。
- `/grill-with-docs`：在追问之外，还把项目术语、上下文和设计决策沉淀到文档里。

```mermaid
sequenceDiagram
    participant User as 用户
    participant Agent as Agent
    participant Docs as 项目文档

    User->>Agent: 我想做一个功能
    Agent->>User: 追问目标、边界、异常路径、验收方式
    User->>Agent: 补充真实业务约束
    Agent->>Docs: 更新 CONTEXT.md / ADR
    Agent->>User: 给出收敛后的执行方案
```

### 2. Agent 太啰嗦，且不懂项目里的“黑话”

仓库把领域语言看作节省 token 和减少误解的核心工具。比如 README 中提到，长句“某个课程小节被放进文件系统之后出了问题”，可以在统一术语后收敛成“materialization cascade 出了问题”。

这背后的原则很简单：**让 agent 和开发团队使用同一套项目语言**。

```mermaid
flowchart TB
    A["团队口头经验"] --> B["CONTEXT.md"]
    C["关键架构决策"] --> D["docs/adr/"]
    B --> E["更短的上下文"]
    D --> E
    E --> F["更稳定的命名"]
    E --> G["更少误解"]
    E --> H["更容易导航代码"]
```

### 3. 代码跑不起来，反馈太慢

仓库主张把 feedback loop 放在核心位置：静态类型、浏览器访问、自动化测试、红绿重构。这里的重点不是“写更多测试”，而是让 agent 每一步都有可验证的反馈。

`/tdd` 用红绿重构控制实现节奏，`/diagnose` 用可复现、最小化、假设、插桩、修复、回归测试的方式处理复杂问题。

```mermaid
stateDiagram-v2
    [*] --> Red: 写失败测试
    Red --> Green: 实现最小修复
    Green --> Refactor: 清理设计
    Refactor --> Verify: 类型检查 / 自动化测试 / 浏览器验证
    Verify --> [*]: 行为稳定
    Verify --> Red: 发现缺口
```

### 4. 快速堆功能后，系统变成一团泥

README 里很明确地指出：AI agent 会加速编码，也会加速软件熵增。`mattpocock/skills` 的一个重要价值是把“关心代码设计”变成重复动作，而不是事后救火。

相关技能包括：

- `/zoom-out`：让 agent 跳出当前文件，解释某段代码在整个系统里的位置。
- `/improve-codebase-architecture`：结合 `CONTEXT.md` 和 ADR 找出架构加深、边界收敛、模块简化的机会。
- `/to-prd`：把对话上下文整理成 PRD，并在生成需求时关注会触碰哪些模块。
- `/to-issues`：把计划拆成可独立执行的垂直切片。

```mermaid
graph TD
    A["需求 / 想法"] --> B["to-prd"]
    B --> C["PRD / GitHub Issue"]
    C --> D["to-issues"]
    D --> E["垂直切片任务"]
    E --> F["tdd 实现"]
    F --> G["diagnose 调试"]
    G --> H["zoom-out 复盘"]
    H --> I["improve-codebase-architecture"]
    I --> B
```

## 技能版图

仓库把技能大致分为三类：工程、生产力和杂项。下面是一个按用途整理的视图。

```mermaid
mindmap
  root((mattpocock/skills))
    Engineering
      diagnose
      grill-with-docs
      triage
      improve-codebase-architecture
      setup-matt-pocock-skills
      tdd
      to-issues
      to-prd
      zoom-out
      prototype
    Productivity
      caveman
      grill-me
      handoff
      write-a-skill
    Misc
      git-guardrails-claude-code
      migrate-to-shoehorn
      scaffold-exercises
      setup-pre-commit
```

| 分类 | 代表技能 | 适合场景 |
| --- | --- | --- |
| Engineering | `diagnose`、`tdd`、`to-prd`、`to-issues` | 开发、调试、拆需求、架构治理 |
| Productivity | `grill-me`、`handoff`、`caveman` | 澄清想法、压缩沟通、交接上下文 |
| Misc | `setup-pre-commit`、`scaffold-exercises` | 工具化和低频辅助任务 |

## 30 秒安装流程

README 给出的快速安装方式是使用 `skills.sh`：

```bash
npx skills@latest add mattpocock/skills
```

安装时选择需要的 skills 和目标 coding agents，并确保选择 `/setup-matt-pocock-skills`。随后在 agent 中运行 `/setup-matt-pocock-skills`，它会询问 issue tracker、triage 标签习惯、文档保存位置等仓库级配置。

```mermaid
flowchart TD
    A["运行 npx skills@latest add mattpocock/skills"] --> B["选择要安装的 skills"]
    B --> C["选择目标 coding agent"]
    C --> D["包含 setup-matt-pocock-skills"]
    D --> E["在 agent 中运行 /setup-matt-pocock-skills"]
    E --> F["配置 issue tracker"]
    E --> G["配置 triage 标签词汇"]
    E --> H["配置文档保存位置"]
    F --> I["开始使用工程 skills"]
    G --> I
    H --> I
```

## 推荐使用方式

这个仓库最适合按“工程闭环”使用，而不是把某个 skill 当成一次性命令。

```mermaid
journey
    title 推荐工程闭环
    section 需求阶段
      grill-with-docs 澄清需求: 5: User, Agent
      to-prd 形成产品说明: 4: Agent
    section 拆解阶段
      to-issues 拆垂直任务: 4: Agent
      triage 判断优先级: 3: User, Agent
    section 实现阶段
      tdd 红绿重构: 5: Agent
      diagnose 定位疑难问题: 4: Agent
    section 治理阶段
      zoom-out 理解系统位置: 4: Agent
      improve-codebase-architecture 改善边界: 4: User, Agent
```

一个实际团队可以这样落地：

1. 新项目先跑 `/setup-matt-pocock-skills`，把 issue、标签、文档目录统一起来。
2. 做功能前优先跑 `/grill-with-docs`，让 agent 问清楚问题，并沉淀领域语言。
3. 需求成型后用 `/to-prd` 和 `/to-issues` 拆出可交付切片。
4. 实现阶段用 `/tdd` 控制反馈节奏。
5. 遇到复杂 bug 时切到 `/diagnose`，避免 agent 反复随机改代码。
6. 每隔一段时间用 `/zoom-out` 和 `/improve-codebase-architecture` 检查系统设计是否在退化。

## 适合谁

`mattpocock/skills` 更适合下面这些使用者：

- 已经在真实代码库里使用 Claude Code、Codex 或其他 coding agent 的工程师。
- 想把 agent 从“写代码工具”升级成“可控工程协作者”的团队。
- 不想采用过重流程框架，但希望把需求澄清、测试、诊断、架构治理做成固定动作的人。
- 愿意修改 skills，让它们适配自己项目语言和工作流的人。

不太适合的情况：

- 只想要一个一次性 prompt 包。
- 不愿意维护 `CONTEXT.md`、ADR 或 issue 工作流。
- 希望 agent 独立接管整个开发流程，而不是保留工程师控制权。

## 总结

`mattpocock/skills` 的价值不在于“某个神奇 prompt”，而在于把成熟工程习惯拆成 agent 可以反复执行的小流程：先澄清，再沉淀语言；先建立反馈，再写代码；先理解系统，再做架构调整。

如果把它当成一个可组合工具箱，它能帮助团队把 AI 编程从“临场发挥”拉回到更稳定、可复盘、可维护的工程节奏里。

## 参考链接

- GitHub 仓库：<https://github.com/mattpocock/skills>
- README 原文：<https://raw.githubusercontent.com/mattpocock/skills/main/README.md>
- skills.sh 页面：<https://skills.sh/mattpocock/skills>
