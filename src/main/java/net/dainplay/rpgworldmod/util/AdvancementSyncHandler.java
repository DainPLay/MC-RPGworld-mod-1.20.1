package com.yourmodid.events;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.CriterionProgress;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "rpgworldmod") // ваш MODID
public class AdvancementSyncHandler {

    // ===== ID составных достижений-родителей =====
    private static final ResourceLocation NORMAL_KILL_ALL =
            new ResourceLocation("rpgworldmod", "kill_all_rie_weald_mobs");
    private static final ResourceLocation GOLDEN_KILL_ALL =
            new ResourceLocation("rpgworldmod", "golden_kill_all_rie_weald_mobs");
    private static final ResourceLocation SHOE_A_BIBBIT =
            new ResourceLocation("rpgworldmod", "shoe_a_bibbit");

    // ===== Серебряные токены: критерий берём из ОБЫЧНОГО kill_all_rie_weald_mobs =====
    private static final String[][] SILVER_TOKEN_MAPPINGS = {
            {"rpgworldmod:fireflantern",  "silver_token_fireflantern"},
            {"rpgworldmod:burr_purr",     "silver_token_burr_purr"},
            {"rpgworldmod:mintobat",      "silver_token_mintobat"},
            {"rpgworldmod:drillhog",      "silver_token_drillhog"},
            {"rpgworldmod:razorleaf",     "silver_token_razorleaf"},
            {"kill_mosquito_swarm",       "silver_token_mosquito_swarm"},
            {"kill_ent",                  "silver_token_ent"},
            {"silver_inacarrot",          "silver_token_inacarrot"}
    };

    // ===== Золотые токены: критерий берём из golden_kill_all_rie_weald_mobs =====
    private static final String[][] GOLDEN_TOKEN_MAPPINGS = {
            {"golden_kill_fireflantern",  "golden_token_fireflantern"},
            {"golden_kill_burr_purr",     "golden_token_burr_purr"},
            {"golden_kill_mintobat",      "golden_token_mintobat"},
            {"golden_kill_drillhog",      "golden_token_drillhog"},
            {"golden_kill_mosquito_swarm","golden_token_mosquito_swarm"},
            {"golden_kill_razorleaf",     "golden_token_razorleaf"},
            {"golden_kill_ent",           "golden_token_ent"},
            {"golden_inacarrot",          "golden_token_inacarrot"}
    };

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        syncFromParent(player, NORMAL_KILL_ALL, SILVER_TOKEN_MAPPINGS);
        syncFromParent(player, GOLDEN_KILL_ALL, GOLDEN_TOKEN_MAPPINGS);
        syncBibbitFromShoe(player);

        awardIfDone(player, "golden_token_bibbit",     "silver_token_bibbit");
        awardIfDone(player, "golden_token_bramblefox", "silver_token_bramblefox");
    }

    /**
     * Перебирает критерии родительского достижения.
     * Если критерий выполнен — выдаёт соответствующее токен-достижение.
     */
    private static void syncFromParent(ServerPlayer player,
                                       ResourceLocation parentId,
                                       String[][] mappings) {
        Advancement parent = getAdvancement(player, parentId);
        if (parent == null) return;

        AdvancementProgress parentProgress =
                player.getAdvancements().getOrStartProgress(parent);

        for (String[] mapping : mappings) {
            if (!isCriterionDone(parentProgress, mapping[0])) continue;
            awardAdvancement(player, mapping[1]);
        }
    }

    /**
     * Восстанавливает silver_token_bibbit по старому достижению shoe_a_bibbit.
     * Критерий "shoe_a_bibbit" в silver_token_bibbit использует тот же триггер
     * с тем же именем; в requirements silver_token_bibbit это OR-группа —
     * достаточно одного критерия.
     */
    private static void syncBibbitFromShoe(ServerPlayer player) {
        Advancement shoeAdv = getAdvancement(player, SHOE_A_BIBBIT);
        if (shoeAdv == null) return;

        AdvancementProgress shoeProgress =
                player.getAdvancements().getOrStartProgress(shoeAdv);
        if (!isCriterionDone(shoeProgress, "shoe_a_bibbit")) return;

        awardCriterion(player, "silver_token_bibbit", "shoe_a_bibbit");
    }

    /**
     * Если достижение requiredAdvId уже выполнено — выдаёт targetAdvId.
     */
    private static void awardIfDone(ServerPlayer player,
                                    String requiredAdvId,
                                    String targetAdvId) {
        Advancement required = getAdvancement(player, requiredAdvId);
        if (required == null) return;

        AdvancementProgress requiredProgress =
                player.getAdvancements().getOrStartProgress(required);
        if (!requiredProgress.isDone()) return;

        awardAdvancement(player, targetAdvId);
    }

    /**
     * Выдаёт все оставшиеся критерии достижения.
     */
    private static void awardAdvancement(ServerPlayer player, String advId) {
        Advancement adv = getAdvancement(player, advId);
        if (adv == null) return;

        AdvancementProgress progress =
                player.getAdvancements().getOrStartProgress(adv);
        if (progress.isDone()) return;

        for (String criterion : progress.getRemainingCriteria()) {
            player.getAdvancements().award(adv, criterion);
        }
    }

    /**
     * Выдаёт конкретный критерий достижения.
     */
    private static void awardCriterion(ServerPlayer player,
                                       String advId,
                                       String criterion) {
        Advancement adv = getAdvancement(player, advId);
        if (adv == null) return;

        AdvancementProgress progress =
                player.getAdvancements().getOrStartProgress(adv);
        if (isCriterionDone(progress, criterion)) return;

        player.getAdvancements().award(adv, criterion);
    }

    // ===== Утилиты =====

    /**
     * Правильная проверка одного критерия:
     * AdvancementProgress.isDone() (без аргументов) проверяет всё достижение,
     * а конкретный критерий — через getCriterion(...).isDone().
     */
    private static boolean isCriterionDone(AdvancementProgress progress, String criterion) {
        if (progress == null) return false;
        CriterionProgress cp = progress.getCriterion(criterion);
        return cp != null && cp.isDone();
    }

    private static Advancement getAdvancement(ServerPlayer player, String path) {
        return player.getServer().getAdvancements()
                .getAdvancement(new ResourceLocation("rpgworldmod", path));
    }

    private static Advancement getAdvancement(ServerPlayer player, ResourceLocation id) {
        return player.getServer().getAdvancements().getAdvancement(id);
    }
}