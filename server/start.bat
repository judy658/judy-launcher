@echo off
cd /d "%~dp0"
set CP=..\fabric-libraries\net\fabricmc\fabric-loader\0.20.1\fabric-loader-0.20.1.jar;..\fabric-libraries\net\fabricmc\sponge-mixin\0.17.5+mixin.0.8.7\sponge-mixin-0.17.5+mixin.0.8.7.jar;..\fabric-libraries\org\ow2\asm\asm\9.10.1\asm-9.10.1.jar;..\fabric-libraries\org\ow2\asm\asm-analysis\9.10.1\asm-analysis-9.10.1.jar;..\fabric-libraries\org\ow2\asm\asm-commons\9.10.1\asm-commons-9.10.1.jar;..\fabric-libraries\org\ow2\asm\asm-tree\9.10.1\asm-tree-9.10.1.jar;..\fabric-libraries\org\ow2\asm\asm-util\9.10.1\asm-util-9.10.1.jar
"..\tools\jdk-25.0.5.1+2\bin\java.exe" -Xmx2G --enable-native-access=ALL-UNNAMED --sun-misc-unsafe-memory-access=allow -cp "%CP%" -Dfabric.gameJarPath=server.jar net.fabricmc.loader.impl.launch.server.FabricServerLauncher nogui
pause
