APP_ID := com.arrazyfathan.pocketrig
MAIN_ACTIVITY := $(APP_ID)/.MainActivity
SECURE_PERM := android.permission.WRITE_SECURE_SETTINGS

.PHONY: help run emu device launch restart fresh grant revoke logs devices avds boot test format check sync release clean

help: ## Show available commands
	@awk 'BEGIN {FS = ":.*## "} /^[a-zA-Z_-]+:.*## / {printf "  \033[36mmake %-10s\033[0m %s\n", $$1, $$2}' $(MAKEFILE_LIST)

run: ## Build, install, grant WRITE_SECURE_SETTINGS, and launch (default target)
	./gradlew installDebug
	adb shell pm grant $(APP_ID) $(SECURE_PERM)
	adb shell am start -n $(MAIN_ACTIVITY)

emu: ## Build, install, grant permission, and launch on Emulator (-e)
	./gradlew installDebug
	adb -e shell pm grant $(APP_ID) $(SECURE_PERM)
	adb -e shell am start -n $(MAIN_ACTIVITY)

device: ## Build, install, grant permission, and launch on USB device (-d)
	./gradlew installDebug
	adb -d shell pm grant $(APP_ID) $(SECURE_PERM)
	adb -d shell am start -n $(MAIN_ACTIVITY)

launch: ## Launch Pocket Rig without rebuilding
	adb shell am start -n $(MAIN_ACTIVITY)

restart: ## Force-stop and cold-relaunch Pocket Rig (great for testing splash)
	adb shell am force-stop $(APP_ID)
	adb shell am start -n $(MAIN_ACTIVITY)

fresh: ## Clear app data, re-grant WRITE_SECURE_SETTINGS, and relaunch
	adb shell pm clear $(APP_ID)
	adb shell pm grant $(APP_ID) $(SECURE_PERM)
	adb shell am start -n $(MAIN_ACTIVITY)

grant: ## Grant WRITE_SECURE_SETTINGS to the installed app
	adb shell pm grant $(APP_ID) $(SECURE_PERM)

revoke: ## Revoke WRITE_SECURE_SETTINGS (test Setup Required flow)
	adb shell pm revoke $(APP_ID) $(SECURE_PERM)

logs: ## Stream Pocket Rig logcat output
	adb logcat --pid=$$(adb shell pidof -s $(APP_ID))

devices: ## List connected ADB devices and emulators
	adb devices -l

avds: ## List available Android Emulator AVDs
	emulator -list-avds

boot: ## Boot first available AVD (or pass AVD=<name>) and wait for ADB
	@AVD_NAME="$${AVD:-$$(emulator -list-avds | head -n 1)}"; \
	if [ -z "$$AVD_NAME" ]; then echo "No AVDs found."; exit 1; fi; \
	echo "Booting emulator: $$AVD_NAME"; \
	emulator -avd "$$AVD_NAME" >/dev/null 2>&1 & \
	adb wait-for-device

test: ## Run unit tests only (fast feedback loop)
	./gradlew testDebugUnitTest

format: ## Auto-format Kotlin & Gradle files (Spotless)
	./gradlew formatCode

check: ## Run formatCode + qualityCheck (Spotless, Detekt, Lint, Unit Tests)
	./gradlew formatCode && ./gradlew qualityCheck

sync: ## Run CLI Gradle sync
	./gradlew syncProject

release: ## Build release APK locally (verifies R8/ProGuard)
	./gradlew assembleRelease

clean: ## Clean Gradle build outputs
	./gradlew clean
