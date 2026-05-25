# 金融智能体工具箱：Anthropic financial-services 如何重塑分析师工作流

> 资料来源：[anthropics/financial-services](https://github.com/anthropics/financial-services)，访问日期：2026-05-17。该仓库页面显示约 24k stars、3.3k forks。本文为项目解读，不构成投资、法律、税务或会计建议。

![Repository preview](https://opengraph.githubassets.com/anthropics-financial-services-intro/anthropics/financial-services)

![GitHub Repo stars](https://img.shields.io/github/stars/anthropics/financial-services?style=social)
![GitHub forks](https://img.shields.io/github/forks/anthropics/financial-services?style=social)
![License](https://img.shields.io/github/license/anthropics/financial-services)

## 一句话概括

`anthropics/financial-services` 是 Anthropic 提供的一套金融服务行业参考模板，覆盖投行、股票研究、私募股权、财富管理、基金行政、财务运营和 KYC 等工作流。它不是一个传统 SaaS 应用，而是一组可安装、可改造、可部署的 Claude agents、skills、slash commands 和 MCP 数据连接器。

项目目标很明确：把金融机构常见的分析师工作产物，如模型、备忘录、研究笔记、对账结果和演示材料，拆成可复用的 Agent 工作流与 Skill 能力包，再让企业按自己的数据源、模板和合规流程进行本地化改造。

## 它解决什么问题

金融团队的很多日常工作并不是单一步骤，而是跨数据、文档、Excel、PPT、研究平台和审批流程的组合任务。例如投行 Pitch Book、财报更新、LBO/DCF 建模、LP statement 审核、月结差异解释、KYC 材料缺口检查等，都需要多个角色与工具配合。

这个仓库把这些工作抽象成三层：

| 层级 | 作用 | 例子 |
| --- | --- | --- |
| Agents | 面向端到端业务流程的工作流代理 | Pitch Agent、Market Researcher、GL Reconciler |
| Skills / Commands | 面向具体金融任务的方法、约定和可触发动作 | `/comps`、`/dcf`、`/earnings`、Excel audit |
| Connectors | 连接外部金融数据源、文档库和研究平台 | Daloopa、Morningstar、FactSet、LSEG、PitchBook |

```mermaid
flowchart LR
    User["金融分析师 / 运营团队"] --> Agent["Claude Agent"]
    Agent --> Skills["Skills<br/>建模、研究、审阅、写作"]
    Agent --> Commands["Slash Commands<br/>/comps /dcf /earnings"]
    Agent --> Connectors["MCP Connectors<br/>市场数据、财务数据、文档系统"]
    Connectors --> Data["外部数据源<br/>FactSet / LSEG / PitchBook / Daloopa 等"]
    Skills --> Output["待人工审阅的产物<br/>Excel 模型、PPT、备忘录、研究笔记"]
    Commands --> Output
    Output --> Human["合格专业人员复核与签署"]
```

## 仓库结构

README 中给出的核心目录如下：

```text
plugins/
  agent-plugins/               # 命名 Agent，每个都是自包含插件
  vertical-plugins/            # 按金融垂直场景拆分的 Skill、Command、MCP 连接器
  partner-built/               # 合作伙伴提供的插件，例如 LSEG、S&P Global
managed-agent-cookbooks/       # Claude Managed Agent 部署模板
claude-for-msft-365-install/   # Microsoft 365 add-in 管理员安装工具
scripts/                       # 校验、部署、同步 skill 等脚本
```

```mermaid
graph TD
    Repo["financial-services repo"]
    Repo --> Plugins["plugins/"]
    Repo --> Cookbooks["managed-agent-cookbooks/"]
    Repo --> M365["claude-for-msft-365-install/"]
    Repo --> Scripts["scripts/"]

    Plugins --> AgentPlugins["agent-plugins/<slug>/"]
    Plugins --> VerticalPlugins["vertical-plugins/<vertical>/"]
    Plugins --> PartnerPlugins["partner-built/"]

    AgentPlugins --> AgentPrompt["agents/<agent>.md"]
    AgentPlugins --> BundledSkills["skills/ bundled copy"]

    VerticalPlugins --> SourceSkills["skills/ source of truth"]
    VerticalPlugins --> SlashCommands["commands/"]
    VerticalPlugins --> MCP[".mcp.json"]

    Cookbooks --> AgentYaml["agent.yaml"]
    Cookbooks --> Subagents["subagents/"]
    Cookbooks --> Steering["steering examples"]
```

## 两种主要使用方式

项目强调“同一份源文件，两种运行方式”：

| 使用路径 | 适合谁 | 运行形态 |
| --- | --- | --- |
| Claude Cowork / Claude Code plugin | 想直接安装 Agent 或垂直技能包的团队 | 从插件市场或本仓库安装 agent/vertical plugin |
| Claude Managed Agents API | 想接入自有工作流引擎、权限系统和数据面的企业 | 使用 `managed-agent-cookbooks/` 部署到 `/v1/agents` |

```mermaid
sequenceDiagram
    participant Analyst as Analyst
    participant Cowork as Claude Cowork / Claude Code
    participant Managed as Managed Agents API
    participant Repo as financial-services repo
    participant Data as MCP Data Providers
    participant Review as Human Review

    Analyst->>Cowork: Install plugin or invoke command
    Cowork->>Repo: Load agent prompt and bundled skills
    Cowork->>Data: Query approved connectors
    Cowork->>Review: Stage draft output

    Analyst->>Managed: Trigger workflow from internal system
    Managed->>Repo: Deploy agent.yaml, skills, subagents
    Managed->>Data: Use enterprise MCP endpoints
    Managed->>Review: Return files for approval
```

## 代表性 Agents

仓库按金融业务职能列出了多个 Agent：

| 业务域 | Agent | 典型产物 |
| --- | --- | --- |
| Coverage & advisory | Pitch Agent | 可比公司、先例交易、LBO 到品牌化 Pitch Deck |
| Coverage & advisory | Meeting Prep Agent | 客户会议前的 briefing pack |
| Research & modeling | Market Researcher | 行业概览、竞争格局、peer comps、idea shortlist |
| Research & modeling | Earnings Reviewer | 财报电话会与 filings 到模型更新和研究笔记 |
| Research & modeling | Model Builder | DCF、LBO、三表、comps，主要在 Excel 中工作 |
| Fund admin & finance ops | Valuation Reviewer | GP package 摄取、估值模板、LP reporting staging |
| Fund admin & finance ops | GL Reconciler | 对账 break 识别、根因追踪、签署路由 |
| Fund admin & finance ops | Month-End Closer | Accrual、roll-forward、variance commentary |
| Operations & onboarding | KYC Screener | 材料解析、规则引擎检查、缺口标记 |

```mermaid
mindmap
  root((Claude for Financial Services))
    Coverage and advisory
      Pitch Agent
      Meeting Prep Agent
    Research and modeling
      Market Researcher
      Earnings Reviewer
      Model Builder
    Fund admin and finance ops
      Valuation Reviewer
      GL Reconciler
      Month-End Closer
      Statement Auditor
    Operations and onboarding
      KYC Screener
```

## Vertical Plugins：按业务线组合能力

如果不需要完整 Agent，也可以只安装垂直插件。README 推荐先从 `financial-analysis` 开始，因为它包含通用建模技能和 MCP 连接器。

| 插件 | 主要能力 |
| --- | --- |
| `financial-analysis` | Comps、DCF、LBO、三表、deck QC、Excel audit，以及 11 个数据连接器 |
| `investment-banking` | CIM、teaser、process letter、buyer list、merger model、deal tracking |
| `equity-research` | Earnings note、initiating coverage、model update、thesis/catalyst tracking |
| `private-equity` | Sourcing、screening、diligence checklist、IC memo、portfolio monitoring |
| `wealth-management` | Client review、financial plan、rebalance、reporting、tax-loss harvesting |
| `fund-admin` | GL recon、break tracing、accrual、roll-forward、NAV tie-out |
| `operations` | KYC document parsing 和 rules-grid evaluation |
| `lseg` / `sp-global` | 合作伙伴数据能力，面向 LSEG 与 S&P Capital IQ 场景 |

## MCP 数据连接器

`financial-analysis` 核心插件集中维护 MCP 连接器。README 与 `.mcp.json` 中列出的 provider 包括：

| Provider | 用途倾向 |
| --- | --- |
| Daloopa | 财务模型与数据抽取 |
| Morningstar | 基金、市场和投资研究数据 |
| S&P Global / Capital IQ | 公司、财务、市场与研究数据 |
| FactSet | 金融数据终端与分析 |
| Moody's | 信用、风险和宏观相关数据 |
| MT Newswires | 新闻流 |
| Aiera | Earnings call、会议和事件内容 |
| LSEG | 市场、宏观、利率、外汇等数据 |
| PitchBook | 私募、交易和公司数据 |
| Chronograph | 私募投资组合数据 |
| Egnyte | 企业文档存储 |

> 注意：这些连接器通常需要对应供应商的订阅、API key 或企业授权。

```mermaid
flowchart TB
    Core["financial-analysis core plugin"]
    Core --> Modeling["建模 Skills<br/>DCF / LBO / 3-statement / comps"]
    Core --> QA["审阅 Skills<br/>Excel audit / deck QC"]
    Core --> Connectors[".mcp.json connectors"]

    Connectors --> Market["市场与公司数据<br/>FactSet / LSEG / S&P Global"]
    Connectors --> PE["私募与交易数据<br/>PitchBook / Chronograph"]
    Connectors --> Research["研究与事件数据<br/>Morningstar / Aiera / MT Newswires"]
    Connectors --> Docs["文档系统<br/>Egnyte"]
```

## 一个典型工作流：Pitch Agent

Pitch Agent 体现了这个仓库的设计思路：它不是只写一页文字，而是把研究、建模、deck 写作拆给不同子任务。Managed Agent cookbook 中的 Pitch Agent 示例还包含 researcher、modeler、deck-writer 等 leaf-worker subagents。

```mermaid
flowchart LR
    Brief["交易或客户 brief"] --> Researcher["Researcher<br/>行业、公司、交易背景"]
    Brief --> Modeler["Modeler<br/>comps / LBO / 估值分析"]
    Researcher --> DeckWriter["Deck Writer<br/>组织叙事与页面结构"]
    Modeler --> DeckWriter
    DeckWriter --> QC["Deck QC<br/>一致性、数字、格式检查"]
    QC --> Draft["Pitch deck draft<br/>等待 banker 审阅"]
```

这种拆法的价值在于：企业可以把高风险步骤放到人工审批点，把数据访问放到受控 MCP 连接器里，把最终产物明确标记为“草稿”而不是自动执行交易或投资建议。

## 安装入口示例

README 给出的 Claude Code 安装路径大致如下：

```bash
claude plugin marketplace add anthropics/financial-services
claude plugin install financial-analysis@claude-for-financial-services
claude plugin install pitch-agent@claude-for-financial-services
claude plugin install gl-reconciler@claude-for-financial-services
claude plugin install market-researcher@claude-for-financial-services
claude plugin install investment-banking@claude-for-financial-services
claude plugin install equity-research@claude-for-financial-services
```

Managed Agent 部署路径则从 API key 和部署脚本开始：

```bash
export ANTHROPIC_API_KEY=sk-ant-...
scripts/deploy-managed-agent.sh gl-reconciler
```

## Microsoft 365 方向

仓库还包含 `claude-for-msft-365-install/`。这部分不是金融 Agent 本身，而是面向 IT 管理员的安装工具，用于在企业自己的 Microsoft 365 环境中配置 Claude add-in。README 提到它会处理 add-in manifest、Azure admin consent，以及通过 Microsoft Graph 写入用户路由配置。

```mermaid
flowchart LR
    Admin["IT Admin"] --> InstallTool["claude-for-msft-365-install"]
    InstallTool --> Manifest["定制 add-in manifest"]
    InstallTool --> Azure["Azure admin consent"]
    InstallTool --> Graph["Microsoft Graph routing config"]
    Graph --> Office["Excel / PowerPoint / Word / Outlook"]
    Office --> Agents["Financial-services agents and skills"]
```

## 合规与边界

这个仓库在 README 中明确强调：这些 agents 只生成供专业人员复核的分析师工作产物，不提供投资、法律、税务或会计建议；不会执行交易、绑定风险、过账到总账、批准 onboarding，也不会替代合规审批。

可以把它理解为“带有金融工作流知识的生产力模板”，而不是“自动投资决策系统”。

```mermaid
flowchart TD
    Allowed["适合使用"]
    Blocked["不应直接交给 Agent 决定"]

    Allowed --> Drafts["草拟模型、备忘录、研究笔记"]
    Allowed --> Reconcile["识别对账差异并解释可能原因"]
    Allowed --> Prep["准备会议材料和审阅清单"]
    Allowed --> QC["检查 deck / Excel / 报告一致性"]

    Blocked --> Advice["正式投资建议"]
    Blocked --> Trade["交易执行"]
    Blocked --> Ledger["直接过账或批准账务"]
    Blocked --> Onboarding["最终批准客户 onboarding"]
    Blocked --> LegalTax["法律、税务、会计意见"]
```

## 适合谁研究

- 金融机构 AI 产品负责人：可以参考它如何把金融业务场景拆成 agent、skill、command 和 connector。
- 投行 / 研究 / PE / 财富管理团队：可以把它作为内部 Agent 工作流蓝本。
- 企业平台工程团队：可以参考 Managed Agent cookbook、MCP connector 和 Microsoft 365 安装路径。
- 合规与风控团队：可以用它的边界声明作为评估 AI 工作流落地风险的起点。

## 总结

`anthropics/financial-services` 的价值不在于提供一个开箱即用的“金融超人”，而在于给出了金融服务行业 Agent 化的一套参考工程骨架：业务工作流用 Agent 承载，专业方法用 Skill 固化，显式动作用 Slash Command 暴露，数据访问用 MCP Connector 管控，最终产物交给人类专家审阅。

对于金融企业来说，它更像一个可 fork、可裁剪、可接入内部系统的行业模板库。真正落地时，重点不只是安装插件，而是把 firm-specific 模板、数据权限、审批流程、术语体系和风险控制嵌进去。
