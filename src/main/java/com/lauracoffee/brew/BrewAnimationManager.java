package com.lauracoffee.brew;

import com.lauracoffee.item.ModItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public class BrewAnimationManager {
    private static final Map<UUID, BrewSession> SESSIONS = new HashMap<>();
    private static final DustParticleEffect COFFEE_DUST = new DustParticleEffect(new Vector3f(0.45f, 0.24f, 0.08f), 1.3f);

    public static boolean isBrewing(ServerPlayerEntity player) {
        return SESSIONS.containsKey(player.getUuid());
    }

    public static void startBrewing(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        Vec3d look = player.getRotationVector();
        Vec3d pos = player.getPos().add(look.x * 1.4, 0.2, look.z * 1.4);

        ArmorStandEntity stand = new ArmorStandEntity(world, pos.x, pos.y, pos.z);
        stand.setInvisible(true);
        stand.setNoGravity(true);
        stand.setInvulnerable(true);
        stand.setSilent(true);
        stand.equipStack(EquipmentSlot.HEAD, new ItemStack(ModItems.GLASS_CUP));
        world.spawnEntity(stand);

        world.playSound(null, player.getBlockPos(), SoundEvents.ITEM_BUCKET_EMPTY, SoundCategory.PLAYERS, 1.0f, 1.1f);
        player.sendMessage(Text.literal("☕ Đang rót nước & pha Laura Coffee...").formatted(Formatting.GOLD), true);

        SESSIONS.put(player.getUuid(), new BrewSession(world, stand, player.getUuid()));
    }

    public static void tickServer(MinecraftServer server) {
        Iterator<Map.Entry<UUID, BrewSession>> it = SESSIONS.entrySet().iterator();
        while (it.hasNext()) {
            BrewSession session = it.next().getValue();
            ServerPlayerEntity player = server.getPlayerManager().getPlayer(session.playerId);
            if (player == null || !session.stand.isAlive()) {
                if (session.stand.isAlive()) session.stand.remove(Entity.RemovalReason.DISCARDED);
                it.remove();
                continue;
            }

            session.tick++;
            ServerWorld world = session.world;

            // Giữ chiếc cốc 3D lơ lửng ngay trước tầm mắt người chơi & xoay tròn khi khuấy
            Vec3d look = player.getRotationVector();
            double tx = player.getX() + look.x * 1.35;
            double ty = player.getY() + 0.15;
            double tz = player.getZ() + look.z * 1.35;
            session.stand.refreshPositionAndAngles(tx, ty, tz, session.tick * 18.0f, 0.0f);

            double cupY = ty + 1.55;

            if (session.tick <= 15) {
                // Giai đoạn 1: Rót nước & rắc bột cà phê
                world.spawnParticles(ParticleTypes.DRIPPING_WATER, tx, cupY + 0.35, tz, 3, 0.06, 0.05, 0.06, 0.01);
                world.spawnParticles(COFFEE_DUST, tx, cupY + 0.25, tz, 4, 0.08, 0.08, 0.08, 0.01);
            } else if (session.tick <= 35) {
                // Giai đoạn 2: Khuấy đều cà phê
                if (session.tick == 16) {
                    session.stand.equipStack(EquipmentSlot.HEAD, new ItemStack(ModItems.LAURA_COFFEE_CUP));
                    player.sendMessage(Text.literal("🥄 Đang khuấy đều ly Laura Coffee...").formatted(Formatting.YELLOW), true);
                }
                double angle = session.tick * 0.8;
                double sx = tx + Math.cos(angle) * 0.22;
                double sz = tz + Math.sin(angle) * 0.22;
                world.spawnParticles(COFFEE_DUST, sx, cupY + 0.15, sz, 2, 0.02, 0.02, 0.02, 0.0);
                if (session.tick % 5 == 0) {
                    world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_GLASS_STEP, SoundCategory.PLAYERS, 0.6f, 1.5f);
                }
            } else if (session.tick == 40) {
                // Giai đoạn 3: Hoàn thành! Tỏa khói thơm & trao ly cà phê
                world.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, tx, cupY + 0.3, tz, 6, 0.05, 0.1, 0.05, 0.02);
                world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, tx, cupY + 0.2, tz, 10, 0.25, 0.25, 0.25, 0.1);
                world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0f, 1.3f);

                ItemStack finishedCup = new ItemStack(ModItems.LAURA_COFFEE_CUP);
                if (!player.getInventory().insertStack(finishedCup)) {
                    player.dropItem(finishedCup, false);
                }
                player.sendMessage(Text.literal("✨ Pha xong Ly Cà Phê Laura Coffee! Bấm chuột phải để thưởng thức!").formatted(Formatting.GREEN, Formatting.BOLD), true);

                session.stand.remove(Entity.RemovalReason.DISCARDED);
                it.remove();
            }
        }
    }

    private static class BrewSession {
        final ServerWorld world;
        final ArmorStandEntity stand;
        final UUID playerId;
        int tick = 0;

        BrewSession(ServerWorld world, ArmorStandEntity stand, UUID playerId) {
            this.world = world;
            this.stand = stand;
            this.playerId = playerId;
        }
    }
}
