---
name: hasor-doc-maintenance
description: 维护 Hasor 系列双语文档、同步英文翻译、核验构建后的页面和 API 索引，编译运行 Java 示例并区分源码引用与实际调用。适用于各产品 Docusaurus 站点和 www 博客。
---

# 双语文档维护

从仓库根目录开始。先看 Git 状态、站点 README 和本次涉及的源文件，保留并行翻译工作。只修改任务涉及的内容。所有临时文件和报告放在临时目录，结束时清理。

## 选择站点

先执行 `skill="$PWD/.agents/skills/hasor-doc-maintenance/scripts"`，再进入文档目录。

| 仓库 | 站点目录 |
| --- | --- |
| cobble | cobble-doc |
| dbvisitor | dbvisitor-doc |
| hasor | document |
| meteor | meteor-doc |
| neta | neta-doc |
| nhttp | nhttp-doc |
| dataql | document/dataql 和 document/dataway 分别检查 |
| www | 仓库根目录，按博客项目和文件名配对 |

1. 执行 `node "$skill/check.mjs"` 对照 docs/cn 和 docs/en。检查缺页、英文锚点和 Java 代码块数量。逐项复核 REVIEW。数量一致仍需核对变更段落、参数、边界行为、输出、标题、摘要、关键词和 UI 翻译。保留有意展示的国际化样本。
2. 对照源码和构建索引确认类名、方法和重载。按最终发布状态撰写文档，沿用项目的正式版本变量。即使尚未发布，也不要改 projectVars.js、伪造版本号或给正文添加临时安装说明。未发布的实现可用本地构建验证，记录实际依赖，不能声称该制品已上线。文档和示例保持无版本，Java API 依据索引区分版本。
3. 按站点 README 构建到独立目录，避免覆盖其他会话的产物。运行 `node "$skill/check.mjs" "$out"`，out 指向含 cn 和 en 的单站构建根目录。核对页面元数据、两种语言的索引路由、各版本方法签名集合。源文件和索引数量不同时排查草稿、排除规则和过期产物。Neta 的 docusaurus.config.js 排除了部分历史发布目录，按本地配置核对差额，保留源文件的双语检查。检查实际变更页面的链接、示例和中英文切换。
4. 有 www 工作区时，再用其 scripts/check-seo.mjs 和 scripts/check-knowledge.mjs 检查构建目录。门户聚合和统一 MCP 需要配齐产品产物。不要部署或上传知识库。

## 跨项目推荐

仅在当前章节确实依赖目标模块、示例直接使用该项目或博客需要链接所属项目文档时，在中英文源文件的 front matter 内添加 `related`。没有声明就不显示推荐。不要在组件中添加项目映射、关键词规则或默认推荐。

```yaml
related:
  - project: cobble
    path: /docs/guides/type-conversion
    title: 类型转换
```

`project` 使用 `hasor-tech/projects.json` 的项目 ID。`path` 从目标站的 `/docs/` 开始，可追加目标正文已有的英文锚点，保留实际 URL 的末尾斜杠。不写域名、语言或项目路径前缀。两种语言使用相同的项目、路径、锚点和顺序，分别翻译 `title`，例如英文用 `Type conversion`。博客把该字段放在 `updated` 之前，不改发布日期和更新时间。

安装站点依赖后运行本技能的 `check.mjs` 校验源文件，再传入构建目录核对 HTML 和 `knowledge/documents.json` 的 `related`。单站检查无法证明其他站点的页面存在。先构建八个产品站，再按 www 的 README 用 `PORTAL_SEARCH_ARTIFACTS` 汇总本地构建，检查同语言目标页面和正文锚点。运行 `node www/scripts/check-content.mjs` 时传入全部九个构建目录。移动页面或修改锚点时，同时修正引用它的中英文源文件。

## 发布记录

站点 README 只保留构建和发布步骤。正式版和日期取站点 `package.json`，正文用 `@project.lastReleaseVer@` 和 `@project.lastReleaseTime@`，历史版本号保持固定。

