---
name: hasor-release-notes
description: 编写、修订和核对 Hasor 系列产品的中英文 Release Notes（release node、版本更新、发布记录、更新说明、升级说明）。用于按版本或 Git 标签整理产品变更、统一发布页格式、同步版本日期和验证发布导航。Dataway 与 DataQL 共用一份发布记录。
---

# 版本更新

同一版本只写一篇中文和一篇英文。所有产品使用下列顺序、标题和列表。历史版本用来核对坐标、版本差异和用语，旧页面中的特殊排法不沿用。

## 核对版本

1. 从产品仓库查看 Git 状态，保留已有改动。按[双语文档维护](../hasor-doc-maintenance/SKILL.md#选择站点)定位站点。核对用户指定的版本、日期和上次正式发布标签。没有指定日期时核对目标页和站点配置，仍有冲突再确认。每个产品单独取证。
2. 对照上一版及同类版本的双语页面。可参考 Hasor 5.4.0 的依赖和两级列表、dbVisitor 6.7.0 的看点写法。完整格式参照 2027-01-05 的四份发布记录。
3. 执行 `git log --oneline <tag>..HEAD`、`git diff --stat <tag> HEAD`，再对照具体实现、公开 API、依赖及测试核对用户能观察到的差异。首发按实际能力概括。排除开发中已撤销的接口、无关的本地改动、文档站、测试维护、格式化和发布流程。
4. 判断是否为大版本或有公开 API 变更。核对新增或删除的公开类型、方法、签名、包名及接口契约。次版本也可能改动 API。把判断依据留给复核，正文只写对使用者有用的信息。

## 固定版式

在 `docs/{cn,en}/docusaurus-plugin-content-docs/current/releases/<版本组>/vX.Y.Z.md` 维护以下结构。示意中的占位内容均须替换。

````markdown
---
id: vX.Y.Z
sidebar_position: 999
title: vX.Y.Z (YYYY-MM-DD)
description: "产品 vX.Y.Z (YYYY-MM-DD) 更新记录。最重要的变化。"
keywords: ["产品", "vX.Y.Z", "版本更新", "关键能力"]
---

# vX.Y.Z (YYYY-MM-DD)

```xml
<dependency>
    <groupId>net.hasor</groupId>
    <artifactId>模块名</artifactId>
    <version>X.Y.Z</version>
</dependency>
```

## 主要看点 {#highlights}

1. 这次更新能解决的主要问题。

## 更新内容 {#changes}

- 新增
  - 新能力及其用途。
- 优化
  - 现有行为的变化及相关使用者需要做的调整。
- 修复
  - 修复触发条件下的具体错误。
````

- 标题下直接放一个 Maven XML 代码块，多个依赖连续排列。版本写正式数字。
- 正文只用“主要看点”和“更新内容”两个二级标题。大版本或公开 API 有变化时，先用有序列表概括主要看点。常规优化和修复只写更新内容。
- 更新内容按“新增、优化、修复”依次分组。一级项目用普通文字，子项缩进两个空格。略去没有条目的组，不按产品、模块或主题另起标题。
- 将受影响的用户、不兼容变化和替代方法写进对应条目。已有相关条目时直接补充，合并重复表述。不单列更新说明、影响范围或升级步骤，不把迁移事项集中堆在列表末尾。
- 例如，`Boot` 构造器改为私有时，在同一条写明将 `new Boot()` 替换为 `Boot.create()`。涉及数据迁移时，写清备份、迁移、核对和删列的先后关系，注明哪些操作需要手动完成，链接到具体指南。
- 一条只写一件能独立验证的事。多次提交实现同一能力时去重。不同故障分行。写明实际效果，避免照搬提交动作。API 和配置项加反引号，必要时在相应条目链接到指南。长示例放入指南。
- 英文标题使用 `Highlights` 和 `Changes`，分类依次为 `New Features`、`Improvements`、`Bug Fixes`。英文说明以 `Product vX.Y.Z (YYYY-MM-DD) release notes.` 开头，第三个关键词为 `release notes`。两种语言的锚点、条目顺序、API、版本及链接目标一致。
- 核对当前模块坐标。Cobble 用 `cobble-all`，dbVisitor 用 `dbvisitor`，Hasor 用 `hasor-web`。Dataway 和 DataQL 依次列出 `dataway-embedded`、`dataql-engine`、`dataql-sqlproc`，在具体条目中说明所属产品。

## 导航与验收

1. 同步站点 `package.json` 的 `version` 和 `lastReleaseTime`。按正式版编写，省去待发布、SNAPSHOT、draft、unlisted 和 noindex 标记。保留项目构建版本和 `projectVars.js`。仅编写发布记录时不创建标签、不上传或部署。
2. 两种语言的 `releases/latest.md` 或 `latest.mdx` 保持 `sidebar_position: 0`，使用 `@project.lastReleaseVer@` 与 `@project.lastReleaseTime@`。检查当前链接，把目标固定链接放在历史首位，保留所有旧版本。
3. 每个版本目录从旧到新按实际发行顺序用 999、998、997 递减，跳号不占位。新版本组默认展开。`N.x/_category_.json` 的 `position` 为 999 减主版本号。按次版本分组时新组取上一组减一。英文可继承中文分类，独立配置时排序一致。
4. 从产品站目录运行下列检查。大版本或有公开 API 变更时在末尾加 `--api-change`，检查是否包含主要看点。常规版本省去该选项。脚本检查本次发布页，历史正文不批量重排。

```sh
node ../.agents/skills/hasor-doc-maintenance/scripts/check.mjs --release X.Y.Z YYYY-MM-DD
```

5. 复核中英文含义、适用条件与遗漏，不能只核对条数。按[站点构建步骤](../hasor-doc-maintenance/SKILL.md#选择站点)验证中英文页面、依赖代码块、列表层级、链接、侧栏、语言切换、搜索、Sitemap 和知识索引。报告实际通过项与未验证项。
