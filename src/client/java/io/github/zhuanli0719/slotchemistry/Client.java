package io.github.zhuanli0719.slotchemistry;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class Client implements ClientModInitializer {
    public void onInitializeClient() {
        ItemTooltipCallback.EVENT.register((stack,context,flag,lines) -> {
            var level = Minecraft.getInstance().level;
            if (level != null && Materials.participates(level,stack))
                lines.add(Component.translatable("slot_chemistry.tooltip").withStyle(ChatFormatting.GOLD));
        });
    }
}
