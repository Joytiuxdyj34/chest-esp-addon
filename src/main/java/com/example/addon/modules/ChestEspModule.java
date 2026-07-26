package com.example.addon.modules;

import com.example.addon.ExampleAddon;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.TrappedChestBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;

/**
 * Renders boxes/tracers on chests, trapped chests, and ender chests
 * within render distance. Client-side visual only - does not open,
 * interact with, or path to anything.
 */
public class ChestEspModule extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgRender = settings.createGroup("Rendering");

    // ---- General ----

    private final Setting<Boolean> normalChests = sgGeneral.add(new BoolSetting.Builder()
        .name("normal-chests")
        .description("Show regular chests.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> trappedChests = sgGeneral.add(new BoolSetting.Builder()
        .name("trapped-chests")
        .description("Show trapped chests.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> enderChests = sgGeneral.add(new BoolSetting.Builder()
        .name("ender-chests")
        .description("Show ender chests.")
        .defaultValue(true)
        .build()
    );

    // ---- Rendering ----

    private final Setting<ShapeMode> shapeMode = sgRender.add(new EnumSetting.Builder<ShapeMode>()
        .name("shape-mode")
        .description("How the shapes are rendered.")
        .defaultValue(ShapeMode.Both)
        .build()
    );

    private final Setting<SettingColor> normalColor = sgRender.add(new ColorSetting.Builder()
        .name("normal-color")
        .description("Color for regular chests.")
        .defaultValue(new SettingColor(255, 225, 25, 60))
        .build()
    );

    private final Setting<SettingColor> normalLineColor = sgRender.add(new ColorSetting.Builder()
        .name("normal-line-color")
        .description("Outline color for regular chests.")
        .defaultValue(new SettingColor(255, 225, 25, 255))
        .build()
    );

    private final Setting<SettingColor> trappedColor = sgRender.add(new ColorSetting.Builder()
        .name("trapped-color")
        .description("Color for trapped chests.")
        .defaultValue(new SettingColor(255, 80, 80, 60))
        .build()
    );

    private final Setting<SettingColor> trappedLineColor = sgRender.add(new ColorSetting.Builder()
        .name("trapped-line-color")
        .description("Outline color for trapped chests.")
        .defaultValue(new SettingColor(255, 80, 80, 255))
        .build()
    );

    private final Setting<SettingColor> enderColor = sgRender.add(new ColorSetting.Builder()
        .name("ender-color")
        .description("Color for ender chests.")
        .defaultValue(new SettingColor(80, 200, 255, 60))
        .build()
    );

    private final Setting<SettingColor> enderLineColor = sgRender.add(new ColorSetting.Builder()
        .name("ender-line-color")
        .description("Outline color for ender chests.")
        .defaultValue(new SettingColor(80, 200, 255, 255))
        .build()
    );

    public ChestEspModule() {
        super(ExampleAddon.CATEGORY, "chest-esp", "Renders boxes on chests, trapped chests, and ender chests.");
    }

    @EventHandler
    private void onRender(Render3DEvent event) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) return;

        int viewDist = mc.options.getViewDistance().getValue();
        ChunkPos playerChunk = mc.player.getChunkPos();

        for (int x = -viewDist; x <= viewDist; x++) {
            for (int z = -viewDist; z <= viewDist; z++) {
                WorldChunk chunk = mc.world.getChunk(playerChunk.x + x, playerChunk.z + z);
                if (chunk == null) continue;

                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    if (be == null) continue;

                    SettingColor fill;
                    SettingColor line;

                    if (be instanceof TrappedChestBlockEntity) {
                        if (!trappedChests.get()) continue;
                        fill = trappedColor.get();
                        line = trappedLineColor.get();
                    } else if (be instanceof ChestBlockEntity) {
                        if (!normalChests.get()) continue;
                        fill = normalColor.get();
                        line = normalLineColor.get();
                    } else if (be instanceof EnderChestBlockEntity) {
                        if (!enderChests.get()) continue;
                        fill = enderColor.get();
                        line = enderLineColor.get();
                    } else {
                        continue;
                    }

                    BlockPos pos = be.getPos();
                    Box box = new Box(pos);

                    event.renderer.box(
                        box.minX, box.minY, box.minZ,
                        box.maxX, box.maxY, box.maxZ,
                        fill, line, shapeMode.get(), 0
                    );
                }
            }
        }
    }
}
