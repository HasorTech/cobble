# Cobble 文档

[在线文档](https://www.hasor.net/cobble/) · [中文源码](docs/cn/docusaurus-plugin-content-docs/current/) · [英文源码](docs/en/docusaurus-plugin-content-docs/current/)

## 本地预览与构建

使用 Node.js 20+，在本目录执行 `npm ci` 安装依赖。默认地址为 [http://localhost:5306/](http://localhost:5306/)。

| 模式 | 本地预览 | 构建中英文站点 | 发布配置 |
| --- | --- | --- | --- |
| 独立站 | `npm run start:alone` | `npm run build:alone` | `sites.cobble` |
| 门户子站 | `npm run start:portal` | `npm run build:portal` | `sites.portal` |

英文预览用 `npm run start:alone -- --locale en`。门户联调时分别启动相关站点。

## 内容维护

- 中英文指南和版本记录分别放在各语言的 `guides/` 和 `releases/`，保持相同的目录结构。
- 在 [package.json](package.json) 中维护 `version` 和 `lastReleaseTime`，正文用 `@project.lastReleaseVer@` 和 `@project.lastReleaseTime@` 引用。版本变更时同步更新 `package-lock.json` 并重启预览，历史版本号保持固定。

## 发布到 OSS 并刷新 CDN

需要 Python 3、venv 和 pip。参照 [配置示例](oss-config.sample.json) 在 `~/.hasor-docs-deploy.json` 中填写 AccessKey、OSS 目标和 CDN 地址。已有配置时只合并所需条目，保留其他站点。

可用 `HASOR_DOCS_DEPLOY_CONFIG` 指定其他配置文件。请勿提交密钥，建议执行 `chmod 600 ~/.hasor-docs-deploy.json`。

选择一条命令预演发布。多个门户子站需依次执行。

```sh
./deploy.sh --mode portal --dry-run
./deploy.sh --mode alone --dry-run
```

确认目标后去掉 `--dry-run` 即可发布。脚本在 `~/.cache/hasor/website/cobble/` 创建或复用 Python 虚拟环境，构建站点、上传文件并提交 CDN 刷新。`--dry-run` 和 `--help` 跳过虚拟环境准备。

上传覆盖同名文件，保留远端旧文件。更多选项见 `./deploy.sh --help`。

## 指南验收

维护 [三级目录](sidebars.js) 时，同时更新英文分类翻译 `docs/en/docusaurus-plugin-content-docs/current.json`。每篇指南的中英文文件名和英文锚点保持一致，目录标签使用短任务名，标题补上主要 API。按类名查找工具的入口在 `guides/tool-finder.md`。

在本目录执行以下检查。示例验证需要 Python 3.10+、JDK 17 和本地 Maven 仓库中的 Cobble 依赖。设置 `MAVEN_REPO_LOCAL` 可指定其他仓库目录。正式版取自 package.json，开发版示例用 `@project.developmentVer@` 引用工程的 gradle.properties。开发版依赖的本地安装步骤见对应示例。

```bash
python3 scripts/verify-guides.py
npm run build:portal
node scripts/verify-guide-site.mjs
```

第一项从中文和英文 Markdown 中提取 Java 代码，按模块依赖编译，在临时目录中分别启动 JVM 并比对输出。最后一项检查构建结果中的侧栏层级、标题、摘要、关键词、语言链接、规范地址、结构化数据、站点地图和静态知识索引。独立站可改用 `npm run build:alone`，自定义构建目录可作为最后一项的参数。
