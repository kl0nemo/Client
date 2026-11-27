//! Android entry point. `NativeActivity` loads this library and calls
//! `android_main`, which reads the launch arguments from the app's files
//! directory and runs the client there.
#![cfg(target_os = "android")]

use pomme_client::{AndroidApp, LAUNCH_FILE, LaunchArgs, Platform};

#[unsafe(no_mangle)]
fn android_main(app: AndroidApp) {
    pomme_client::install_panic_hook();
    // Internal storage, which the app owns; `adb push` into the external
    // directory leaves files the app can't write to.
    let files = app
        .internal_data_path()
        .expect("the app has no internal files directory");
    let args = LaunchArgs::from_file(&files.join(LAUNCH_FILE));
    // Pomme patch: singleplayer through the bundled Pumpkin that
    // `PommeActivity` starts; give it time to open its port.
    if args.quick_access_multiplayer.as_deref() == Some("127.0.0.1:25565") {
        let addr = std::net::SocketAddr::from(([127, 0, 0, 1], 25565));
        for _ in 0..180 {
            if std::net::TcpStream::connect_timeout(&addr, std::time::Duration::from_millis(300)).is_ok() {
                break;
            }
            std::thread::sleep(std::time::Duration::from_millis(500));
        }
    }
    pomme_client::run(
        args,
        Platform {
            data_root: Some(files.to_path_buf()),
            android_app: app,
        },
    );
}
