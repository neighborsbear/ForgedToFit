package com.neighborsbear.forgedtofit;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.neighborsbear.forgedtofit.item.SheathContents;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Walks through everything there is to see and takes pictures: gradlew runTour. Not part of the jar. */
@EventBusSubscriber(modid = ForgedToFit.ID, value = Dist.CLIENT)
public final class Tour {
    private static final Logger LOG = LogUtils.getLogger();
    private static final boolean ON = Boolean.getBoolean("forgedtofit.tour");
    private static final BlockPos STAGE = new BlockPos(0, -60, 0);
    private static final List<Step> STEPS = new ArrayList<>();
    private static boolean created;
    private static boolean planned;
    private static int wait;
    private static int next;

    private record Step(int ticks, Runnable run) {
    }

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        Minecraft game = Minecraft.getInstance();
        if (!ON) return;
        if (!created) {
            if (game.screen instanceof TitleScreen) {
                created = true;
                GameRules rules = new GameRules();
                rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
                rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
                LevelSettings settings = new LevelSettings("tour", GameType.CREATIVE, false, Difficulty.PEACEFUL, true, rules, WorldDataConfiguration.DEFAULT);
                game.createWorldOpenFlows().createFreshLevel("tour-" + System.currentTimeMillis(), settings, new WorldOptions(1, false, false),
                        access -> access.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), game.screen);
            }
            return;
        }
        if (game.level == null || game.player == null || game.getSingleplayerServer() == null) return;
        if (!planned) {
            planned = true;
            plan(game);
            wait = 40;
        }
        if (--wait > 0) return;
        if (next >= STEPS.size()) {
            LOG.info("TOUR DONE");
            game.stop();
            return;
        }
        Step step = STEPS.get(next++);
        try {
            step.run.run();
        } catch (Throwable e) {
            LOG.error("TOUR FAIL", e);
        }
        wait = step.ticks;
    }

    private static void server(BiConsumer<ServerLevel, ServerPlayer> job) {
        var server = Minecraft.getInstance().getSingleplayerServer();
        server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            try {
                job.accept(player.serverLevel(), player);
            } catch (Throwable e) {
                LOG.error("TOUR FAIL", e);
            }
        });
    }

    private static void add(int ticks, Runnable run) {
        STEPS.add(new Step(ticks, run));
    }

    private static void shoot(String name) {
        add(3, () -> {
            Minecraft game = Minecraft.getInstance();
            Screenshot.grab(game.gameDirectory, name + ".png", game.getMainRenderTarget(), text -> {
            });
        });
    }

    private static ItemStack stack(String name) {
        return new ItemStack(BuiltInRegistries.ITEM.get(name.contains(":") ? ResourceLocation.parse(name) : ForgedToFit.id(name)));
    }

    private static void hold(ItemStack main, ItemStack off) {
        add(14, () -> server((level, player) -> {
            player.setItemInHand(InteractionHand.MAIN_HAND, main);
            player.setItemInHand(InteractionHand.OFF_HAND, off);
        }));
    }

    private static void camera(CameraType type) {
        add(3, () -> Minecraft.getInstance().options.setCameraType(type));
    }

    private static void use(boolean down, int ticks) {
        add(ticks, () -> Minecraft.getInstance().options.keyUse.setDown(down));
    }

    /** First person, then from the front, both also with the right button down if it does something. */
    private static void look(String name, ItemStack main, ItemStack off, boolean use) {
        hold(main, off);
        for (boolean down : use ? new boolean[] {false, true} : new boolean[] {false}) {
            if (down) use(true, 12);
            shoot(name + (down ? "-use" : ""));
            camera(CameraType.THIRD_PERSON_FRONT);
            shoot(name + (down ? "-use-3" : "-3"));
            camera(CameraType.FIRST_PERSON);
            if (down) use(false, 5);
        }
    }

    private static void plan(Minecraft game) {
        add(20, () -> {
            game.getToasts().clear();
            server((level, player) -> {
                level.setDayTime(3000);
                for (int x = -8; x <= 8; x++) for (int y = 0; y < 6; y++) level.setBlockAndUpdate(STAGE.offset(x, y, -6), Blocks.SMOOTH_STONE.defaultBlockState());
                player.teleportTo(level, STAGE.getX() + 0.5, STAGE.getY(), STAGE.getZ() + 0.5, 180, 0);
            });
        });
        look("dagger", stack("iron_dagger"), stack("diamond_dagger"), false);
        look("gauntlet", stack("iron_gauntlet"), ItemStack.EMPTY, true);
        look("rapier", stack("iron_rapier"), ItemStack.EMPTY, false);
        look("scythe", stack("iron_scythe"), ItemStack.EMPTY, false);
        look("staff", stack("staff"), ItemStack.EMPTY, true);
        hold(stack("iron_hammer"), ItemStack.EMPTY);
        add(30, () -> {
        });
        look("hammer", stack("iron_hammer"), ItemStack.EMPTY, false);
        look("pillow", stack("pillow"), ItemStack.EMPTY, false);
        look("shield", stack("golden_shield"), stack("netherite_shield"), true);
        look("hidden-shield", stack("warding_shield"), stack("copper_shield"), true);
        look("hidden-bow", stack("sky_bow"), new ItemStack(Items.ARROW), true);
        look("hidden-crossbow", stack("ballista"), new ItemStack(Items.ARROW), true);
        // The musket: empty, loading, loaded, fired
        look("musket", stack("musket"), new ItemStack(stack("paper_cartridge").getItem(), 9), true);
        ItemStack loaded = stack("musket");
        loaded.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.of(List.of(stack("paper_cartridge"), stack("paper_cartridge"), stack("paper_cartridge"))));
        hold(loaded, ItemStack.EMPTY);
        shoot("musket-loaded");
        camera(CameraType.THIRD_PERSON_FRONT);
        shoot("musket-loaded-3");
        camera(CameraType.FIRST_PERSON);
        add(2, () -> game.gameMode.useItem(game.player, InteractionHand.MAIN_HAND));
        shoot("musket-fired");
        // Thrown: a dagger in the wall, and a trident with its shadow
        hold(stack("diamond_dagger"), ItemStack.EMPTY);
        add(12, () -> game.gameMode.useItem(game.player, InteractionHand.MAIN_HAND));
        add(4, () -> server((level, player) -> {
            player.teleportTo(level, STAGE.getX() + 0.5, STAGE.getY(), STAGE.getZ() + 0.5, 180, 8);
            ItemStack trident = new ItemStack(Items.TRIDENT);
            trident.enchant(level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchants.OBLIGE), 1);
            player.setItemInHand(InteractionHand.MAIN_HAND, trident);
            com.neighborsbear.forgedtofit.spear.ServerPayloadHandler.throwNow(player, InteractionHand.MAIN_HAND, trident);
        }));
        add(15, () -> {
        });
        add(8, () -> server((level, player) -> player.teleportTo(level, STAGE.getX() + 0.5, STAGE.getY(), STAGE.getZ() - 3, 180, 0)));
        shoot("thrown");
        // Frozen through, as in powder snow
        add(40, () -> server((level, player) -> {
            var pig = net.minecraft.world.entity.EntityType.PIG.spawn(level, STAGE.offset(0, 0, -4), net.minecraft.world.entity.MobSpawnType.COMMAND);
            pig.setNoAi(true);
            pig.addEffect(new net.minecraft.world.effect.MobEffectInstance(ModContent.FREEZING, 200));
        }));
        shoot("freezing");
        if (ModList.get().isLoaded("curios")) {
            add(14, () -> server((level, player) -> {
                CuriosTest.wear(player, stack("golden_gauntlet"));
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_PICKAXE));
            }));
            shoot("curios-tool");
            camera(CameraType.THIRD_PERSON_FRONT);
            shoot("curios-tool-3");
            camera(CameraType.FIRST_PERSON);
        }
        // The wall of everything
        add(20, () -> server((level, player) -> {
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            level.getEntitiesOfClass(net.minecraft.world.entity.projectile.AbstractArrow.class, player.getBoundingBox().inflate(20)).forEach(net.minecraft.world.entity.Entity::discard);
            int i = 0;
            for (var item : BuiltInRegistries.ITEM) {
                if (BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(ForgedToFit.ID) && item != ModContent.SPEAR_SHADOW.get()) {
                    BlockPos at = STAGE.offset(-5 + i % 11, 5 - i / 11, -5);
                    ItemFrame frame = new ItemFrame(level, at, Direction.SOUTH);
                    ItemStack shown = new ItemStack(item);
                    if (item == stack("diamond_shield").getItem()) shown.set(DataComponents.BASE_COLOR, DyeColor.CYAN);
                    frame.setItem(shown, false);
                    frame.setInvisible(true);
                    level.addFreshEntity(frame);
                    i++;
                }
            }
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
            player.teleportTo(level, STAGE.getX() + 0.5, STAGE.getY() + 1.8, STAGE.getZ() + 1.0, 180, 0);
        }));
        add(2, () -> game.options.hideGui = true);
        shoot("wall");
        add(2, () -> game.options.hideGui = false);
        // Inventory: icons, and the sheath's tooltip
        add(15, () -> server((level, player) -> {
            player.setGameMode(GameType.SURVIVAL);
            player.getInventory().clearContent();
            ItemStack sheath = stack("dagger_sheath");
            SheathContents contents = SheathContents.EMPTY.with(stack("diamond_dagger"));
            for (int i = 0; i < 12; i++) contents = contents.with(stack("iron_dagger"));
            ItemStack worn = stack("iron_dagger");
            worn.setDamageValue(120);
            sheath.set(ModContent.SHEATH_CONTENTS.get(), contents.with(worn).with(worn).choosing(1));
            player.getInventory().setItem(13, sheath);
            String[] names = {"wooden_shield", "golden_shield", "copper_shield", "diamond_shield", "netherite_shield", "warding_shield", "musket", "staff",
                    "iron_gauntlet", "iron_dagger", "iron_rapier", "iron_scythe", "iron_hammer", "pillow", "paper_cartridge", "holy_sword"};
            for (int i = 0; i < names.length; i++) player.getInventory().setItem(i < 4 ? 9 + i : 10 + i, stack(names[i]));
            player.getInventory().setItem(30, loaded.copy());
        }));
        add(10, () -> game.setScreen(new InventoryScreen(game.player)));
        add(1, () -> game.getToasts().clear());
        shoot("inventory");
        add(20, () -> game.setScreen(new net.neoforged.neoforge.client.gui.ConfigurationScreen(ModList.get().getModContainerById(ForgedToFit.ID).get(), null)));
        add(20, () -> {
            for (var child : new ArrayList<>(game.screen.children())) {
                if (child instanceof net.minecraft.client.gui.components.OptionsList list) {
                    var row = (net.minecraft.client.gui.components.events.ContainerEventHandler) list.children().getFirst();
                    ((net.minecraft.client.gui.components.Button) row.children().getLast()).onPress();
                    break;
                }
            }
        });
        add(1, () -> game.getToasts().clear());
        shoot("config");
        add(5, () -> game.setScreen(null));
    }
}
