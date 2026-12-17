# Cobble 文档站

文档站使用 Docusaurus，开发环境需要 Node.js 20 或更高版本。[中文原文](docs/cn/docusaurus-plugin-content-docs/current/)和[英文译文](docs/en/docusaurus-plugin-content-docs/current/)使用相同的目录结构。

## 本地预览

在 `cobble-doc/` 目录下首次运行 `npm install` 安装依赖，然后选择预览方式。

| 用途 | 命令 |
| --- | --- |
| 中文预览 | `npm run start:alone` |
| 英文预览 | `npm run start:alone -- --locale en` |
| 与本地其他站点联调 | `npm run start:portal` |

默认访问地址为 [http://localhost:5306/](http://localhost:5306/)。联调时需分别启动相关站点。

## 构建

运行 `npm run build:alone` 构建独立站点，中文和英文页面分别输出到 `build/cn/` 和 `build/en/`。
