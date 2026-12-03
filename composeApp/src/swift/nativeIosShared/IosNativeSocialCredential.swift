import FirebaseAuth
import FirebaseCore
import GoogleSignIn
import UIKit

@objcMembers public class IosNativeSocialCredential: NSObject {

    @objc public static let shared = IosNativeSocialCredential()

    @objc public func getGoogleCredentials(from viewController: AnyObject, completion: @escaping (String?, String?, NSError?) -> Void) {
        guard let vc = viewController as? UIViewController else {
            completion(nil, nil, NSError(domain: "GoogleSignIn", code: -1, userInfo: [NSLocalizedDescriptionKey: "Invalid view controller"]))
            return
        }

        guard let clientID = FirebaseApp.app()?.options.clientID else {
            completion(nil, nil, NSError(domain: "GoogleSignIn", code: -1, userInfo: [NSLocalizedDescriptionKey: "Google client ID not found"]))
            return
        }

        let config = GIDConfiguration(clientID: clientID)
        GIDSignIn.sharedInstance.configuration = config

        GIDSignIn.sharedInstance.signIn(withPresenting: vc) { signInResult, error in
            if let error = error {
                // Keep Google's own domain and code: Kotlin tells a cancel (GIDSignInError.canceled) from a failure
                completion(nil, nil, error as NSError)
                return
            }

            guard let user = signInResult?.user else {
                completion(nil, nil, NSError(domain: "GoogleSignIn", code: -1, userInfo: [NSLocalizedDescriptionKey: "User not found"]))
                return
            }

            let idToken = user.idToken?.tokenString
            let accessToken = user.accessToken.tokenString

            guard let validIdToken = idToken else {
                completion(nil, nil, NSError(domain: "GoogleSignIn", code: -1, userInfo: [NSLocalizedDescriptionKey: "ID token not found"]))
                return
            }

            completion(validIdToken, accessToken, nil)
        }
    }
}
