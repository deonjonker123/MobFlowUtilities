package com.misterd.mobflowutilities.event;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.PlayLevelSoundEvent;

@EventBusSubscriber
public class DamagePadSoundSilencer {

    private static boolean attacking;

    public static void attackSilently(FakePlayer player, Entity target) {
        attacking = true;
        try {
            player.attack(target);
        } finally {
            attacking = false;
        }
    }

    @SubscribeEvent
    public static void onSound(PlayLevelSoundEvent.AtPosition event) {
        if (!event.getLevel().isClientSide() && attacking && event.getSource() == SoundSource.PLAYERS) {
            event.setCanceled(true);
        }
    }
}