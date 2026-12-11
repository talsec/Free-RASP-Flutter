import 'package:flutter/services.dart';
import 'package:freerasp/freerasp.dart';

/// An exception that is thrown when packed data cannot be decrypted.
///
/// This exception extends the [TalsecException] class and includes an error
/// code of 'packed-data-failure'. It is thrown when the input is invalid, the
/// key decryption failed or the data failed authentication. It can include an
/// optional [message] and [stackTrace] parameter.
class PackedDataFailureException extends TalsecException {
  /// Constructs an instance of [PackedDataFailureException].
  const PackedDataFailureException({super.message, super.stackTrace})
      : super(code: 'packed-data-failure');

  /// Constructs an instance of [PackedDataFailureException] from a
  /// [PlatformException].
  PackedDataFailureException.fromPlatformException(PlatformException exception)
      : this(message: exception.message, stackTrace: exception.stacktrace);
}
