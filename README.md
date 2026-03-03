## 实现原理
1. 通过安卓无障碍服务，利用 `AccessibilityService` 提供的 `GLOBAL_ACTION_BACK` 功能来执行返回操作。
2. 在服务连接后，通过 `WindowManager` 在屏幕两侧添加两个透明 `View`（TYPE_ACCESSIBILITY_OVERLAY）。
3. 触摸识别
   - 监听 `ACTION_DOWN` 记录起始点。
   - 监听 `ACTION_MOVE` 计算水平滑动距离。
   - 当水平滑动超过阈值（如 80dp）且垂直偏移在合理范围内（如 120dp）时，触发返回。
## 项目结构
- [EdgeBackAccessibilityService.kt](app/src/main/java/com/example/backgesture/EdgeBackAccessibilityService.kt)：手势监听与逻辑处理核心类。
- [edge_back_accessibility_service.xml](app/src/main/res/xml/edge_back_accessibility_service.xml)：无障碍服务配置文件。
- [AndroidManifest.xml](app/src/main/AndroidManifest.xml)：声明无障碍服务与所需权限。

## 开发环境
- **Min SDK**: 25 (Android 7.1)
- **Target SDK**: 36
- **Language**: Kotlin
