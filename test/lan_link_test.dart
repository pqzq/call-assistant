import 'dart:convert';

import 'package:flutter_test/flutter_test.dart';

import 'package:call_assistant/services/lan_link.dart';

void main() {
  group('LanMessage 编解码', () {
    test('toMap / fromMap 往返保持所有字段', () {
      final ts = DateTime(2026, 12, 1, 10, 30, 15);
      final m = LanMessage(
        type: LanMessageType.answered,
        deviceId: 'dev-1',
        deviceName: 'CALL-1234',
        role: 'dialer',
        script: '您好，我是小王。',
        rowLabel: '张三',
        timestamp: ts,
      );

      final back = LanMessage.fromMap(m.toMap())!;
      expect(back.type, LanMessageType.answered);
      expect(back.deviceId, 'dev-1');
      expect(back.deviceName, 'CALL-1234');
      expect(back.role, 'dialer');
      expect(back.script, '您好，我是小王。');
      expect(back.rowLabel, '张三');
      expect(back.timestamp!.millisecondsSinceEpoch, ts.millisecondsSinceEpoch);
    });

    test('encode / fromBytes 往返（走 JSON 字节流）', () {
      final m = LanMessage(
        type: LanMessageType.pushScript,
        deviceId: 'd2',
        deviceName: '平板',
        role: 'both',
        script: 'hello 世界',
      );
      final bytes = m.encode();
      expect(bytes, isNotEmpty);

      final back = LanMessage.fromBytes(bytes)!;
      expect(back.type, LanMessageType.pushScript);
      expect(back.script, 'hello 世界');
      expect(back.role, 'both');
    });

    test('timestamp 为空时填当前时间', () {
      final before = DateTime.now().millisecondsSinceEpoch;
      final map = const LanMessage(
        type: LanMessageType.hello,
        deviceId: 'x',
        deviceName: 'y',
        role: 'player',
      ).toMap();
      final after = DateTime.now().millisecondsSinceEpoch;

      final ts = map['ts'] as int;
      expect(ts, greaterThanOrEqualTo(before));
      expect(ts, lessThanOrEqualTo(after));
    });

    test('消息头字段是短名（v/type/id/name/role/script/row/ts）', () {
      final map = const LanMessage(
        type: LanMessageType.answered,
        deviceId: 'd',
        deviceName: 'n',
        role: 'dialer',
        script: 's',
        rowLabel: 'r',
      ).toMap();

      // 广播包每台设备都会收到，字段名短一点能省点带宽
      expect(map.keys.toSet(), <String>{
        'v', 'type', 'id', 'name', 'role', 'script', 'row', 'ts',
      });
      expect(map['v'], 1);
    });

    group('非法输入返回 null（不能因为一个坏包崩掉）', () {
      test('缺 type', () {
        expect(LanMessage.fromMap(<String, dynamic>{'id': 'x'}), isNull);
      });

      test('缺 id', () {
        expect(LanMessage.fromMap(<String, dynamic>{'type': 'hello'}), isNull);
      });

      test('type 不是字符串', () {
        expect(
          LanMessage.fromMap(<String, dynamic>{'type': 1, 'id': 'x'}),
          isNull,
        );
      });

      test('不是 Map', () {
        expect(LanMessage.fromMap('not a map'), isNull);
        expect(LanMessage.fromMap(null), isNull);
        expect(LanMessage.fromMap(<int>[1, 2, 3]), isNull);
      });

      test('字节流不是合法 JSON', () {
        expect(LanMessage.fromBytes(utf8.encode('not json')), isNull);
        expect(LanMessage.fromBytes(<int>[]), isNull);
        expect(LanMessage.fromBytes(<int>[0xFF, 0xFE]), isNull);
      });
    });

    test('可选字段缺失时用空串而不是 null', () {
      final back = LanMessage.fromMap(<String, dynamic>{
        'type': LanMessageType.hello,
        'id': 'x',
        'name': 'y',
        'role': 'player',
      })!;
      expect(back.script, '');
      expect(back.rowLabel, '');
    });

    test('老版本消息（没有后续新增字段）也能解析', () {
      // 模拟 v1.2.7 之前发来的包：只有最基本的 4 个字段
      final back = LanMessage.fromMap(<String, dynamic>{
        'v': 1,
        'type': LanMessageType.query,
        'id': 'old-device',
        'name': '老设备',
        'role': 'player',
      })!;
      expect(back.type, LanMessageType.query);
      expect(back.deviceId, 'old-device');
    });
  });

  group('LanMessageType 常量', () {
    test('没有重复值（防止两个类型映射到同一个字符串）', () {
      const types = <String>[
        LanMessageType.hello,
        LanMessageType.query,
        LanMessageType.connect,
        LanMessageType.connected,
        LanMessageType.answered,
        LanMessageType.stop,
        LanMessageType.bye,
        LanMessageType.busy,
        LanMessageType.pushAudio,
        LanMessageType.pushScript,
      ];
      expect(types.toSet().length, types.length);
    });
  });
}
