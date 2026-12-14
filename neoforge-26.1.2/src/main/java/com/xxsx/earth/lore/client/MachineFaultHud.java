package com.xxsx.earth.lore.client;

import com.xxsx.earth.lore.gate.MachineLore;
import com.xxsx.earth.lore.graph.LoreGraph;
import com.xxsx.earth.lore.registry.LoreContent;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.client.event.ScreenEvent;

/**
 * Surfaces synced {@link MachineLore} lock/fault diagnostics across ALL mods (vanilla furnaces,
 * Magic, Xuanxue, Physical Sciences, Life Sciences) in two places:
 * 1) World crosshair HUD when looking at a locked/faulted machine;
 * 2) Clickable top banner inside any opened container screen that jumps straight to the
 *    exact missing prerequisite node in {@link LoreTreeScreen}.
 */
final class MachineFaultHud {
    private static BlockPos trackedMachinePos;
    private static int bannerX;
    private static int bannerY;
    private static int bannerW;
    private static int bannerH;
    private static boolean bannerActive;
    private static Identifier bannerTargetNode;

    private MachineFaultHud() {
    }

    static void reset() {
        trackedMachinePos = null;
        bannerActive = false;
        bannerTargetNode = null;
    }

    static void renderWorldHud(GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui || mc.screen != null) {
            return;
        }
        BlockPos pos = lookingAtPos(mc);
        if (pos == null) {
            return;
        }
        trackedMachinePos = pos;
        BlockEntity be = mc.level.getBlockEntity(pos);
        if (be == null) {
            return;
        }
        MachineLore lore = be.getExistingDataOrNull(LoreContent.MACHINE.get());
        if (lore == null || lore.fault().isEmpty()) {
            return;
        }

        Font font = mc.font;
        Component blockName = be.getBlockState().getBlock().getName();
        Component faultText = faultLabel(lore.fault());
        Component header = Component.translatable("hud.earth_lore.machine_fault.header", blockName, faultText)
                .withStyle(ChatFormatting.GOLD);
        Component nodesLine = formatMissingNodes(lore.faultNodes());
        Component hintLine = Component.translatable("hud.earth_lore.machine_fault.hint",
                        ClientLore.TREE_KEY.getTranslatedKeyMessage())
                .withStyle(ChatFormatting.GRAY);

        List<Component> lines = new ArrayList<>();
        lines.add(header);
        if (nodesLine != null) {
            lines.add(nodesLine);
        }
        lines.add(hintLine);

        int maxW = 140;
        for (Component line : lines) {
            maxW = Math.max(maxW, font.width(line));
        }
        int pad = 6;
        int w = Math.min(g.guiWidth() - 16, maxW + pad * 2);
        int h = lines.size() * 11 + pad * 2 - 2;
        int x = (g.guiWidth() - w) / 2;
        int y = g.guiHeight() / 2 + 18;