- 两种语言的 `releases/latest.md` 或 `latest.mdx` 固定为 `sidebar_position: 0`。升级指南、开发版入口等独立页面保留原顺序。
- 每个版本目录独立编号。按主、次、补丁版本的数值从旧到新排列，首篇为 `999`，后续依次为 `998`、`997`。跳过的版本不占位。新增最新版取本组最小值减一，无需改动旧记录。
- `N.x/_category_.json` 的 `position` 为 `999 - N`。按次版本分组的站点沿用现有编号，新组取上一组减一。英文可继承中文分类配置，单独配置时排序值必须一致。
- 运行 `node "$skill/check.mjs"` 核对双语源码，包括构建排除的历史记录。再检查生成侧栏中最新版本在前，中英文顺序一致。

## 示例验证

执行前审阅程序、依赖和外部访问。仅运行可信示例。配置、数据库、网络和成对运行示例按对应工程准备隔离环境。DataQL、Dataway、Neta、nHTTP 的部分示例已有套件，可从 www 执行 `node scripts/verify-examples.mjs "$out"`，按实际通过用例报告。其余片段按教程补足上下文，区分片段和独立程序。

单文件 Java 示例可将源码和预期标准输出提取到临时目录，使用 JDK 17 和 Python 3.10+，传入全限定主类、待观察的库包名和绝对类路径。入口会编译程序、在临时目录执行、比对输出并报告调用。不要把单个示例的观察结果推断为全库覆盖。

```bash
python3 -B "$skill/guide_runner.py" "$source" "$expected" \
  --main "$main" --prefix "$package" --classpath "$classpath"
```

产品站的 `sidebars.js` 只声明自动生成的根目录。新增页面时同步维护两种语言的目录和排序。DataQL 和 Dataway 分站检查，dbVisitor 另查 drivers 和 features。没有导读的分组可用 `_category_.json`，有导读的新分类使用 `index.md`。没有导读的英文分组名在英文插件目录的 `current.json` 中翻译。检查脚本对比中英文页面的侧栏层级、顺序和上下页目标，并报告英文分类中残留的中文。移动页面后核对首页、跨站链接、搜索、llms.txt 和统一 MCP 的引用。

Cobble 的指南由 `guides/` 自动生成。目录名不带数字，分类首页为 `index.md`。维护双语页面时同步核对 `sidebar_position`、`slug` 和相对链接，标签从各自的 `sidebar_label` 读取。保持前两级编号、三级无编号。模块入口的 `sidebar_custom_props.artifact` 决定示例依赖。`guide-tree.mjs` 从文件元数据推导预期导航，移动页面后对比新旧构建的实际 URL、侧栏顺序和锚点。

Cobble 一级页集中介绍模块、依赖和阅读路径。二级导读按能力分组，以类名引导到三级页或小节。同一类可跨组，重载可合并讲解，每个完整签名只在一处方法表登记。开发版依赖集中在模块首页的 `#development`，示例通过首段代码前或对应二级小节内的链接选择开发版。本地依赖仓库可用 `MAVEN_REPO_LOCAL` 指定。

Cobble 另有专用脚本，使用已安装的站点依赖、示例所需本地 JAR 和当前构建索引。只验证示例时运行第一项，覆盖模式会再次执行示例。独立站的知识目录改用 `$out/cn/knowledge`。

```bash
python3 -B "$skill/verify-guides.py"
node "$skill/verify-guide-site.mjs" "$out"
python3 -B "$skill/verify-guides.py" --coverage "$out/cn/cobble/knowledge" --report "$tmp/coverage.csv"
```

分语言汇报页面、示例、运行次数和异常。source 表示源码调用或方法引用，callsite 表示执行到的示例调用点，internal 表示库内调用，entry 表示进入的实现方法。Cobble 声明检查逐签名，运行覆盖按声明类和方法名合并重载。分别说明直接、间接和未覆盖数量，以及未执行的检查和原因。
