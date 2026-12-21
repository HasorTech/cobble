# Cobble 文档

## 构建

使用 Node.js 22.13 或更高版本，在本目录执行 `npm ci` 安装依赖。使用 JDK 17 或更高版本。文档构建会自动从本地 Java 源码提取 API，写入本目录的 `build/java-api/api.json`。纯文档预览可设置 `HASOR_JAVA_API=off`。

| 目标 | 构建中英文站点 | 发布配置 |
| --- | --- | --- |
| 门户子站 | `npm run build:portal` | `sites.portal` |
| 独立站 | `npm run build:alone` | `sites.cobble` |

构建产物位于 `build/`。

## 发布

准备 Python 3、venv 和 pip。参照[配置示例](oss-config.sample.json)在 `~/.hasor-docs-deploy.json` 中配置 AccessKey、OSS 目标和 CDN 地址。可用 `HASOR_DOCS_DEPLOY_CONFIG` 指定其他配置文件。请勿提交密钥。

选择目标预演，检查构建结果和上传清单。

```sh
./deploy.sh --mode portal --dry-run
./deploy.sh --mode alone --dry-run
```

确认目标后，去掉所选命令的 `--dry-run` 再执行。脚本会重新构建、上传到 OSS 并刷新 CDN。上传覆盖同名文件，保留远端旧文件。多个站点发布到同一门户时请依次执行。
