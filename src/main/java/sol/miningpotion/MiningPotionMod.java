package sol.miningpotion;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.Identifier;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MiningPotionMod implements ModInitializer {
	public static final String MOD_ID = "mining-potion-mod";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.

		LOGGER.info("Hello Fabric world!");

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 20 != 0) return;

			// Tick(1秒)毎に各プレイヤーをチェック
			// 力のポーションによるバフがかかっている場合、効率強化も同時に付与する
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				if (player.hasEffect(MobEffects.STRENGTH)) {
					int duration = player.getEffect(MobEffects.STRENGTH).getDuration();

					player.addEffect(new MobEffectInstance(
							MobEffects.HASTE,
							duration,
							2,
							true,
							false
					));
				} else {
					if (player.hasEffect(MobEffects.HASTE)) {
						MobEffectInstance haste = player.getEffect(MobEffects.HASTE);

						if (haste != null && haste.isAmbient() && !haste.showIcon()) {
							player.removeEffect(MobEffects.HASTE);
						}
					}
				}
			}
		});
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
