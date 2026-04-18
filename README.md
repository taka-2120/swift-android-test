# Test the minimal functions of Swift SDK for Android

## Requirements
- Java Development Kit 25+ (JDK)
- Swiftly
- Swift SDK for Android

## Setup

### 1. Setup JDK

1. Install sdkman

```
curl -s "https://get.sdkman.io" | bash
```

2. Install JDK & apply `JAVA_HOME`

```
sdk install java 25.0.1-amzn --use
export JAVA_HOME="${HOME}/.sdkman/candidates/java/current"
```

### 2. Setup Swift SDK for Android

1. Install swiftly

```
curl -L https://download.swift.org/swiftly/darwin/swiftly.pkg > swiftly.pkg
installer -pkg swiftly.pkg -target CurrentUserHomeDirectory
~/.swiftly/bin/swiftly init
```

2. Install & enable Swift 6.3 or later

```
swiftly install latest
swiftly use latest
```

3. Install the Swift SDK for Android

```
swift sdk install https://download.swift.org/swift-6.3.1-release/android-sdk/swift-6.3.1-RELEASE/swift-6.3.1-RELEASE_android.artifactbundle.tar.gz --checksum 8193a4e96538635131a154736c8896fba0e5a1c30e065524f00ed78719bac35a
```

### 3. Setup `logic-lib`

1. Go to `logic-lib`

```
cd logic-lib
```

2. Resolve Swift packages

```
swift package resolve
```

3. Publish the package

```
./.build/checkouts/swift-java/gradlew --project-dir .build/checkouts/swift-java :SwiftKitCore:publishToMavenLocal
```

### 4. Run

1. Open the root directory of this repository in Android Studio

2. Press run or debug
