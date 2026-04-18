import Foundation
import Alamofire

public class Encoder {
    public init() {}

    public func encode(string: String) -> Data? {
        Data(string.utf8)
    }
}

public class APIHandler {
    public init() {}

    public func get(urlString: String) async throws -> Data {
        try await AF.request(urlString)
            .serializingData(automaticallyCancelling: true)
            .value
    }
}
