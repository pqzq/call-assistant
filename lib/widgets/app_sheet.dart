import 'package:material_ui/material_ui.dart';

/// 弹窗内容统一内边距
const double kSheetPadding = 20;

/// 统一的底部弹窗外壳
///
/// 之前 8 处 `showModalBottomSheet` 各写各的：
/// - 标题字号有 16 也有 15
/// - 水平内边距有 20 也有 16
/// - 内容顶部间距有 0 也有 36（那个 36 会让内容整体偏下）
/// - 圆角、背景色都吃默认值，深浅不一
///
/// 这里把「外壳」的三件事统一：拖动指示条 / 圆角 20 / 白底。
/// 内容里的标题用 [AppSheetTitle]，水平内边距用 [kSheetPadding]。
Future<T?> showAppSheet<T>({
  required BuildContext context,
  required WidgetBuilder builder,
  bool isDismissible = true,
  bool isScrollControlled = false,
  bool useSafeArea = true,
}) {
  return showModalBottomSheet<T>(
    context: context,
    showDragHandle: true,
    isDismissible: isDismissible,
    isScrollControlled: isScrollControlled,
    useSafeArea: useSafeArea,
    backgroundColor: Colors.white,
    // 比默认更淡一点：弹窗内容本身是白底，遮罩太重会显得割裂
    barrierColor: const Color(0x33000000),
    shape: const RoundedRectangleBorder(
      borderRadius: BorderRadius.vertical(top: Radius.circular(20)),
    ),
    builder: builder,
  );
}

/// 弹窗标题：15 / w700（与页面标题同一字号），水平 20
///
/// 不用 `kPageTitleStyle`：那个带深墨色 0xFF1B2A44，弹窗标题用默认深色即可，
/// 但字号和字重保持一致，视觉上是同一套。
class AppSheetTitle extends StatelessWidget {
  const AppSheetTitle(this.text, {super.key, this.trailing});

  final String text;

  /// 右侧可放「关闭」等按钮
  final Widget? trailing;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(kSheetPadding, 0, kSheetPadding, 8),
      child: Row(
        children: <Widget>[
          Expanded(
            child: Text(
              text,
              style: const TextStyle(fontSize: 15, fontWeight: FontWeight.w700),
            ),
          ),
          if (trailing != null) trailing!,
        ],
      ),
    );
  }
}
