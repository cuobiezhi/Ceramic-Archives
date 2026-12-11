# Impeccable 项目级集成

Codex 技能版本 4.13.8，固定到 [上游提交 8693e5f](https://github.com/pbakaus/impeccable/tree/8693e5f8046858886ab24a99ab1051b2ef0797ae)。与 Taste Skill 并存，不改变 Android 应用或 APK。

从仓库根目录初始化并检查技能：

```sh
git submodule update --init vendor/impeccable
git submodule status vendor/impeccable
```

确认 `.agents/skills/impeccable/SKILL.md` 可读；Windows 若将链接检出为文本文件，请在支持 Git 符号链接的环境中检出项目。重新打开项目，在 Codex 中输入「用 $impeccable 审查底栏布局」。此集成不启用上游 hooks；如需运行第三方工具，先审查其行为。撤销集成可回退本次集成提交。
