import 'package:material_ui/material_ui.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:viasegura_ai/main.dart';

void main() {
  testWidgets('Muestra el resultado de diagnóstico Android', (tester) async {
    tester.binding.defaultBinaryMessenger.setMockMethodCallHandler(
      const MethodChannel('vision'),
      (call) async => call.method,
    );
    await tester.pumpWidget(const MaterialApp(home: Diagnostic()));
    await tester.tap(find.text('Verificar paridad'));
    await tester.pumpAndSettle();
    expect(find.text('smoke'), findsOneWidget);
  });
  for (final state in ['retry', 'settings']) {
    testWidgets('Permiso de cámara: $state', (tester) async {
      tester.binding.defaultBinaryMessenger.setMockMethodCallHandler(
        const MethodChannel('vision'),
        (call) async => state,
      );
      await tester.pumpWidget(const MaterialApp(home: Home()));
      await tester.pumpAndSettle();
      expect(
        find.text(state == 'retry' ? 'Permitir cámara' : 'Abrir ajustes'),
        findsOneWidget,
      );
      expect(
        tester
            .widget<FilledButton>(
              find.widgetWithText(FilledButton, 'Iniciar reconocimiento'),
            )
            .onPressed,
        isNull,
      );
      await tester.tap(find.byTooltip('Fotografías y diagnóstico'));
      await tester.pumpAndSettle();
      expect(find.text('Elegir imagen'), findsOneWidget);
    });
  }
}
