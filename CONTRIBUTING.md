# 贡献指南 · Contributing

感谢你对幻声AI（PhantomVoice）的兴趣。本文说明如何构建、测试和提交改动。
Thanks for your interest in PhantomVoice. This guide covers building, testing, and submitting changes.

## 环境要求 · Requirements

- JDK 21
- Gradle 9.x
- Android SDK 37.2，并在 `local.properties` 中设置 `sdk.dir`
- 运行设备：Android 14+，`arm64-v8a`；非 Root 需要 Shizuku，Root 需要 KernelSU

## 构建与测试 · Build & Test

```bash
# 单元测试 + Lint + Release 构建
gradle :app:testDebugUnitTest :app:lintRelease :app:assembleRelease

# 没有 release keystore 时构建 Debug 包
gradle :app:assembleDebug
```

提交前请至少跑通 `:app:testDebugUnitTest`。涉及音频桥、翻译管线或悬浮球的改动，请在 PR 描述中注明实测设备、Android 版本和后端模式（Shizuku / KernelSU）。

Please make sure `:app:testDebugUnitTest` passes before submitting. For changes touching the audio bridge, translation pipelines, or the floating orb, note your test device, Android version, and backend mode (Shizuku / KernelSU) in the PR description.

## 提交流程 · Pull Requests

1. Fork 本仓库，从 `main` 切出功能分支。
2. 一个 PR 只做一件事；修复 bug 时请附上复现步骤，新增功能请先开 Issue 讨论。
3. 不要提交 API Key、keystore、`local.properties` 或任何个人配置。
4. 文档改动请同步中英文版本（`README.md` / `README_EN.md`、`ARCHITECTURE.md` / `ARCHITECTURE_EN.md`）。

1. Fork the repo and branch off `main`.
2. Keep each PR focused; include reproduction steps for bug fixes, and open an Issue first for new features.
3. Never commit API keys, keystores, `local.properties`, or personal configuration.
4. Keep Chinese and English docs in sync (`README.md` / `README_EN.md`, `ARCHITECTURE.md` / `ARCHITECTURE_EN.md`).

## 报告问题 · Reporting Issues

请附上：设备型号、Android 版本、ROM、后端模式（Shizuku / KernelSU）、目标应用，以及复现步骤。涉及通话采音的问题，如有诊断页的 `silenced` 状态也请一并提供。

Please include: device model, Android version, ROM, backend mode (Shizuku / KernelSU), target app, and reproduction steps. For call-capture issues, include the `silenced` state from diagnostics if available.

## 协议 · License

提交的代码即按 [GPL-3.0](./LICENSE) 授权。
By contributing, you agree that your contributions are licensed under [GPL-3.0](./LICENSE).
