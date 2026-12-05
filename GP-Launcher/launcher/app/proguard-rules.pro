# Glass Pro Launcher is plain Java with no reflection of its own: R8's defaults keep what the manifest names
# (activities, services, receivers). Keep stack traces readable in bug reports.
-keepattributes SourceFile,LineNumberTable
