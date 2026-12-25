> [!WARNING]
> **项目暂停更新，目前不建议使用本软件。**
>
> 我使用本软件进行校园跑时，已被「运动世界」检测到。平台将我这次的跑步里程判为无效。
>
> 在找到解决方案之前，我不建议大家使用本软件进行校园跑。

<p align="center">
  <img src="./docs/images/牢大.jpg" height="80" alt="Toolbox logo" />
</p>



# 牢大肘击校园跑

一个独立维护的 Android 虚拟定位、路线模拟与 NFC 工具项目，面向 Android 9 及以上版本。

## 定位诊断（v1.2 起）

在「我的 → 设置 → 定位诊断」开启记录，或从路线模拟页右上角菜单进入。出现问题时记下时间，回到诊断页查看事件，关闭前可将统计和最近 100 条事件导出为 TXT。诊断默认关闭，关闭或进程结束后记录清空。诊断报告不包含坐标、轨迹和 AK。

长间隔表示工作线程两次执行相隔超过 1 秒且超过设定间隔的 3 倍。GPS 写入成功只说明系统调用返回成功。卫星数据来自系统回调，暂无数据时无法判断实际信号强弱。

## 安装公开版与配置地图

从 [GitHub Releases](https://github.com/nbjoe/fuckschoolrun_pub/releases) 下载公开版 APK。

**公开版不内置百度地图 AK。必须自行申请并填写 AK，才能使用百度底图、地图绘制和百度定位。**

1. 打开「我的 → AK设置」，分别复制当前安装包的 **SHA‑1** 和**包名**。
2. 在百度地图开放平台创建 **Android SDK** 类型的 AK。将复制的值填入「发布版 SHA1」和「PackageName」，启用 **Android地图SDK** 和 **Android定位SDK**。 [百度官方申请说明](https://lbsyun.baidu.com/docs/guide?title=android-guide%2Fcreate-project%2Fak)
3. 把 AK 填回「AK设置」并保存，然后强行停止应用并重新打开。

地点搜索使用百度地图 SDK 的地点检索服务。需要搜索时，请给 AK 开通「地图SDK地点检索」，输入关键词后按搜索键。也可直接移动地图绘制。路线和 NFC 配置保存在本机。

## 当前能力

- 地图点绘、移动路线录制（含海拔）、本地路线管理与文件导入导出
- 按速度模拟路线，支持回放海拔并设置随机误差，记住上次速度、循环次数和最近路线
- NFC 工具未经测试，默认按不可用处理
- 从「我的」打开 GitHub 项目仓库，查看源码、版本发布和问题反馈

## 操作说明

1. 先在「我的 → AK设置」完成地图配置。
2. 在「绘制路线」中点选地图可创建平面路线。开启「录制移动路线」后，设备能提供海拔时会随坐标保存海拔。
3. 路线模拟默认值为 `15m/s`、循环 `100`，并会自动记住上次配置。
4. 在「开始 → 使用说明」查看录制、导入、速度换算、参数和使用限制。
5. 在「路线模拟 → 模拟设置」可开启海拔随机误差并设置最大误差（米）。这只影响回放。

## 本地配置

默认构建公开版。私用构建使用 `-PschoolRunBuild=private`，可在 Git 忽略的 `local.private.properties` 中填写自己的 AK。

```properties
MAPS_API_KEY=
MAPS_SAFE_CODE=SHA1;io.github.nbjoe.schoolrun
```

当前 APK 包名：

```text
io.github.nbjoe.schoolrun
```

## 构建文档

- [构建说明](./docs/build-guide.md)
- [更新日志](./CHANGELOG.md)

## 免责声明

本项目仅供合法合规的开发、调试、学习与研究用途。

- 请勿将本项目用于作弊、绕过平台规则、冒充第三方软件或其他违法违规用途。
- 使用者应自行承担使用行为带来的全部后果。
- 维护者不对因不当使用本项目造成的直接或间接损失承担责任。

## 开源协议

本项目继续遵循：

- `GPL-3.0-only`

## 上游与维护

本仓库由 [nbjoe](https://github.com/nbjoe) 独立维护。当前版本以 [Acooldog/fuckschoolrun 的 `f0d82ef` 提交](https://github.com/Acooldog/fuckschoolrun/commit/f0d82ef6b48fb2be64eb304483926a34a2096695) 为开发基线。该上游项目源自 [ZCShou/GoGoGo](https://github.com/ZCShou/GoGoGo)。

本仓库保留上游版权声明，继续采用 [GPL-3.0-only](./LICENSE)。派生前的提交历史可在[直接上游仓库](https://github.com/Acooldog/fuckschoolrun)查看。
