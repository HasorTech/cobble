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
