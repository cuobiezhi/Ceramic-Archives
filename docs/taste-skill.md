# Taste Skill 项目级集成

- 上游：[Leonxlnx/taste-skill](https://github.com/Leonxlnx/taste-skill)
- 版本：2.5.1（固定提交 `952435f63acece7d2fcb4b4d3c1786c1c43603e0`）
- 许可证：MIT（上游仓库内 LICENSE）
- 项目级入口：`.agents/skills/design-taste-frontend`
- 实际资源：`vendor/taste-skill/skills/taste-skill`

## 初始化

在本仓库的本地克隆或 GitHub Codespaces 终端执行：

```sh
git submodule update --init --depth 1 vendor/taste-skill
```

新克隆也可以使用 `git clone --recurse-submodules`。若浅克隆获取固定提交失败，请去掉 `--depth 1` 重试。

Linux/macOS/Codespaces 验证：

```sh
test -f .agents/skills/design-taste-frontend/SKILL.md
git submodule status
```

Windows：若 Git 将符号链接检出为普通文本文件，可在 PowerShell 中执行以下命令（仅替换工作区中该链接，不要提交复制后的目录）：

```powershell
$p = ".agents/skills/design-taste-frontend"
if (Test-Path $p -PathType Leaf) {
    Remove-Item -LiteralPath $p
    New-Item -ItemType Junction -Path $p -Target (Resolve-Path "vendor/taste-skill/skills/taste-skill")
}
Test-Path "$p/SKILL.md"
```

或者在支持符号链接的 Git 环境重新检出项目。启动新的 Codex 会话，在本仓库工作时明确请求使用 `$design-taste-frontend`。上游脚本需要 Node 22+ 与 Chrome、Edge 或 Chromium；ffmpeg 可选。请先审查第三方脚本，再按任务需要运行。不要在本项目自动触发上游 hooks。

## 范围

此集成不安装全局 Codex 插件、不更改应用功能或界面，也不将 Skill 资源加入 APK。GitHub Actions 编译配置保持不变。上游主要面向网站设计；对于本应用应优先保留离线性、记录效率和移动端可用性。

## 更新

由维护者审查新版本后更新子模块固定提交，并重新验证项目入口。不要自动跟踪上游 main。
