import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:freerasp/freerasp.dart';

void main() {
  const message = 'Packed data authentication failed.';

  test('Should create an instance with the packed-data-failure code', () {
    const exception = PackedDataFailureException(message: message);

    expect(exception, isA<TalsecException>());
    expect(exception.code, equals('packed-data-failure'));
    expect(exception.message, equals(message));
    expect(exception.stackTrace, isNull);
  });

  test('Should be created from a PlatformException', () {
    final exception = PackedDataFailureException.fromPlatformException(
      PlatformException(
        code: 'packed-data-failure',
        message: message,
        stacktrace: 'stack',
      ),
    );

    expect(exception.code, equals('packed-data-failure'));
    expect(exception.message, equals(message));
    expect(exception.stackTrace, equals('stack'));
  });
}
