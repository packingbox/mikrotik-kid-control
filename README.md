# MikroTik Kid Control Android

轻量级安卓客户端，用于替代 MikroTik 官方 App 中的 **Kid Control** 模块：

- 读取现有 Kid Control 成员规则、接入设备名称、IP/MAC 与在线状态
- 一键手动封锁 / 恢复联网
- 查看、编辑并自动启停每周使用计划（`mon`–`sun`）
- **临时放行 XX 分钟**（15 / 30 / 60 / 120 分钟或自定义）：在 RouterOS 端写入一次性 `/system/scheduler` 任务，到期自动恢复封锁并自删任务，关闭手机也不受影响

## 使用 GitHub Actions 编译 APK

1. 将本压缩包解压后的全部文件上传到你的 GitHub 仓库（确保包含隐藏目录 `.github/workflows/build-apk.yml`）。
2. 打开仓库的 **Actions** 页面，工作流会自动触发（也可以手动点击 **Run workflow**）。
3. 编译完成后，进入该次运行详情页，在底部的 **Artifacts** 中下载 `kid-control-debug-apk`。
4. 解压得到 `app-debug.apk`，直接安装到安卓手机即可。

## RouterOS v7 准备工作

在 RouterOS 终端中创建最小权限分组与专用账号（请替换强密码）：

```routeros
/user/group/add name=kidctrl policy=rest-api,read,write,policy
/user/add name=kidctrl group=kidctrl password="YourStrongPasswordHere"
```

同时确保 `www-ssl`（HTTPS）或 `www`（HTTP，仅限内网/VPN）服务已启用。
