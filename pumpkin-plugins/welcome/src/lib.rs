//! Greets a player on join; a smoke test that WASM plugins load on Android.

use pumpkin_plugin_api::{
    Context, Plugin, PluginMetadata, Server,
    events::{EventHandler, EventPriority, player::PlayerJoinEvent},
    events_wit::PlayerJoinEventData,
    register_plugin,
    text::TextComponent,
};

struct JoinListener;

impl EventHandler<PlayerJoinEvent> for JoinListener {
    fn handle(&self, _server: Server, event: PlayerJoinEventData) -> PlayerJoinEventData {
        let name = event.player.get_name();
        tracing::info!("welcome: {name} joined");
        event.player.send_system_message(
            TextComponent::text(&format!("Привіт, {name}! Плагін welcome працює.")),
            false,
        );
        event
    }
}

pub struct WelcomePlugin;

impl Plugin for WelcomePlugin {
    fn new() -> Self {
        WelcomePlugin
    }

    fn metadata(&self) -> PluginMetadata {
        PluginMetadata {
            name: "welcome".into(),
            version: env!("CARGO_PKG_VERSION").into(),
            authors: vec!["kl0nemo".into()],
            description: "Greets players on join.".into(),
            dependencies: vec![],
            permissions: vec![],
        }
    }

    fn on_load(&self, context: Context) -> Result<(), String> {
        context.register_event_handler(JoinListener, EventPriority::Normal, false)?;
        tracing::info!("welcome: loaded");
        Ok(())
    }

    fn on_unload(&self, _context: Context) -> Result<(), String> {
        Ok(())
    }
}

register_plugin!(WelcomePlugin);
