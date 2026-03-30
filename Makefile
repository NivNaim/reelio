JAVA_HOME := /Applications/Android Studio.app/Contents/jbr/Contents/Home
ADB := /Users/netanel/Library/Android/sdk/platform-tools/adb
export JAVA_HOME

run:
	./gradlew installDebug && \
	$(ADB) shell am start -n com.example.reelio/.MainActivity

build:
	./gradlew assembleDebug

clean:
	./gradlew clean

rebuild:
	./gradlew clean installDebug && \
	$(ADB) shell am start -n com.example.reelio/.MainActivity

scan-media:
	$(ADB) shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d file:///sdcard/Download/
