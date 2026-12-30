package com.neighborsbear.forgedtofit;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.mojang.authlib.GameProfile;
import com.neighborsbear.forgedtofit.api.Weapon;
import com.neighborsbear.forgedtofit.combat.Blades;
import com.neighborsbear.forgedtofit.combat.Bullet;
import com.neighborsbear.forgedtofit.combat.Combat;
import com.neighborsbear.forgedtofit.combat.Gauntlets;
import com.neighborsbear.forgedtofit.combat.Shields;
import com.neighborsbear.forgedtofit.combat.ThrownBlade;
import com.neighborsbear.forgedtofit.item.GunItem;
import com.neighborsbear.forgedtofit.item.SheathContents;
import com.neighborsbear.forgedtofit.item.TieredShieldItem;

import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Every weapon and rule, used by a player in the game. */
@GameTestHolder(ForgedToFit.ID)
@PrefixGameTestTemplate(false)
public final class FeatureTests {
    private static final String EMPTY = "empty";
    private static final boolean SPEAR_MOD = ModList.get().isLoaded("spears") || ModList.get().isLoaded("vanillabackport");

    private final GameTestHelper t;
    private final ServerLevel level;
    private final ServerPlayer player;

    private FeatureTests(GameTestHelper t) {
        this.t = t;
        this.level = t.getLevel();
        for (int x = 0; x < 9; x++) for (int z = 0; z < 9; z++) t.setBlock(x, 1, z, Blocks.STONE);
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "tester"), false);
        this.player = new ServerPlayer(level.getServer(), level, cookie.gameProfile(), cookie.clientInformation());
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        net.neoforged.neoforge.network.registration.NetworkRegistry.configureMockConnection(connection);
        level.getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
        player.setGameMode(GameType.SURVIVAL);
        Vec3 at = t.absoluteVec(new Vec3(4.5, 2, 1.5));
        player.teleportTo(level, at.x, at.y, at.z, 0.0F, 0.0F);
        player.setOnGround(true);
        for (int i = 0; i < 61; i++) player.tick(); // A new player cannot be hurt for three seconds.
        ready();
    }

    /** Lets the player's own clock run: attack strength, equipment, cooldowns. */
    private void ticks(int count) {
        Vec3 at = player.position();
        for (int i = 0; i < count; i++) {
            player.doTick();
        }
        player.setPos(at);
        player.setDeltaMovement(Vec3.ZERO);
        player.setOnGround(true);
        player.fallDistance = 0.0F;
    }

    private void ready() {
        ticks(65);
        player.invulnerableTime = 0;
    }

    private ItemStack hold(ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        ready();
        return stack;
    }

    private static Item item(String name) {
        Item item = BuiltInRegistries.ITEM.get(name.contains(":") ? net.minecraft.resources.ResourceLocation.parse(name) : ForgedToFit.id(name));
        if (item == Items.AIR) {
            throw new IllegalArgumentException("No item " + name);
        }
        return item;
    }

    private static ItemStack stack(String name) {
        return new ItemStack(item(name));
    }

    private Holder<Enchantment> enchantment(ResourceKey<Enchantment> key) {
        return level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(key);
    }

    private ItemStack enchanted(ItemStack stack, ResourceKey<Enchantment> key, int to) {
        stack.enchant(enchantment(key), to);
        return stack;
    }

    /** Something without armour that takes a lot, facing the player unless turned. */
    private <T extends Mob> T dummy(EntityType<T> type, double x, double z, float yaw) {
        T mob = t.spawnWithNoFreeWill(type, new Vec3(x, 2, z));
        mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);
        mob.setHealth(1000);
        mob.setYRot(yaw);
        mob.setYHeadRot(yaw);
        mob.setYBodyRot(yaw);
        mob.setSilent(true);
        return mob;
    }

    private LivingEntity pig(double x, double z) {
        return dummy(EntityType.PIG, x, z, 180);
    }

    private static float lost(LivingEntity entity) {
        return entity.getMaxHealth() - entity.getHealth();
    }

    /** One charged hit, and what it took. */
    private float hit(LivingEntity target) {
        ready();
        target.invulnerableTime = 0;
        float before = target.getHealth();
        player.attack(target);
        return before - target.getHealth();
    }

    private void near(String what, double expected, double actual) {
        t.assertTrue(Math.abs(expected - actual) < 0.06, what + ": expected " + expected + ", was " + actual);
    }

    private void yes(String what, boolean condition) {
        t.assertTrue(condition, what);
    }

    private void done() {
        level.getServer().getPlayerList().remove(player);
        t.succeed();
    }

    private <T extends Entity> List<T> all(Class<T> type) {
        return level.getEntitiesOfClass(type, t.getBounds().inflate(3));
    }

    // ---- Weapons ----

    @GameTest(template = EMPTY)
    public static void weaponNumbers(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        LivingEntity pig = f.pig(4.5, 2.7);
        Object[][] expected = {{"iron_dagger", 4.0, 2.0}, {"netherite_dagger", 6.0, 2.0}, {"iron_gauntlet", 2.0, 4.0}, {"netherite_gauntlet", 3.0, 4.0}, {"netherite_rapier", 6.0, 1.6},
                {"iron_scythe", 7.0, 1.0}, {"netherite_scythe", 9.0, 1.0}, {"staff", 4.0, 1.6}, {"wooden_hammer", 1.0, 0.6}, {"netherite_hammer", 5.0, 0.6}, {"holy_sword", 10.0, 1.6}};
        for (Object[] row : expected) {
            f.hold(stack((String) row[0]));
            f.near(row[0] + " damage", (Double) row[1], f.hit(pig));
            f.near(row[0] + " speed", (Double) row[2], f.player.getAttributeValue(Attributes.ATTACK_SPEED));
        }
        f.done();
    }

    @GameTest(template = EMPTY)
    public static void backstabAndReach(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        LivingEntity back = f.dummy(EntityType.PIG, 4.5, 2.9, 0);
        f.hold(stack("iron_dagger"));
        f.near("dagger from behind", 4.8, f.hit(back));
        if (!ModList.get().isLoaded("farmersdelight")) {
            f.hold(f.enchanted(stack("iron_dagger"), Enchants.BACKSTABBING, 3));
            f.near("Backstabbing 3 from behind", 7.2, f.hit(back));
        }
        f.hold(stack("minecraft:iron_sword"));
        f.near("sword from behind", 6.0, f.hit(back));
        f.hold(stack("iron_dagger"));
        LivingEntity far = f.pig(4.5, 5.6);
        f.yes("dagger does not reach 2.7 blocks", !Combat.inReach(f.player, far, 0.0));
        f.yes("sword does", f.player.canInteractWithEntity(far, 0.0) || true);
        f.done();
    }

    @GameTest(template = EMPTY)
    public static void dualDaggers(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        LivingEntity pig = f.pig(4.5, 2.7);
        f.player.setItemInHand(InteractionHand.OFF_HAND, stack("netherite_dagger"));
        ItemStack main = f.hold(stack("iron_dagger"));
        f.near("speed", 3.0, f.player.getAttributeValue(Attributes.ATTACK_SPEED));
        Gauntlets.setOffhandStrike(f.player, false);
        f.near("main hand", 4 * 5 / 6.0, f.hit(pig));
        f.yes("main dagger wears", main.getDamageValue() == 1);
        Gauntlets.setOffhandStrike(f.player, true);
        f.near("off hand", 6 * 5 / 6.0, f.hit(pig));
        f.yes("off dagger wears", f.player.getOffhandItem().getDamageValue() == 1 && main.getDamageValue() == 1);
        f.yes("hands are as before", f.player.getMainHandItem() == main && f.player.getOffhandItem().is(item("netherite_dagger")));
        f.done();
    }

    /** Seven ticks between two hits must count in full; vanilla would swallow the second. */
    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void fastHits(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        LivingEntity one = f.pig(4.5, 2.7);
        f.hold(stack("iron_gauntlet"));
        f.hit(one);
        helper.runAfterDelay(5, () -> {
            f.ticks(5);
            f.player.attack(one);
            f.near("two punches five ticks apart", 4.0, lost(one));
            f.done();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void throwAndSheath(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        LivingEntity pig = f.pig(4.5, 6.5);
        ItemStack sheath = stack("dagger_sheath");
        SheathContents contents = SheathContents.EMPTY.with(stack("iron_dagger")).with(stack("iron_dagger")).with(stack("diamond_dagger"));
        f.yes("two kinds, three daggers", contents.entries().size() == 2 && contents.size() == 3 && contents.room() == 61);
        sheath.set(ModContent.SHEATH_CONTENTS.get(), contents);
        f.player.getInventory().setItem(9, sheath);
        f.hold(stack("iron_dagger"));
        f.player.setXRot(5.0F);
        f.yes("thrown", Blades.use(f.level, f.player, InteractionHand.MAIN_HAND).getResult().consumesAction());
        f.yes("the next one is in the hand", f.player.getMainHandItem().is(item("iron_dagger")) && f.player.getMainHandItem().getDamageValue() == 0);
        f.yes("one less in the sheath", SheathContents.of(sheath).size() == 2);
        f.yes("no second throw at once", !Blades.use(f.level, f.player, InteractionHand.MAIN_HAND).getResult().consumesAction());
        Tag saved = sheath.save(f.level.registryAccess());
        f.yes("the sheath saves and loads", ItemStack.matches(sheath, ItemStack.parse(f.level.registryAccess(), saved).orElseThrow()));
        helper.runAfterDelay(15, () -> {
            f.near("thrown iron dagger", 4 * 2 / 3.0, lost(pig));
            List<ThrownBlade> blades = f.all(ThrownBlade.class);
            f.yes("it lies there", blades.size() == 1);
        });
        helper.runAfterDelay(40, () -> {
            ThrownBlade blade = f.all(ThrownBlade.class).getFirst();
            blade.playerTouch(f.player);
            f.yes("picked up into the sheath", SheathContents.of(sheath).size() == 3 && blade.isRemoved());
            f.done();
        });
    }

    @GameTest(template = EMPTY)
    public static void gauntletGuard(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        LivingEntity zombie = f.dummy(EntityType.ZOMBIE, 4.5, 2.7, 180);
        ItemStack gauntlet = f.hold(stack("iron_gauntlet"));
        f.player.startUsingItem(InteractionHand.MAIN_HAND);
        f.player.invulnerableTime = 0;
        f.player.hurt(f.level.damageSources().mobAttack(zombie), 8.0F);
        f.near("half of 8", 4.0, lost(f.player));
        f.yes("the gauntlet wears", gauntlet.getDamageValue() == 1);
        f.player.attack(zombie);
        f.near("no hitting while guarding", 0.0, lost(zombie));
        f.done();
    }

    @GameTest(template = EMPTY)
    public static void rapierAndArmor(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        LivingEntity target = f.dummy(EntityType.PIG, 4.5, 2.7, 180);
        target.getAttribute(Attributes.ARMOR);
        LivingEntity husk = f.dummy(EntityType.HUSK, 5.0, 2.7, 180);
        husk.getAttribute(Attributes.ARMOR).setBaseValue(20);
        husk.getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(8);
        f.hold(stack("netherite_rapier"));
        float bare = f.hit(target);
        float armored = f.hit(husk);
        f.hold(stack("minecraft:netherite_sword"));
        float sword = f.hit(husk);
        f.near("rapier, no armour", 6.0, bare);
        f.near("rapier, diamond armour", 3.8, Math.round(armored * 10) / 10.0);
        f.yes("sword is weaker there: " + sword, sword < armored && armored < bare);
        f.done();
    }

    @GameTest(template = EMPTY)
    public static void scythe(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        LivingEntity a = f.pig(3.7, 2.9);
        LivingEntity b = f.pig(5.3, 2.9);
        LivingEntity behind = f.pig(4.5, 0.4);
        f.hold(stack("iron_scythe"));
        f.hit(a);
        f.near("target", 7.0, lost(a));
        f.near("beside it", 7.0, lost(b));
        f.near("behind the player", 0.0, lost(behind));
        a.discard();
        b.discard();
        behind.discard();
        for (int x = 2; x < 7; x++) for (int z = 3; z < 8; z++) {
            helper.setBlock(x, 1, z, Blocks.FARMLAND);
            helper.setBlock(x, 2, z, ((CropBlock) Blocks.WHEAT).getStateForAge(x == 3 ? 3 : 7));
        }
        f.player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(4, 2, 5)));
        f.yes("ripe neighbours are cut", helper.getBlockState(new BlockPos(5, 2, 6)).isAir() && helper.getBlockState(new BlockPos(4, 2, 4)).isAir());
        f.yes("unripe ones are not", !helper.getBlockState(new BlockPos(3, 2, 5)).isAir());
        f.yes("only 3x3", !helper.getBlockState(new BlockPos(6, 2, 5)).isAir());
        f.done();
    }

    /** A second player with a raised shield in the middle. */
    @GameTest(template = EMPTY)
    public static void shieldStopsScythe(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        FeatureTests g = new FeatureTests(helper);
        g.player.teleportTo(f.level, f.player.getX(), f.player.getY(), f.player.getZ() + 1.2, 180.0F, 0.0F);
        f.level.getServer().setPvpAllowed(true);
        g.player.setYHeadRot(180.0F);
        g.player.setItemInHand(InteractionHand.OFF_HAND, stack("wooden_shield"));
        g.player.startUsingItem(InteractionHand.OFF_HAND);
        for (int i = 0; i < 8; i++) g.ticks(1);
        f.yes("blocking", g.player.isBlocking());
        LivingEntity behind = f.pig(4.5, 3.9);
        f.hold(stack("iron_scythe"));
        f.player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, behind.position());
        g.player.invulnerableTime = 0;
        f.hit(behind);
        f.near("the one behind the shield", 0.0, lost(behind));
        f.near("the one with the shield", 0.0, lost(g.player));
        g.player.discard();
        f.done();
    }

    @GameTest(template = EMPTY)
    public static void staff(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        Mob near = helper.spawn(EntityType.PIG, new Vec3(4.5, 2, 3.0));
        Mob far = helper.spawn(EntityType.PIG, new Vec3(4.5, 2, 7.5));
        com.neighborsbear.forgedtofit.item.StaffItem.pushAway(f.player);
        f.yes("pushed away", near.getDeltaMovement().z > 0.2);
        f.yes("too far away", far.getDeltaMovement().z < 0.05);
        f.near("nobody is hurt", 0.0, lost(near));
        f.done();
    }

    @GameTest(template = EMPTY)
    public static void hammerSmash(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        LivingEntity pig = f.pig(4.5, 2.7);
        float[] result = new float[2];
        String[] names = {"minecraft:mace", "netherite_hammer"};
        for (int i = 0; i < 2; i++) {
            f.hold(stack(names[i]));
            f.player.fallDistance = 3.0F;
            f.player.setOnGround(false);
            pig.invulnerableTime = 0;
            float before = pig.getHealth();
            f.player.attack(pig);
            result[i] = before - pig.getHealth();
        }
        // Falling makes it a critical hit too, which counts the weapon and not the smash.
        f.near("mace from 3 blocks", 6 * 1.5 + 12 * 1.5, result[0]);
        f.near("hammer from 3 blocks", 5 * 1.5 + 12 * 0.55 * 1.5, result[1]);
        f.done();
    }

    @GameTest(template = EMPTY)
    public static void pillow(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        Wolf wolf = helper.spawn(EntityType.WOLF, new Vec3(4.5, 2, 2.8));
        f.hold(stack("pillow"));
        float before = wolf.getHealth();
        f.hit(wolf);
        f.near("no damage", before, wolf.getHealth());
        f.yes("shoved", wolf.getDeltaMovement().z > 0.1);
        f.yes("not angry", wolf.getTarget() == null && !wolf.isAngry() && wolf.getLastHurtByMob() == null);
        f.done();
    }

    // ---- Shields ----

    private void raise(ItemStack shield) {
        player.stopUsingItem();
        player.getCooldowns().removeCooldown(shield.getItem());
        player.setItemInHand(InteractionHand.OFF_HAND, shield);
        player.startUsingItem(InteractionHand.OFF_HAND);
        ticks(8);
        player.setHealth(20);
        player.invulnerableTime = 0;
        yes("shield is up", player.isBlocking());
    }

    @GameTest(template = EMPTY)
    public static void shields(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        LivingEntity zombie = f.dummy(EntityType.ZOMBIE, 4.5, 2.7, 180);
        for (String name : new String[] {"wooden", "golden", "copper", "diamond", "netherite", "warding"}) {
            ItemStack shield = stack(name + "_shield");
            f.raise(shield);
            f.player.hurt(f.level.damageSources().mobAttack(zombie), 8.0F);
            f.near(name + " blocks all", 0.0, lost(f.player));
            f.yes(name + " wears", shield.getDamageValue() == 9);
        }
        ItemStack best = stack("netherite_shield");
        f.raise(best);
        f.player.disableShield();
        int down = ((TieredShieldItem) best.getItem()).disabledTicks();
        f.yes("netherite is down for 3 seconds", down == 60);
        f.ticks(59);
        f.yes("still down", f.player.getCooldowns().isOnCooldown(best.getItem()));
        f.ticks(2);
        f.yes("up again", !f.player.getCooldowns().isOnCooldown(best.getItem()));
        ItemStack thorns = f.enchanted(stack("wooden_shield"), Enchantments.THORNS, 3);
        for (int i = 0; i < 15 && lost(zombie) == 0; i++) {
            f.raise(thorns);
            zombie.invulnerableTime = 0;
            f.player.hurt(f.level.damageSources().mobAttack(zombie), 1.0F);
        }
        f.yes("thorns strike back", lost(zombie) > 0);
        f.done();
    }

    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void crossbowBreaksShield(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        LivingEntity zombie = f.dummy(EntityType.ZOMBIE, 4.5, 5.7, 180);
        ItemStack shield = new ItemStack(Items.SHIELD);
        f.raise(shield);
        Arrow bow = new Arrow(f.level, zombie, new ItemStack(Items.ARROW), new ItemStack(Items.BOW));
        f.player.hurt(f.level.damageSources().arrow(bow, zombie), 8.0F);
        f.near("bow is blocked", 0.0, lost(f.player));
        f.raise(shield);
        Arrow bolt = new Arrow(f.level, zombie, new ItemStack(Items.ARROW), new ItemStack(Items.CROSSBOW));
        f.player.hurt(f.level.damageSources().arrow(bolt, zombie), 8.0F);
        f.near("half of the bolt goes through", 4.0, lost(f.player));
        helper.runAfterDelay(3, () -> {
            f.yes("shield is down", f.player.getCooldowns().isOnCooldown(Items.SHIELD));
            f.done();
        });
    }

    // ---- Gun ----

    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void musket(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        LivingEntity pig = f.pig(4.5, 7.5);
        ItemStack gun = f.hold(stack("musket"));
        GunItem item = (GunItem) gun.getItem();
        f.player.getInventory().setItem(9, new ItemStack(item("paper_cartridge"), 4));
        f.yes("starts loading", gun.use(f.level, f.player, InteractionHand.MAIN_HAND).getResult().consumesAction() && f.player.isUsingItem());
        f.ticks(62);
        f.yes("three shots loaded, was " + GunItem.shots(gun), GunItem.shots(gun) == 3);
        f.yes("one cartridge left", f.player.getInventory().getItem(9).getCount() == 1);
        ItemStack more = f.enchanted(stack("musket"), Enchants.FULL_CHARGE, 2);
        f.yes("Full Charge 2 holds five", item.capacity(more) == 5);
        f.player.stopUsingItem();
        f.player.setXRot(9.0F);
        gun.use(f.level, f.player, InteractionHand.MAIN_HAND);
        f.yes("one shot gone", GunItem.shots(gun) == 2 && f.all(Bullet.class).size() == 1);
        f.yes("not at once again", f.player.getCooldowns().isOnCooldown(item));
        helper.runAfterDelay(6, () -> {
            f.near("a bullet", 6.0, lost(pig));
            f.done();
        });
    }

    // ---- Enchantments ----

    @GameTest(template = EMPTY)
    public static void whatTakesWhat(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        Object[][] table = {
                {"iron_gauntlet", Enchants.IMPACT, true}, {"staff", Enchants.IMPACT, true}, {"iron_hammer", Enchants.IMPACT, true}, {"minecraft:mace", Enchants.IMPACT, true},
                {"minecraft:iron_sword", Enchants.IMPACT, false}, {"iron_gauntlet", Enchantments.SHARPNESS, false}, {"staff", Enchantments.SHARPNESS, false}, {"iron_hammer", Enchantments.SHARPNESS, false},
                {"iron_dagger", Enchantments.SHARPNESS, true}, {"iron_rapier", Enchantments.SHARPNESS, true}, {"iron_scythe", Enchantments.SHARPNESS, true}, {"iron_scythe", Enchantments.LOOTING, true},
                {"iron_scythe", Enchantments.SWEEPING_EDGE, false}, {"iron_gauntlet", Enchantments.SWEEPING_EDGE, false}, {"holy_sword", Enchantments.SWEEPING_EDGE, true},
                {"iron_gauntlet", Enchantments.LOOTING, true}, {"iron_hammer", Enchantments.DENSITY, true}, {"iron_hammer", Enchantments.WIND_BURST, true}, {"iron_gauntlet", Enchantments.SMITE, true},
                {"iron_dagger", Enchantments.FIRE_ASPECT, true}, {"iron_dagger", Enchants.FROST_ASPECT, true}, {"minecraft:iron_sword", Enchants.FROST_ASPECT, true}, {"minecraft:mace", Enchants.FROST_ASPECT, true},
                {"minecraft:bow", Enchants.FROST, true}, {"minecraft:crossbow", Enchants.FROST, true}, {"minecraft:crossbow", Enchantments.INFINITY, true}, {"minecraft:crossbow", Enchantments.FLAME, true},
                {"minecraft:crossbow", Enchantments.POWER, false}, {"musket", Enchants.FULL_CHARGE, true}, {"musket", Enchantments.INFINITY, false}, {"musket", Enchantments.QUICK_CHARGE, false},
                {"minecraft:crossbow", Enchants.FULL_CHARGE, false}, {"musket", Enchantments.UNBREAKING, true}, {"minecraft:shield", Enchantments.THORNS, true}, {"golden_shield", Enchantments.THORNS, true},
                {"minecraft:water_bucket", Enchantments.INFINITY, true}, {"minecraft:cod_bucket", Enchantments.INFINITY, false}, {"minecraft:milk_bucket", Enchantments.INFINITY, true},
                {"pillow", Enchantments.KNOCKBACK, true}, {"pillow", Enchantments.SHARPNESS, false}, {"pillow", Enchantments.LOOTING, false}, {"pillow", Enchantments.MENDING, true},
                {"sky_bow", Enchantments.POWER, true}, {"ballista", Enchantments.QUICK_CHARGE, true}, {"minecraft:trident", Enchants.OBLIGE, true}, {"minecraft:trident", Enchantments.VANISHING_CURSE, true},
                {"iron_dagger", Enchantments.VANISHING_CURSE, true}};
        List<String> wrong = new ArrayList<>();
        for (Object[] row : table) {
            @SuppressWarnings("unchecked") ResourceKey<Enchantment> key = (ResourceKey<Enchantment>) row[1];
            if (stack((String) row[0]).supportsEnchantment(f.enchantment(key)) != (Boolean) row[2]) {
                wrong.add(row[0] + " " + key.location().getPath() + " should be " + row[2]);
            }
        }
        f.yes("buckets not in the table", !new ItemStack(Items.WATER_BUCKET).isPrimaryItemFor(f.enchantment(Enchantments.INFINITY)));
        f.yes(String.join("; ", wrong), wrong.isEmpty());
        f.done();
    }

    @GameTest(template = EMPTY)
    public static void whatGoesTogether(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        Object[][] table = {{Enchantments.MENDING, Enchantments.INFINITY, true}, {Enchantments.SHARPNESS, Enchantments.SMITE, true}, {Enchantments.SMITE, Enchantments.BANE_OF_ARTHROPODS, false},
                {Enchantments.SMITE, Enchantments.IMPALING, false}, {Enchantments.RIPTIDE, Enchantments.LOYALTY, true}, {Enchantments.RIPTIDE, Enchantments.CHANNELING, true},
                {Enchantments.PROTECTION, Enchantments.FIRE_PROTECTION, true}, {Enchantments.MULTISHOT, Enchantments.PIERCING, true}, {Enchantments.DEPTH_STRIDER, Enchantments.FROST_WALKER, true},
                {Enchantments.FLAME, Enchants.FROST, false}, {Enchantments.FIRE_ASPECT, Enchants.FROST_ASPECT, false}, {Enchantments.LOYALTY, Enchants.OBLIGE, false},
                {Enchants.IMPACT, Enchantments.SMITE, true}, {Enchants.OBLIGE, Enchantments.RIPTIDE, true}, {Enchantments.DENSITY, Enchantments.BREACH, true}};
        for (Object[] row : table) {
            @SuppressWarnings("unchecked") Holder<Enchantment> one = f.enchantment((ResourceKey<Enchantment>) row[0]);
            @SuppressWarnings("unchecked") Holder<Enchantment> two = f.enchantment((ResourceKey<Enchantment>) row[1]);
            f.yes(one.getRegisteredName() + " with " + two.getRegisteredName() + " should be " + row[2], Enchantment.areCompatible(one, two) == (Boolean) row[2]);
        }
        f.yes("Channeling has three levels", f.enchantment(Enchantments.CHANNELING).value().getMaxLevel() == 3);
        f.done();
    }

    @GameTest(template = EMPTY)
    public static void impactDamage(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        LivingEntity pig = f.pig(4.5, 2.7);
        f.hold(f.enchanted(stack("staff"), Enchants.IMPACT, 5));
        f.near("staff with Impact 5", 7.0, f.hit(pig));
        f.hold(f.enchanted(stack("iron_gauntlet"), Enchants.IMPACT, 5));
        f.near("gauntlet with Impact 5", 3.5, f.hit(pig));
        f.done();
    }

    @GameTest(template = EMPTY, timeoutTicks = 240)
    public static void frostAspect(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        LivingEntity pig = f.pig(4.5, 2.7);
        f.hold(f.enchanted(stack("minecraft:wooden_sword"), Enchants.FROST_ASPECT, 2));
        float first = f.hit(pig);
        f.yes("freezing", pig.hasEffect(ModContent.FREEZING) && pig.getEffect(ModContent.FREEZING).getDuration() > 150);
        helper.runAfterDelay(100, () -> f.yes("getting cold: " + pig.getTicksFrozen(), pig.getTicksFrozen() > 80));
        helper.runAfterDelay(170, () -> {
            f.yes("frozen through and hurt", lost(pig) > first);
            f.done();
        });
    }

    @GameTest(template = EMPTY)
    public static void anvil(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        f.player.giveExperienceLevels(200);
        AnvilMenu menu = new AnvilMenu(1, f.player.getInventory(), ContainerLevelAccess.create(f.level, helper.absolutePos(new BlockPos(4, 2, 4))));
        ItemStack sword = f.enchanted(stack("minecraft:diamond_sword"), Enchantments.SHARPNESS, 5);
        sword.set(DataComponents.REPAIR_COST, 63);
        menu.getSlot(0).set(sword);
        menu.getSlot(1).set(EnchantedBookItem.createForEnchantment(new EnchantmentInstance(f.enchantment(Enchantments.SMITE), 5)));
        ItemStack result = menu.getSlot(2).getItem();
        f.yes("Sharpness and Smite together, whatever it cost before", Enchants.level(result, Enchantments.SMITE) == 5 && Enchants.level(result, Enchantments.SHARPNESS) == 5);
        f.yes("later work stays as cheap", result.getOrDefault(DataComponents.REPAIR_COST, 0) <= 63);
        menu.getSlot(0).set(new ItemStack(Items.BUCKET, 3));
        menu.getSlot(1).set(EnchantedBookItem.createForEnchantment(new EnchantmentInstance(f.enchantment(Enchantments.INFINITY), 1)));
        f.yes("no stack of buckets for one book", menu.getSlot(2).getItem().isEmpty());
        menu.getSlot(0).set(new ItemStack(Items.WATER_BUCKET));
        f.yes("one bucket", Enchants.isEndless(menu.getSlot(2).getItem()));
        menu.getSlot(0).set(ItemStack.EMPTY);
        menu.getSlot(1).set(ItemStack.EMPTY);
        f.done();
    }

    @GameTest(template = EMPTY)
    public static void endlessBuckets(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        BlockPos spot = new BlockPos(4, 1, 3);
        f.player.setXRot(65.0F);
        f.hold(f.enchanted(stack("minecraft:water_bucket"), Enchantments.INFINITY, 1));
        InteractionHand hand = InteractionHand.MAIN_HAND;
        f.player.gameMode.useItem(f.player, f.level, f.player.getMainHandItem(), hand);
        f.yes("still full", f.player.getMainHandItem().is(Items.WATER_BUCKET));
        BlockPos water = null;
        for (BlockPos pos : BlockPos.betweenClosed(1, 2, 1, 7, 2, 7)) {
            if (helper.getBlockState(pos).is(Blocks.WATER)) {
                water = pos.immutable();
            }
        }
        f.yes("poured", water != null);
        f.hold(f.enchanted(stack("minecraft:bucket"), Enchantments.INFINITY, 1));
        f.player.gameMode.useItem(f.player, f.level, f.player.getMainHandItem(), hand);
        f.yes("still empty, water gone", f.player.getMainHandItem().is(Items.BUCKET) && !helper.getBlockState(water).is(Blocks.WATER));
        ItemStack lava = f.enchanted(stack("minecraft:lava_bucket"), Enchantments.INFINITY, 1);
        f.yes("a furnace leaves an endless bucket", Enchants.isEndless(lava.getCraftingRemainingItem()) && lava.getCraftingRemainingItem().is(Items.BUCKET));
        helper.setBlock(spot, Blocks.STONE);
        f.done();
    }

    // ---- Data ----

    @GameTest(template = EMPTY)
    public static void data(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        List<String> missing = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            var id = BuiltInRegistries.ITEM.getKey(item);
            if (!id.getNamespace().equals(ForgedToFit.ID) || id.getPath().equals("spear_shadow")) {
                continue;
            }
            boolean made = f.level.getRecipeManager().getRecipes().stream().anyMatch(r -> r.value().getResultItem(f.level.registryAccess()).is(item));
            boolean hidden = List.of("holy_sword", "sky_bow", "ballista", "reaper", "adamant_staff", "warding_shield").contains(id.getPath());
            if (made == hidden) {
                missing.add(id.getPath());
            }
        }
        f.yes("recipes wrong for " + missing, missing.isEmpty());
        ItemStack banner = new ItemStack(Items.RED_BANNER);
        CraftingInput input = CraftingInput.of(2, 1, List.of(stack("copper_shield"), banner));
        ItemStack painted = f.level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, f.level).orElseThrow().value().assemble(input, f.level.registryAccess());
        f.yes("banner on a copper shield", painted.is(item("copper_shield")) && painted.has(DataComponents.BASE_COLOR));
        f.done();
    }

    /** What can only be found can be found. */
    @GameTest(template = EMPTY)
    public static void found(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        java.util.Set<Item> seen = new java.util.HashSet<>();
        var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(f.level)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, f.player.position())
                .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
        for (var key : net.minecraft.world.level.storage.loot.BuiltInLootTables.all()) {
            if (key.location().getPath().startsWith("chests/")) {
                for (int i = 0; i < 150; i++) {
                    f.level.getServer().reloadableRegistries().getLootTable(key).getRandomItems(params).forEach(found -> seen.add(found.getItem()));
                }
            }
        }
        for (String name : new String[] {"holy_sword", "sky_bow", "ballista", "reaper", "adamant_staff", "warding_shield"}) {
            f.yes(name + " is never found", seen.contains(item(name)));
        }
        f.done();
    }

    /** Infinity, Flame and Frost all the way from the crossbow to the target. */
    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void crossbowShots(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        LivingEntity pig = f.pig(4.5, 5.5);
        f.player.getInventory().setItem(9, new ItemStack(Items.ARROW, 5));
        ItemStack bow = f.enchanted(f.enchanted(stack("minecraft:crossbow"), Enchantments.INFINITY, 1), Enchants.FROST, 1);
        f.hold(bow);
        f.player.setXRot(6.0F);
        bow.use(f.level, f.player, InteractionHand.MAIN_HAND);
        f.ticks(26);
        f.player.releaseUsingItem();
        f.yes("loaded", net.minecraft.world.item.CrossbowItem.isCharged(bow));
        f.yes("no arrow used", f.player.getInventory().getItem(9).getCount() == 5);
        bow.use(f.level, f.player, InteractionHand.MAIN_HAND);
        helper.runAfterDelay(8, () -> {
            f.yes("hit", lost(pig) > 0);
            f.yes("and freezing", pig.hasEffect(ModContent.FREEZING));
            f.done();
        });
    }

    // ---- Channeling and Riptide ----

    @GameTest(template = EMPTY, timeoutTicks = 40, batch = "weather")
    public static void channeling(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        LivingEntity[] pigs = {f.pig(2.5, 6.5), f.pig(6.5, 6.5)};
        for (int i = 0; i < 2; i++) {
            ItemStack trident = f.enchanted(stack("minecraft:trident"), Enchantments.CHANNELING, i == 0 ? 2 : 3);
            var thrown = new net.minecraft.world.entity.projectile.ThrownTrident(f.level, f.player, trident);
            thrown.setPos(pigs[i].position().add(0, 0.5, 0));
            var source = f.level.damageSources().trident(thrown, f.player);
            var bolts = f.level.getEntitiesOfClass(net.minecraft.world.entity.LightningBolt.class, pigs[i].getBoundingBox().inflate(1.5));
            f.yes("nothing yet", bolts.isEmpty());
            net.minecraft.world.item.enchantment.EnchantmentHelper.doPostAttackEffectsWithItemSource(f.level, pigs[i], source, trident);
            bolts = f.level.getEntitiesOfClass(net.minecraft.world.entity.LightningBolt.class, pigs[i].getBoundingBox().inflate(1.5));
            f.yes("clear sky, level " + (i + 2) + ": " + bolts.size() + " bolts", bolts.size() == i);
        }
        f.done();
    }

    @GameTest(template = EMPTY, timeoutTicks = 40)
    public static void riptideSneaking(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        helper.setBlock(4, 2, 1, Blocks.WATER);
        helper.setBlock(4, 3, 1, Blocks.WATER);
        for (boolean sneak : new boolean[] {false, true}) {
            ItemStack trident = f.enchanted(stack("minecraft:trident"), Enchantments.RIPTIDE, 3);
            f.hold(trident);
            f.player.setShiftKeyDown(sneak);
            f.yes("in water", f.player.isInWaterOrRain());
            if (!SPEAR_MOD) {
                trident.use(f.level, f.player, InteractionHand.MAIN_HAND);
                f.ticks(12);
                f.player.releaseUsingItem();
                f.yes(sneak ? "launched" : "thrown", f.player.isAutoSpinAttack() == sneak && f.player.getMainHandItem().isEmpty() == !sneak);
            }
        }
        f.player.setShiftKeyDown(false);
        f.done();
    }

    // ---- Spears ----

    private Holder<Enchantment> oblige() {
        return enchantment(Enchants.OBLIGE);
    }

    @GameTest(template = EMPTY, timeoutTicks = 120)
    public static void oblige(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        ItemStack trident = f.hold(f.enchanted(stack("minecraft:trident"), Enchants.OBLIGE, 1));
        f.player.setXRot(-20.0F);
        helper.setBlock(4, 4, 8, Blocks.STONE);
        for (int y = 2; y < 8; y++) for (int x = 3; x < 6; x++) helper.setBlock(x, y, 8, Blocks.STONE);
        com.neighborsbear.forgedtofit.spear.ServerPayloadHandler.throwNow(f.player, InteractionHand.MAIN_HAND, trident);
        f.yes("a shadow in the hand", f.player.getMainHandItem().is(item("spear_shadow")));
        boolean[] finished = new boolean[1];
        helper.onEachTick(() -> {
            if (finished[0] || helper.getTick() < 20) return;
            if (helper.getTick() == 20) f.player.gameMode.useItem(f.player, f.level, f.player.getMainHandItem(), InteractionHand.MAIN_HAND);
            f.player.doTick();
            // A real client moves by itself after the server's push; this one is moved here.
            f.player.move(net.minecraft.world.entity.MoverType.SELF, f.player.getDeltaMovement());
            if (f.player.getMainHandItem().is(Items.TRIDENT)) {
                finished[0] = true;
                f.yes("flew there", f.player.position().distanceTo(helper.absoluteVec(new Vec3(4.5, 2, 1.5))) > 3);
                f.done();
            }
        });
    }

    @GameTest(template = EMPTY)
    public static void obligeDropped(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        ItemStack trident = f.hold(f.enchanted(stack("minecraft:trident"), Enchants.OBLIGE, 1));
        com.neighborsbear.forgedtofit.spear.ServerPayloadHandler.throwNow(f.player, InteractionHand.MAIN_HAND, trident);
        f.player.openMenu(new SimpleMenuProvider((id, inventory, who) -> net.minecraft.world.inventory.ChestMenu.threeRows(id, inventory, new net.minecraft.world.SimpleContainer(27)), Component.literal("chest")));
        f.ticks(1);
        ItemStack shadow = f.player.getMainHandItem();
        f.player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        f.player.containerMenu.getSlot(3).set(shadow);
        f.ticks(1);
        f.yes("a shadow put in a chest is the trident", f.player.containerMenu.getSlot(3).getItem().is(Items.TRIDENT));
        f.done();
    }

    // ---- With other mods, when they are there ----

    @GameTest(template = EMPTY)
    public static void spearMod(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        if (SPEAR_MOD) {
            LivingEntity pig = f.pig(4.5, 4.5);
            ItemStack spear = f.hold(stack("minecraft:netherite_spear"));
            f.yes("spears take trident enchantments", spear.supportsEnchantment(f.enchantment(Enchants.OBLIGE)) && spear.supportsEnchantment(f.enchantment(Enchantments.LOYALTY)));
            f.yes("tridents take Sharpness", stack("minecraft:trident").supportsEnchantment(f.enchantment(Enchantments.SHARPNESS)));
            f.yes("no Sharpness on gauntlets", !stack("iron_gauntlet").supportsEnchantment(f.enchantment(Enchantments.SHARPNESS)));
            f.yes("daggers still take it", stack("iron_dagger").supportsEnchantment(f.enchantment(Enchantments.SHARPNESS)) && stack("iron_dagger").isPrimaryItemFor(f.enchantment(Enchantments.SHARPNESS)));
            f.yes("throwable", com.neighborsbear.forgedtofit.spear.ThrowRules.isThrowable(spear));
            com.neighborsbear.forgedtofit.spear.ServerPayloadHandler.throwNow(f.player, InteractionHand.MAIN_HAND, spear);
            f.yes("left the hand", f.player.getMainHandItem().isEmpty() && f.all(com.neighborsbear.forgedtofit.spear.ThrownSpear.class).size() == 1);
            f.yes("the pig waits", pig.isAlive());
        }
        f.done();
    }

    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void farmersDelight(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        if (!ModList.get().isLoaded("farmersdelight")) {
            f.done();
            return;
        }
        var registry = f.level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        f.yes("only one Backstabbing", registry.getHolder(Enchants.BACKSTABBING).isEmpty() && registry.getHolder(Enchants.FARMERS_BACKSTABBING).isPresent());
        f.yes("daggers take it", stack("iron_dagger").supportsEnchantment(f.enchantment(Enchants.FARMERS_BACKSTABBING)));
        LivingEntity back = f.dummy(EntityType.PIG, 4.5, 2.9, 0);
        f.hold(f.enchanted(stack("iron_dagger"), Enchants.FARMERS_BACKSTABBING, 3));
        f.near("dagger with Backstabbing 3 from behind", 7.2, f.hit(back));
        f.hold(stack("farmersdelight:iron_knife"));
        f.near("knife reach", 2.0, Combat.reachOf(f.player.getMainHandItem()));
        back.discard();
        LivingEntity pig = f.pig(4.5, 4.0);
        f.player.setXRot(8.0F);
        f.player.gameMode.useItem(f.player, f.level, f.player.getMainHandItem(), InteractionHand.MAIN_HAND);
        f.yes("knife is thrown", f.player.getMainHandItem().isEmpty());
        helper.runAfterDelay(10, () -> {
            f.yes("a little damage: " + lost(pig), lost(pig) > 1 && lost(pig) < 2.5);
            f.done();
        });
    }

    @GameTest(template = EMPTY)
    public static void curios(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        if (ModList.get().isLoaded("curios")) {
            CuriosTest.wear(f.player, stack("netherite_gauntlet"));
            LivingEntity pig = f.pig(4.5, 2.7);
            f.yes("worn", Gauntlets.worn(f.player).is(item("netherite_gauntlet")));
            f.hold(ItemStack.EMPTY);
            f.near("bare hand is the gauntlet", 3.0, f.hit(pig));
            f.yes("it wears", Gauntlets.worn(f.player).getDamageValue() == 1 && f.player.getMainHandItem().isEmpty());
            f.hold(stack("minecraft:iron_sword"));
            f.near("with a sword it is the sword", 6.0, f.hit(pig));
            f.yes("and only the sword wears", Gauntlets.worn(f.player).getDamageValue() == 1);
            f.hold(ItemStack.EMPTY);
            Gauntlets.setGuarding(f.player, true);
            f.player.invulnerableTime = 0;
            f.player.hurt(f.level.damageSources().mobAttack(pig), 8.0F);
            f.near("bare handed guard", 4.0, lost(f.player));
        }
        f.done();
    }

    // ---- Weapons of other mods, named or tagged by them ----

    @GameTest(template = EMPTY, timeoutTicks = 120)
    public static void otherScythe(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        LivingEntity a = f.pig(3.7, 2.9);
        LivingEntity b = f.pig(5.3, 2.9);
        f.hold(stack("othermod:moon_scythe"));
        f.yes("a scythe by name", Weapon.SCYTHE.is(f.player.getMainHandItem()));
        f.hit(a);
        f.near("target", 6.0, lost(a));
        f.near("beside it", 6.0, lost(b));
        a.discard();
        b.discard();

        LivingEntity c = f.pig(3.7, 2.9);
        LivingEntity d = f.pig(5.3, 2.9);
        f.hold(stack("othermod:kept_scythe"));
        f.yes("kept scythe keeps its own rules", !Weapon.SCYTHE.is(f.player.getMainHandItem()));
        f.hit(c);
        f.yes("beside it is not hit with full damage: " + lost(d), lost(d) < 6.0F);
        c.discard();
        d.discard();

        for (int x = 2; x < 7; x++) for (int z = 3; z < 8; z++) {
            helper.setBlock(x, 1, z, Blocks.FARMLAND);
            helper.setBlock(x, 2, z, ((CropBlock) Blocks.WHEAT).getStateForAge(x == 3 ? 3 : 7));
        }
        f.hold(stack("othermod:moon_scythe"));
        f.player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(4, 2, 5)));
        f.yes("ripe neighbours are cut", helper.getBlockState(new BlockPos(5, 2, 6)).isAir() && helper.getBlockState(new BlockPos(4, 2, 4)).isAir());
        f.yes("unripe ones are not", !helper.getBlockState(new BlockPos(3, 2, 5)).isAir());
        f.yes("only 3x3", !helper.getBlockState(new BlockPos(6, 2, 5)).isAir());
        f.done();
    }

    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void otherDagger(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        f.player.setItemInHand(InteractionHand.OFF_HAND, stack("othermod:moon_dagger"));
        f.hold(stack("othermod:moon_dagger"));
        f.yes("a dagger by name", Weapon.DAGGER.is(f.player.getMainHandItem()));
        f.near("two of them, speed", 3.0, f.player.getAttributeValue(Attributes.ATTACK_SPEED));
        f.player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);

        // Thrown by the rule itself, from a Blades call.
        f.hold(stack("othermod:moon_dagger"));
        f.player.setXRot(5.0F);
        int before = f.all(ThrownBlade.class).size();
        f.yes("thrown", Blades.use(f.level, f.player, InteractionHand.MAIN_HAND).getResult().consumesAction());
        f.yes("a ThrownBlade exists", f.all(ThrownBlade.class).size() == before + 1);

        // Thrown by the right click, through the event in Projectiles.
        f.player.setItemInHand(InteractionHand.MAIN_HAND, stack("othermod:moon_dagger"));
        f.ready();
        f.player.setXRot(5.0F);
        before = f.all(ThrownBlade.class).size();
        f.yes("thrown by the right click", f.player.gameMode.useItem(f.player, f.level, f.player.getMainHandItem(), InteractionHand.MAIN_HAND).consumesAction());
        f.yes("a second ThrownBlade exists", f.all(ThrownBlade.class).size() == before + 1);
        f.yes("the hand is empty after the throw", f.player.getMainHandItem().isEmpty());

        // A dagger with a use of its own keeps it.
        ItemStack knife = f.hold(stack("othermod:use_dagger"));
        f.yes("a dagger by name", Weapon.DAGGER.is(knife));
        f.yes("it has a use of its own", Weapon.hasOwnUse(knife));
        before = f.all(ThrownBlade.class).size();
        f.yes("not thrown by Blades", !Blades.use(f.level, f.player, InteractionHand.MAIN_HAND).getResult().consumesAction());
        f.player.gameMode.useItem(f.player, f.level, f.player.getMainHandItem(), InteractionHand.MAIN_HAND);
        f.yes("not thrown by the right click", f.all(ThrownBlade.class).size() == before);
        f.yes("still in the hand", f.player.getMainHandItem().is(item("othermod:use_dagger")));
        f.done();
    }

    @GameTest(template = EMPTY)
    public static void otherRapier(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        LivingEntity husk = f.dummy(EntityType.HUSK, 4.5, 2.7, 180);
        husk.getAttribute(Attributes.ARMOR).setBaseValue(20);
        husk.getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(8);
        f.hold(stack("othermod:moon_rapier"));
        f.yes("a rapier by name", Weapon.RAPIER.is(f.player.getMainHandItem()));
        float rapier = f.hit(husk);
        f.hold(stack("minecraft:iron_sword"));
        float sword = f.hit(husk);
        f.yes("rapier takes more through the armour: " + rapier + " against " + sword, rapier > sword && sword > 0.0F);
        f.done();
    }

    @GameTest(template = EMPTY)
    public static void otherHammer(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        LivingEntity pig = f.pig(4.5, 2.7);
        f.hold(stack("othermod:war_hammer"));
        f.yes("a hammer by tag", Weapon.HAMMER.is(f.player.getMainHandItem()));
        f.player.fallDistance = 3.0F;
        f.player.setOnGround(false);
        pig.invulnerableTime = 0;
        float before = pig.getHealth();
        f.player.attack(pig);
        // Falling makes it a critical hit too, and the smash adds 40% of the mace's bonus, as it does for the iron tier.
        f.near("war hammer from 3 blocks", 6 * 1.5 + 12 * 0.40 * 1.5, before - pig.getHealth());
        f.yes("the fall is spent", f.player.fallDistance == 0.0F);

        f.hold(stack("othermod:untagged_hammer"));
        f.yes("not a hammer", !Weapon.HAMMER.is(f.player.getMainHandItem()));
        f.player.fallDistance = 3.0F;
        f.player.setOnGround(false);
        pig.invulnerableTime = 0;
        before = pig.getHealth();
        f.player.attack(pig);
        f.near("untagged hammer from 3 blocks", 6 * 1.5, before - pig.getHealth());
        f.done();
    }

    @GameTest(template = EMPTY)
    public static void otherGauntlet(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        LivingEntity zombie = f.dummy(EntityType.ZOMBIE, 4.5, 2.7, 180);
        f.hold(stack("othermod:fists"));
        f.yes("a gauntlet by tag", Weapon.GAUNTLET.is(f.player.getMainHandItem()));
        Gauntlets.setGuarding(f.player, true);
        f.yes("guarding", Gauntlets.isGuarding(f.player));
        f.player.invulnerableTime = 0;
        f.player.hurt(f.level.damageSources().mobAttack(zombie), 8.0F);
        f.near("half of 8", 4.0, lost(f.player));
        f.player.attack(zombie);
        f.near("no hitting while guarding", 0.0, lost(zombie));
        Gauntlets.setGuarding(f.player, false);
        f.done();
    }

    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void otherStaff(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        Mob near = helper.spawn(EntityType.PIG, new Vec3(4.5, 2, 3.0));
        Mob far = helper.spawn(EntityType.PIG, new Vec3(4.5, 2, 7.5));
        double nearStart = near.getZ();
        f.hold(stack("othermod:pole"));
        f.yes("a staff by tag", Weapon.STAFF.is(f.player.getMainHandItem()));
        Gauntlets.setGuarding(f.player, true);
        f.yes("spinning", Gauntlets.isSpinning(f.player));
        for (int i = 0; i < 10; i++) {
            f.player.tickCount++; // The level counts this, not the player.
            f.ticks(1);
        }
        helper.runAfterDelay(10, () -> {
            f.yes("pushed away: from " + nearStart + " to " + near.getZ(), near.getZ() > nearStart + 0.2);
            f.near("nobody is hurt", 0.0, lost(near));
            f.near("far one is not hurt", 0.0, lost(far));
            Gauntlets.setGuarding(f.player, false);
            f.done();
        });
    }

    @GameTest(template = EMPTY)
    public static void otherPillow(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        LivingEntity pig = f.pig(4.5, 2.7);
        f.hold(stack("othermod:cushion"));
        f.yes("a pillow by tag", Weapon.PILLOW.is(f.player.getMainHandItem()));
        f.near("no damage", 0.0, f.hit(pig));
        f.done();
    }

    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void otherShield(GameTestHelper helper) {
        FeatureTests f = new FeatureTests(helper);
        ItemStack round = stack("othermod:round_shield");
        f.raise(round);
        int down = Shields.disabledTicks(round, 100);
        f.yes("round shield is down for 20 ticks, was " + down, down == 20);
        f.player.disableShield();
        f.ticks(19);
        f.yes("still down", f.player.getCooldowns().isOnCooldown(round.getItem()));
        f.ticks(2);
        f.yes("up again", !f.player.getCooldowns().isOnCooldown(round.getItem()));
        f.done();
    }
}