        g.fill(x, y, x + w, y + h, 0xDF141114);
        g.outline(x, y, w, h, 0xFFE07A3A);
        for (int i = 0; i < lines.size(); i++) {
            g.text(font, LoreGui.fit(font, lines.get(i), w - pad * 2), x + pad, y + pad + i * 11, 0xFFF5E6C8, true);
        }
    }

    static void onScreenRender(ScreenEvent.Render.Post event) {
        bannerActive = false;
        bannerTargetNode = null;
        Screen screen = event.getScreen();
        if (!(screen instanceof AbstractContainerScreen<?>) || screen instanceof ResearchTableScreen) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }
        BlockPos pos = lookingAtPos(mc);
        if (pos != null) {
            trackedMachinePos = pos;
        }
        if (trackedMachinePos == null) {
            return;
        }
        BlockEntity be = mc.level.getBlockEntity(trackedMachinePos);
        if (be == null) {
            return;
        }
        MachineLore lore = be.getExistingDataOrNull(LoreContent.MACHINE.get());
        if (lore == null || lore.fault().isEmpty()) {
            return;
        }

        GuiGraphicsExtractor g = event.getGuiGraphics();
        Font font = mc.font;
        Component faultText = faultLabel(lore.fault());
        Component nodesLine = formatMissingNodes(lore.faultNodes());
        Component action = Component.translatable("hud.earth_lore.machine_fault.open_tree")
                .withStyle(ChatFormatting.AQUA);

        Component mainText = nodesLine != null
                ? Component.translatable("hud.earth_lore.machine_fault.banner_nodes", faultText, nodesLine)
                : Component.translatable("hud.earth_lore.machine_fault.banner", faultText);

        int actionW = font.width(action) + 10;
        int maxTextW = Math.max(120, screen.width - actionW - 36);
        Component fittedMain = LoreGui.fit(font, mainText, maxTextW);
        int textW = font.width(fittedMain);
        int totalW = Math.min(screen.width - 12, textW + actionW + 20);
        int totalH = 18;
        int x = (screen.width - totalW) / 2;
        int y = 4;

        boolean hovered = event.getMouseX() >= x && event.getMouseX() < x + totalW
                && event.getMouseY() >= y && event.getMouseY() < y + totalH;

        g.fill(x, y, x + totalW, y + totalH, hovered ? 0xEE261C18 : 0xE6181316);
        g.outline(x, y, totalW, totalH, hovered ? 0xFFFFB85C : 0xFFE07A3A);
        g.text(font, fittedMain, x + 6, y + 5, 0xFFFFE5B8, true);

        int btnX = x + totalW - actionW - 3;
        g.fill(btnX, y + 2, btnX + actionW, y + totalH - 2, hovered ? 0xFF285566 : 0xFF1B3A47);
        g.outline(btnX, y + 2, actionW, totalH - 4, 0xFF66C8D8);
        g.text(font, action, btnX + 5, y + 5, 0xFFCFF7FF, false);

        bannerX = x;
        bannerY = y;
        bannerW = totalW;
        bannerH = totalH;
        bannerActive = true;
        bannerTargetNode = lore.faultNodes().isEmpty() ? null : lore.faultNodes().getFirst();
    }

    static void onMousePressed(ScreenEvent.MouseButtonPressed.Pre event) {
        if (!bannerActive || event.getButton() != 0) {
            return;
        }
        double mx = event.getMouseX();
        double my = event.getMouseY();
        if (mx < bannerX || mx >= bannerX + bannerW || my < bannerY || my >= bannerY + bannerH) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        event.setCanceled(true);
        mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.05F, 0.8F));
        LoreGraph.Node focus = bannerTargetNode != null
                ? ClientKnowledge.graph().node(bannerTargetNode).orElse(null)
                : null;
        mc.setScreen(new LoreTreeScreen(event.getScreen(), focus));
    }

    private static BlockPos lookingAtPos(Minecraft mc) {
        HitResult hit = mc.hitResult;
        if (hit instanceof BlockHitResult bhr && hit.getType() == HitResult.Type.BLOCK) {
            return bhr.getBlockPos();
        }
        return null;
    }

    private static Component faultLabel(String code) {
        return Component.translatable("lore.earth_lore.fail." + code);
    }

    private static Component formatMissingNodes(List<Identifier> nodeIds) {
        if (nodeIds == null || nodeIds.isEmpty()) {
            return null;
        }
        LoreGraph graph = ClientKnowledge.graph();
        MutableComponent joined = Component.empty();
        int shown = Math.min(3, nodeIds.size());
        for (int i = 0; i < shown; i++) {
            if (i > 0) {
                joined.append(Component.literal(", "));
            }
            Identifier id = nodeIds.get(i);
            Optional<LoreGraph.Node> node = graph.node(id);
            Component name = node.map(n -> (Component) Component.translatable(n.nameKey()))
                    .orElse(Component.literal(id.getPath()));
            joined.append(name.copy().withStyle(ChatFormatting.YELLOW));
        }
        if (nodeIds.size() > shown) {
            joined.append(Component.literal(" +" + (nodeIds.size() - shown)).withStyle(ChatFormatting.GRAY));
        }
        return joined;
    }
}
