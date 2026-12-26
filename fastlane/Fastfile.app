platform :android do

  desc "Run unit tests"
  lane :test do
    gradle(task: "test")
  end

  desc "Build a debug APK"
  lane :build_debug do
    gradle(task: "assemble", build_type: "Debug")
  end

  desc "Build an unsigned release APK"
  lane :build_release do
    gradle(task: "assemble", build_type: "Release")
  end

  desc "Capture screenshots on a connected device/emulator (requires Bluetooth)"
  lane :screenshots do
    output_dir = File.expand_path(
      "../metadata/android/en-US/images/phoneScreenshots", __FILE__
    )
    FileUtils.mkdir_p(output_dir)

    gradle(task: "assemble", build_type: "Debug")
    gradle(task: "assemble", build_type: "DebugAndroidTest")

    root = File.expand_path("..", __dir__)
    apk_dir = File.join(root, "app/build/outputs/apk/debug")

    # The build produces ABI-split APKs; pick the one matching the connected device.
    device_abi = `adb shell getprop ro.product.cpu.abi`.strip
    app_apk = File.join(apk_dir, "app-#{device_abi}-debug.apk")
    # Fall back to a universal APK if an ABI-split one doesn't exist
    app_apk = File.join(apk_dir, "app-debug.apk") unless File.exist?(app_apk)

    test_apk = File.join(root, "app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk")

    # Install both APKs so the external files dir persists for pulling
    adb(command: "install -t -r #{app_apk}")
    adb(command: "install -t -r #{test_apk}")

    # Grant runtime permissions so the app doesn't show a permission dialog during capture
    adb(command: "shell pm grant com.beatbridge android.permission.BLUETOOTH_CONNECT")
    adb(command: "shell pm grant com.beatbridge android.permission.POST_NOTIFICATIONS")

    adb(command: "shell am instrument -w " \
                 "-e class com.beatbridge.ScreenshotTest " \
                 "com.beatbridge.test/androidx.test.runner.AndroidJUnitRunner")

    sleep(2)

    # Pull screenshots — using Ruby File.join avoids MSYS path mangling
    sh "adb pull /sdcard/Android/data/com.beatbridge/files/screenshots/. \"#{output_dir}\""

    UI.success "Screenshots saved to #{output_dir}"
  ensure
    adb(command: "uninstall com.beatbridge.test") rescue nil
    adb(command: "uninstall com.beatbridge") rescue nil
  end

  desc "Regenerate store graphics (icon.png + featureGraphic.png) from their SVG sources"
  lane :graphics do
    images_dir = File.expand_path("../metadata/android/en-US/images", __FILE__)
    ["icon", "featureGraphic"].each do |name|
      svg = File.join(images_dir, "#{name}.svg")
      png = File.join(images_dir, "#{name}.png")
      w, h = name == "icon" ? [512, 512] : [1024, 500]
      sh "inkscape --export-type=png --export-width=#{w} --export-height=#{h} -o '#{png}' '#{svg}'"
      UI.success "Generated #{name}.png (#{w}×#{h})"
    end
  end

  desc "Run tests and build a release APK"
  lane :ci do
    test
    build_release
  end
end
