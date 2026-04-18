// swift-tools-version: 6.3

import PackageDescription

let package = Package(
    name: "LogicLib",
    products: [
        .library(name: "LogicLib", type: .dynamic, targets: ["LogicLib"]),
    ],
    dependencies: [
        .package(url: "https://github.com/Alamofire/Alamofire.git", .upToNextMajor(from: "5.11.0")),
        .package(url: "https://github.com/swiftlang/swift-java", from: "0.1.2"),
    ],
    targets: [
        .target(
            name: "LogicLib",
            dependencies: [
                .product(name: "Alamofire", package: "Alamofire"),
                .product(name: "SwiftJava", package: "swift-java")
            ],
            plugins: [
                .plugin(name: "JExtractSwiftPlugin", package: "swift-java")
            ]
        ),
        .testTarget(
            name: "AlamoRepoTests",
            dependencies: ["LogicLib"]
        ),
    ],
    swiftLanguageModes: [.v5]
)
