import SwiftUI
import FirebaseCore
import GoogleSignIn
import Shared

@main
struct iOSApp: App {
    
    init() {
        // 1. Inicializa o Koin primeiro (fundamental!)
        InitKoinKt.doInitKoin(config: nil)
        
        // 2. Inicializa o Firebase
        FirebaseApp.configure()
        
        // 3. Agora sim configura o Google Auth
        setupGoogleAuth()
    }

    func setupGoogleAuth() {
        let manager = KoinHelper.shared.getGoogleAuthManager()
        
        manager.registerHandler { callback in
            guard let rootViewController = UIApplication.shared.rootViewController() else {
                callback.onError(message: "No root view controller found")
                return
            }
            
            GIDSignIn.sharedInstance.signIn(withPresenting: rootViewController) { result, error in
                if let error = error {
                    callback.onError(message: error.localizedDescription)
                    return
                }
                
                guard let user = result?.user else {
                    callback.onError(message: "User not found")
                    return
                }
                
                let signInResult = GoogleSignInResult(
                    idToken: user.idToken?.tokenString,
                    accessToken: user.accessToken.tokenString,
                    displayName: user.profile?.name,
                    email: user.profile?.email
                )
                
                callback.onSuccess(result: signInResult)
            }
        }
    }


    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}

extension UIApplication {
    func rootViewController() -> UIViewController? {
        return self.connectedScenes
            .compactMap { $0 as? UIWindowScene }
            .flatMap { $0.windows }
            .first { $0.isKeyWindow }?.rootViewController
    }
}
